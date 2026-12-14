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

      String limpio = rut.trim().replace(" ", "").toUpperCase();
      if (!limpio.matches("\\d{7,8}-[0-9K]")) {
          throw new IllegalArgumentException("El rut es formato '12345678-9' ");
      }
      this.rut = limpio;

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
        if(telefono == null || telefono.isBlank()){
            throw new IllegalArgumentException("El telefono es obligatorio");
        }
        String limpio = telefono.trim();
        if(!limpio.matches("\\d{9}")){
            throw new IllegalArgumentException("El telefono es formato '123456789' ");
        }
        this.telefono = limpio;

    }
    @Override
    public String toString() {
        return nombreCompleto + "("+ rut + ")";
    }







}
