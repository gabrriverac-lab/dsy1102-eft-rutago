package cl.duoc.dao;
import cl.duoc.model.Pasajero;
import java.util.List;


public interface PasajeroDAO {

    List<Pasajero> obtenerTodos() throws PersistenciaException;

    void insertar (Pasajero pasajero) throws PersistenciaException;

    void actualizar (Pasajero pasajero) throws PersistenciaException;

    void eliminar (Pasajero pasajero) throws PersistenciaException;

}

