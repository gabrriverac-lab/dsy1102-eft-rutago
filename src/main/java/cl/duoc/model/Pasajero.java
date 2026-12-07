package cl.duoc.model;

public class Pasajero {

    public static final int MAX_VIAJES = 3;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public  Pasajero(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono (telefono);
    }

    public String getRut() {return rut;}
    public void setRut(String rut) {
      if (rut == null || rut.isBlank()){
          throw new IllegalArgumentException("El rut es obligatorio");
      }

      String soloNumeros = rut.trim().replace("-", "").replace("K","0").replace("K","0");
      try{
          int numero = Integer.parseInt(soloNumeros);
          if(numero < 10000000 || numero > 99999999){
              throw new IllegalArgumentException("El rut es invalido");
          }
      }catch(NumberFormatException e){
          throw new IllegalArgumentException("El rut es invalido");
      }
      this.rut = rut;

    }

    public String getNombreCompleto() {return nombreCompleto;}
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()){
            throw new IllegalArgumentException("El nombreCompleto es obligatorio");
        }
        this.nombreCompleto = nombreCompleto;
    }
    public String getTelefono() {return telefono;}
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()){
            throw new IllegalArgumentException("El telefono es obligatorio");
        }
        try {
            int numero = Integer.parseInt(telefono.trim());
            if(numero < 10000000 || numero > 99999999){
                throw new IllegalArgumentException("El telefono es invalido");
            }
        }catch(NumberFormatException e){
            throw new IllegalArgumentException("El telefono es invalido");
        }
        this.telefono = telefono;
    }







}
