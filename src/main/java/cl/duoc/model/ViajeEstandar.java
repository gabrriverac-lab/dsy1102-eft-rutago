package cl.duoc.model;

import java.util.List;

public class ViajeEstandar extends Viaje{


    public static final String TIPO = "Viaje Estándar";
    public static final List<String> METODOS_PAGO = List.of("Efectivo","Tarjeta","Transferencia");

    private int cantiadadPasajeros;
    private String metodoPago;


    public ViajeEstandar(String id, String rut, double Km, String destino, int cantiadadPasajeros, String metodoPago) {
        super(id, rut, Km, destino);
        setCantidadPasajeros(cantiadadPasajeros);
        setMetodoPago(metodoPago);
    }
    public int getCantiadadPasajeros(){
        return cantiadadPasajeros;
    }

    public void setCantidadPasajeros(int cantidadPasajeros){
        if (cantidadPasajeros <1 || cantidadPasajeros >4){
            throw new IllegalArgumentException("La cantidad de pasajeros debe ser 1,2,3, o 4");
        }
        this.cantiadadPasajeros = cantidadPasajeros;
    }

    public String getMetodoPago(){
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago){
        if(!METODOS_PAGO.contains(metodoPago)){
            throw new IllegalArgumentException("El método de pago debe ser Efectivo, tarheta o transferencia.");
        }
        this.metodoPago = metodoPago;
    }
    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularCostoTotal(){
        return costoBase() + ("Tarjeta".equals(metodoPago) ? 500 : 0);
    }

    @Override
    public int getCapacidadMaxima(){
        return 10;
    }

}
