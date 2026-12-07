package cl.duoc.model;

import java.util.List;

public class ViajePrioritario extends Viaje{

    public static final String TIPO = "Viaje Prioritario";
    public static final List<String> NIVELES_URGENCIA = List.of("Alta","Media");

    private String nivelUrgencia;
    private int tiempoMaximoEspera;

    public ViajePrioritario(String id, String rut, double Km, String destino, String nivelUrgencia, int tiempoMaximoEspera) {
        super(id, rut, Km, destino);
        setNivelUrgencia(nivelUrgencia);
        setTiempoMaximoEspera(tiempoMaximoEspera);
    }

    public String getNivelUrgencia(){
        return nivelUrgencia;
    }

    public void setNivelUrgencia(String nivelUrgencia){
        if (!NIVELES_URGENCIA.contains(nivelUrgencia)){
            throw new IllegalArgumentException("El nivel de urgencia debe ser Alta o Media");
        }
        this.nivelUrgencia = nivelUrgencia;
    }

    public int getTiempoMaximoEspera() {
        return tiempoMaximoEspera;
    }

    public void setTiempoMaximoEspera(int tiempoMaximoEspera){
        if (tiempoMaximoEspera < 1 || tiempoMaximoEspera > 10){
            throw new IllegalArgumentException("El tiempo máximo de espera debe estar entre 1 y 10 minutos. ");
        }
        this.tiempoMaximoEspera = tiempoMaximoEspera;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public double calcularCostoTotal(){
        return costoBase() * 1.2;
    }
    @Override
    public int getCapacidadMaxima(){
        return 5;
    }


}
