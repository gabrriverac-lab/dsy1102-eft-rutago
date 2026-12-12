package cl.duoc.dao;
import cl.duoc.conexion.ConexionBD;
import cl.duoc.model.Pasajero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class MySqlPasajeroDAO implements PasajeroDAO {
    public List<Pasajero> obtenerTodos() throws PersistenciaException {
        List<Pasajero> lista = new ArrayList<>();
        try(Connection c = ConexionBD.getConnection();
        PreparedStatement s = c.prepareStatement("SELECT rut, nombre_completo, telefono FROM pasajero ORDER BY nombre_completo");
        ResultSet r = s.executeQuery()){
            while(r.next()){
                lista.add(new Pasajero(r.getString("rut"), r.getString("nombre_completo"), r.getString("telefono")));
            }
            return lista;
        } catch(SQLException | IllegalArgumentException e){
            throw new PersistenciaException("Error al obtener los datos de la pasajero", e);
        }
    }

    @Override
    public void insertar(Pasajero p) throws PersistenciaException {
       try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement("INSERT INTO  pasajero (rut, nombre_completo, telefono) VALUES (?, ? , ?)")){
            s.setString(1, p.getRut());
            s.setString(2, p.getNombreCompleto());
            s.setString(3, p.getTelefono());
            s.executeUpdate();
       }catch(SQLException e){
           throw new PersistenciaException("Error al insertar la pasajero", e);
       }
    }

    @Override
    public void actualizar(Pasajero p) throws PersistenciaException {
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement("UPDATE pasajero SET nombre_completo = ?, telefono = ?, WHERE rut = ?")){
            s.setString(1, p.getNombreCompleto());
            s.setString(2, p.getTelefono());
            s.setString(3, p.getRut());
            s.executeUpdate();
        }catch(SQLException e){
            throw new PersistenciaException("Error al actualizar la pasajero", e);
        }
    }
    @Override
    public void eliminar(Pasajero p) throws PersistenciaException {
        try(Connection c = ConexionBD.getConnection();
            PreparedStatement s = c.prepareStatement("DELETE FROM pasajero WHERE rur = ?")) {
            s.setString(1, p.getRut());
            s.executeUpdate();
        }catch (SQLIntegrityConstraintViolationException e){
            throw new PersistenciaException("Error al eliminar la pasajero por que tiene viajes asociados", e);
        }catch(SQLException e){
            throw new PersistenciaException("Error al eliminar la pasajero", e);
        }
    }
}
