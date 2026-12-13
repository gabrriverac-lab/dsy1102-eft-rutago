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
import java.sql.Types;

public class    MySqlViajeDAO implements ViajeDAO {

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
                             tiempo_max_espera = ?, cantidad_maletas = ?, metodo_pago = ?, requiere_ayuda_carga = ?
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

    @Override
    public void insertar(Viaje v) throws PersistenciaException {
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s =  c.prepareStatement(SQL_INSERTAR)){
            s.setString(1, v.getId());
            s.setString(2, v.getRutPasajero());
            s.setString(3, v.getTipo());
            s.setDouble(4, v.getDistanciaKm());
            s.setString(5, v.getDestino());
            s.setString(6, v.getEstado());
            asignarDatosDelTipo(s, v, 7);
            s.executeUpdate();
        }catch (SQLIntegrityConstraintViolationException e){
            throw new PersistenciaException("Ya existe un viaje con este id", e);
        }catch (SQLException e){
            throw new PersistenciaException("No se pudo insertar el viaje.", e);
        }
    }



    @Override
    public void actualizar(Viaje v) throws PersistenciaException {
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement(SQL_ACTUALIZAR)){
            s.setDouble(1, v.getDistanciaKm());
            s.setString(2, v.getDestino());
            s.setString(3, v.getEstado());
            asignarDatosDelTipo(s, v , 4);
            s.setString(10, v.getId());
            s.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("No se pudo actualizar el viaje.", e);
        }
    }

    @Override
    public void eliminar(String id) throws PersistenciaException {
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement("DELETE FROM viaje WHERE id_viaje = ?")){
            s.setString(1, id);
            s.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("No se pudo eliminar el viaje.", e);
        }
    }

    @Override
    public long contarPasajeros(String rut) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM viaje WHERE rut_pasajero = ?", rut);
    }

    @Override
    public long contarActivosPorTipos(String tipo) throws PersistenciaException {
        return contar("SELECT COUNT (*) FROM viaje v JOIN tipo_viaje t ON v.id_tipo = t.id_tipo"+
                "WHERE t.descripcion = ? AND v.estado <> 'Finalizado'", tipo);
    }


    private long contar(String sql, String valor ) throws PersistenciaException{
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement(sql)){
            s.setString(1, valor);
            try (ResultSet r = s.executeQuery()){
                return r.next() ? r.getLong(1) : 0;
            }
        } catch (SQLException e){
            throw new PersistenciaException("No fue posible consultar los viajes",e );
        }
    }



    private void asignarDatosDelTipo(PreparedStatement s, Viaje v, int desde) throws SQLException{
        s.setNull(desde, Types.INTEGER);
        s.setNull(desde + 1, Types.VARCHAR);
        s.setNull(desde + 2, Types.VARCHAR);
        s.setNull(desde + 3, Types.INTEGER);
        s.setNull(desde + 4, Types.INTEGER);
        s.setNull(desde + 5, Types.BOOLEAN);

        if(v instanceof ViajeEstandar e){
            s.setInt(desde, e.getCantiadadPasajeros());
            s.setString(desde + 1, e.getMetodoPago());
        }else if(v instanceof ViajePrioritario p){
            s.setString(desde + 2, p.getNivelUrgencia());
            s.setInt(desde + 3, p.getTiempoMaximoEspera());
        }else if (v instanceof ViajeVan van){
            s.setInt(desde + 4, van.getCantidadMaletas());
            s.setBoolean(desde + 5, van.isRequiereAyudaCarga());
        }
    }




}
