package cl.duoc.model;

public class ViajeVan extends Viaje {

    public static final String TIPO = "Viaje Van";

    private int cantidadMaletas;
    private boolean requiereAyudaCarga;

    public ViajeVan(String id, String rut, double Km, String destino, int cantidadMaletas, boolean requiereAyudaCarga) {
        super(id, rut, Km, destino);
        setCantidadMaletas(cantidadMaletas);
        this.requiereAyudaCarga = requiereAyudaCarga;
    }

    public int getCantidadMaletas(){
        return  cantidadMaletas;
    }

    public void setCantidadMaletas (int cantidadMaletas){
        if(cantidadMaletas <1 || cantidadMaletas > 8){
            throw new IllegalArgumentException("La cantidad de maletas debe estar entre 1 y 8. ");
        }
        this.cantidadMaletas = cantidadMaletas;
    }

    public boolean isRequiereAyudaCarga(){
        return requiereAyudaCarga;
    }

    public void setRequiereAyudaCarga(boolean requiereAyudaCarga){
        this.requiereAyudaCarga = requiereAyudaCarga;
    }
    @Override
    public String getTipo(){
        return TIPO;
    }
    @Override
    public double calcularCostoTotal(){
        return getDistanciaKm() > 15 ? costoBase() * 0.6 : costoBase();
    }
    @Override
    public int getCapacidadMaxima(){
        return 4;
    }
}
