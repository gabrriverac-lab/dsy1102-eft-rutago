package cl.duoc.model;

import java.util.List;
import java.util.Locale;

public abstract class Viaje implements Despachable{

    public static final List<String> ESTADOS = List.of("Solicitado", "En curso","Finalizado");

    private String id;
    private String rutPasajero;
    private double distanciaKm;
    private String destino;
    private String estado = ESTADOS.get(0);

    protected Viaje(String id, String rutPasajero,double distanciaKm,String destino){
        if (id == null || !id.trim().matches("VJ-\\d{4}")){
            throw new IllegalArgumentException("El ID debe tener ek formato VJ-0000 (ej:VJ.1024)");
        }
        this.id = id.trim();
        this.rutPasajero = rutPasajero;
        setDistanciaKm(distanciaKm);
        setDestino(destino);
    }

    public String getId(){
        return id;
    }

    public String getRutPasajero() {
        return rutPasajero;
    }

    public double getDistanciaKm(){
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm){
        if(distanciaKm <= 0 || distanciaKm > 100){
            throw new IllegalArgumentException("La distancia debe ser mayor a 0 y hasta 100 km.");
        }
        this.distanciaKm = distanciaKm;
    }
    public String getDestino(){
        return destino;
    }

    public void setDestino(String destino){
        if (destino == null || destino.trim().length() < 5){
            throw new IllegalArgumentException("El destino debe tener al menos 5 caracteres.");
        }
        this.destino = destino.trim();
    }

    public String getEstado(){
        return estado;
    }

    public void setEstados(String estado){
        if (!ESTADOS.contains(estado)){
            throw new IllegalArgumentException("Estado no válido.");
        }
        this.estado = estado;
    }

    public String siguienteEstado(){
        int i = ESTADOS.indexOf(estado);
        return i + 1 < ESTADOS.size() ? ESTADOS.get(i + 1) : null;
    }

    protected double costoBase(){
        return 1500 + 600 * distanciaKm;
    }

    public abstract String getTipo();

    public abstract double calcularCostoTotal();

    public abstract int getCapacidadMaxima();

    @Override
    public String generarResumenTarifa(){
        return "Viaje" + id + "(" + getTipo() + ") \n"
                + "Destino: " + destino + "\n"
                + "Distancia: " + distanciaKm + "km\n"
                + "Costo base: " + pesos(costoBase()) + "\n"
                + "COSTO TOTAL: " + pesos(calcularCostoTotal());

    }

    @Override
    public boolean confirmarAsignacion(long viajesActivosDelTipo) {
        return viajesActivosDelTipo < getCapacidadMaxima();
    }

    public static String pesos(double monto){
        return String.format(Locale.forLanguageTag("es-CL"),"$%,.0f",monto);
    }
}
