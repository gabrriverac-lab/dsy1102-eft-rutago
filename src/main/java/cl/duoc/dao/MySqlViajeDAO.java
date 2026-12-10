package cl.duoc.dao;
import cl.duoc.conexion.ConexionBD;
import cl.duoc.model.Pasajero;
import cl.duoc.model.Viaje;
import cl.duoc.model.ViajeEstandar;
import cl.duoc.model.ViajePrioritario;
import cl.duoc.model.ViajeVan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class MySqlViajeDAO implements ViajeDAO {

    private static final String SQL_OBTENER = """
            SELECT v.id_viaje, v.rut_pasajero, t.descripcion AS tipo, v.distancia_km, v.destino, v.estado,
                   v.cantidad_pasajeros, v.metodo_pago, v.nivel_urgencia, v.tiempo_max_espera,
                   v.cantidad_maletas, v.requiere_ayuda_carga
            FROM viaje v JOIN tipo_viaje t ON v.id_tipo =  t.id_tipo
            ORDER BY v.id_viaje
            """;

    private static final String SQL_INSERTAR = """
            INSERT IN TO viaje (id_viaje, rut_pasajero, id_tipo, distancia_km, destino, estado,
                                cantidad_pasajeros, metodo_pago, nivel_urgencia, tiempo_max_espera,
                                cantidad_maletas, requiere_ayuda_carga)
            VALUES (?, ?, (SELECT id_tipo FROM tipo_viaje WHERE descripcion = ?), ?, ?, ?, ?, ?, ?, ?, ?, ?)                    
            """;


    private static final String SQL_ACTUALIZAR = """
            UPDATE viaje SET distancia_km = ?, destino = ?, estado = ?,
                             cantidad_pasajeros = ? , metodo_pago = ?, nivel_urgencia = ?,
                             tiempo_max_espera = ?, cantidad, metodo_pago = ?, requiere_ayuda_carga = ?
            WHERE id_viaje = ?
            """;

    @Override
    public List<Viaje> obtenerTodos() throws PersistenciaException {
        List<Viaje> lista = new ArrayList<>();
        try(Connection c =  ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement(SQL_OBTENER);
            ResultSet r = s.executeQuery()){
            while(r.next()){
                String id = r.getString("id_viaje");
                String rut = r.getString("rut_pasajero");
                double km = r.getDouble("distancia_km");
                String destino = r.getString("destino");
                Viaje v = switch (r.getString("tipo")){
                    case ViajeEstandar.TIPO -> new ViajeEstandar(id, rut, km, destino,
                            r.getInt("cantidad_pasajeros"), r.getString("metodo_pago"));
                    case ViajePrioritario.TIPO -> new ViajePrioritario(id, rut, km, destino,
                            r.getString("nivel_urgencia"), r.getInt("tiempo_max_espera"));
                    case ViajeVan.TIPO -> new ViajeVan(id, rut, km, destino,
                            r.getInt("cantidad_maletas"), r.getBoolean("requiere_ayuda_carga"));
                    default -> throw new SQLException("tipo de viaje desconocido");
                };
                v.setEstados(r.getString("estado"));
                lista.add(v);
            }
            return lista;
        }catch (SQLException | IllegalArgumentException e ){
            throw new PersistenciaException("No fue posible encontrar los viajes", e);
        }
    }


}
