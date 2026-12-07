package cl.duoc.model;

public interface Despachable {

    String generarResumenTarifa();


    boolean confirmarAsignacion (long viajesActivosDelTipo);
}
