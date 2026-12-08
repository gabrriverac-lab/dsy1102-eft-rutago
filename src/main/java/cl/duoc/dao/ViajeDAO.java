package cl.duoc.dao;
import cl.duoc.model.Viaje;
import java.util.List;

public interface ViajeDAO {

    List<Viaje> ontenerTodos() throws PersistenciaException;

    void insertar(Viaje viaje) throws PersistenciaException;

    void actualizar(Viaje viaje) throws PersistenciaException; //Cristobal tienes que revisar si esta bn

    void eliminar(String id) throws PersistenciaException;

    long contarPasajeros(String ruta) throws PersistenciaException;

    long contarActivosPorTipos(String tipo) throws PersistenciaException;

}
