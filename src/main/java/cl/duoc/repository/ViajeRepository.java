package cl.duoc.repository;

import cl.duoc.dao.MySqlViajeDAO;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.dao.ViajeDAO;
import cl.duoc.model.Pasajero;
import cl.duoc.model.Viaje;

import java.util.List;

public class ViajeRepository {
    private final ViajeDAO dao = new MySqlViajeDAO();

    public List<Viaje> obtenerTodos() throws PersistenciaException{
        return dao.obtenerTodos();
    }

    public void registrar(Viaje v) throws PersistenciaException{
        if(dao.contarPasajeros(v.getRutPasajero()) >= Pasajero.MAX_VIAJES){
            throw new IllegalArgumentException("El pasajero excede el maximo");
        }
        if (!v.confirmarAsignacion(dao.contarActivosPorTipos(v.getTipo()))) {
            throw new IllegalArgumentException("No hay disponibilidad para este viaje");
        }
        dao.insertar(v);
    }

    public void actualizar(Viaje v) throws PersistenciaException{
        dao.actualizar(v);
    }

    public void eliminar(String id) throws PersistenciaException{
        dao.eliminar(id);
    }
}
