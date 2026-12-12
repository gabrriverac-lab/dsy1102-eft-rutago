package cl.duoc.repository;

import cl.duoc.dao.MySqlPasajeroDAO;
import cl.duoc.dao.PasajeroDAO;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Pasajero;

import java.util.List;

public class PasajeroRepository {

    private final PasajeroDAO dao = new MySqlPasajeroDAO();
    public List<Pasajero> obtenerTodos() throws PersistenciaException{
        return dao.obtenerTodos();
    }
    public void insertar(Pasajero p) throws PersistenciaException{
        dao.insertar(p);
    }

    public void actualizar(Pasajero p) throws PersistenciaException{
        dao.actualizar(p);
    }
    public void eliminar(Pasajero p) throws PersistenciaException{
        dao.eliminar(p);
    }
}
