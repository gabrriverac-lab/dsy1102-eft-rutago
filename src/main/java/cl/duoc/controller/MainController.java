package cl.duoc.controller;
import cl.duoc.App;
import cl.duoc.dao.MySqlPasajeroDAO;
import cl.duoc.dao.MySqlViajeDAO;
import cl.duoc.dao.PasajeroDAO;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.dao.ViajeDAO;
import cl.duoc.model.Pasajero;
import cl.duoc.model.Viaje;
import cl.duoc.model.ViajeEstandar;
import cl.duoc.model.ViajePrioritario;
import cl.duoc.model.ViajeVan;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;

import java.io.IOException;


public class MainController {

    private final ViajeDAO viajeDAO = new MySqlViajeDAO();
    private final PasajeroDAO pasajeroDAO = new MySqlPasajeroDAO();

    @FXML private TextField txtId;
    @FXML private ComboBox<Pasajero> cbPasajero;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtDistancia;
    @FXML private TextField txtDestino;
    @FXML private ComboBox<Integer> cbCantidadPasajeros;
    @FXML private ComboBox<String> cbMetodoPago;
    @FXML private  ComboBox<String> cbNivelUrgencia;
    @FXML private TextField txtTiempoEspera;
    @FXML private TextField txtCantidadMaletas;
    @FXML private ComboBox <String> cbAyudaCarga;
    @FXML private Button btnRegistrar;

    @FXML private TableView<Viaje> tabla;
    @FXML private TableColumn<Viaje, String> colId;
    @FXML private TableColumn<Viaje, String> colPasajero;
    @FXML private TableColumn<Viaje, String> colTipo;
    @FXML private TableColumn<Viaje, String> colDistancia;
    @FXML private TableColumn<Viaje, String> colDestino;
    @FXML private TableColumn<Viaje, String> colEstado;
    @FXML private TableColumn<Viaje, String> colCosto;
    @FXML private Label lblMensaje;

    private Viaje enEdicion;

    @FXML
    private void initialize() {
        cbTipo.getItems().addAll(ViajeEstandar.TIPO, ViajePrioritario.TIPO, ViajeVan.TIPO);
        cbTipo.valueProperty().addListener((observable, anterior, actual) -> actualizarCamposPorTipo());
        cbCantidadPasajeros.getItems().addAll(1,2,3,4);
        cbMetodoPago.getItems().addAll(ViajeEstandar.METODOS_PAGO);
        cbNivelUrgencia.getItems().addAll(ViajePrioritario.NIVELES_URGENCIA);
        cbAyudaCarga.getItems().addAll("Si", "No");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPasajero.setCellValueFactory(new PropertyValueFactory<>("rutPasajero"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDestino.setCellValueFactory(new PropertyValueFactory<>("destino"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colDistancia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDistanciaKm() + " km"));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(Viaje.pesos(c.getValue().calcularCostoTotal())));


        limpiar();
        try{
            cbPasajero.getItems().setAll(pasajeroDAO.obtenerTodos());
        }catch(PersistenciaException e){
            mostrar(e.getMessage(), false);
        }
        cargarTabla();
    }


    @FXML
    private void onRegistrar() {
        try {
            Viaje v = crearDesdeFormulario();
            if (enEdicion == null) {
                if (viajeDAO.contarPasajeros(v.getRutPasajero()) >= Pasajero.MAX_VIAJES) {
                    throw new IllegalArgumentException("El pasajero excede el maximo");
                }
                if (!v.confirmarAsignacion(viajeDAO.contarActivosPorTipos(v.getTipo()))) {
                    throw new IllegalArgumentException("Sin disponibilidad para ese viaje");
                }
                viajeDAO.insertar(v);
                mostrar("Viaje" + v.getId() + " actualizado", true);
            }
            limpiar();
            cargarTabla();
        } catch (NumberFormatException e) {
            mostrar("Datos no validos", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrar(e.getMessage(), false);
        }
    }

    @FXML
    private void onEditar(){
       Viaje v = tabla.getSelectionModel().getSelectedItem();
       if(v == null){
           mostrar("Selecciona un viaje de la tabla", false);
           return;
       }
       enEdicion = v;
       txtId.setText(v.getId());
       txtId.setEditable(true);

       for(Pasajero p : cbPasajero.getItems()){
           if(p.getRut().equals(v.getRutPasajero())){
               cbPasajero.setValue(p);
           }
       }
       cbPasajero.setDisable(true);
       cbTipo.setValue(v.getTipo());
       cbTipo.setDisable(true);
       txtDistancia.setText(String.valueOf(v.getDistanciaKm()));
       txtDestino.setText(v.getDestino());

       if(v instanceof ViajeEstandar e){
           cbCantidadPasajeros.setValue(e.getCantiadadPasajeros());
           cbMetodoPago.setValue(e.getMetodoPago());
       } else if (v instanceof ViajePrioritario pri) {
           cbNivelUrgencia.setValue(pri.getNivelUrgencia());
           txtTiempoEspera.setText(String.valueOf(pri.getTiempoMaximoEspera()));

       } else if (v instanceof ViajeVan van) {
           txtCantidadMaletas.setText(String.valueOf(van.getCantidadMaletas()));
           if(van.isRequiereAyudaCarga()){
               cbAyudaCarga.setValue("Si");
           }else{
               cbAyudaCarga.setValue("No");
           }

       }
       btnRegistrar.setText("Guardar cambios");
    }

    @FXML
    private void onEliminar(){
        Viaje v = seleccionado();
        if(v == null){
            return;
        }
        try{
            viajeDAO.eliminar(v.getId());
            limpiar();
            cargarTabla();
            mostrar("Viaje" + v.getId() + "eliminado", true);
        }catch (PersistenciaException e){
            mostrar(e.getMessage(), false);
        }
    }

    @FXML
    private void onAvanzarEstado(){
        Viaje v = seleccionado();
        if (v == null){
            return;
        }
        String siguiente = v.siguienteEstado();
        if(siguiente == null){
            mostrar("El viaje" + v.getId() + "finalizo", false);
            return;
        }
        try {
            v.setEstados(siguiente);
            viajeDAO.actualizar(v);
            mostrar("El viaje" + v.getId() + "esta" + siguiente, true);
        }catch (PersistenciaException e){
            mostrar(e.getMessage(), false);
        }
        cargarTabla();
    }

    @FXML
    private void onResumenTarifa(){
        Viaje v = seleccionado();
        if(v != null){
           mostrar(v.generarResumenTarifa().replace("\n", "|"), true);
        }
    }

    @FXML
    private void onIrAPasajeros() throws IOException {
        App.irA((Stage) tabla.getScene().getWindow(), "pasajeros-view.fxml");
    }



    private Viaje crearDesdeFormulario() {
        Pasajero pasajero = elegido(cbPasajero, "un pasajero");
        String tipo = elegido(cbTipo, "el tipo de viaje");
        String id = txtId.getText();
        String rut = pasajero.getRut();
        double km = Double.parseDouble(txtDistancia.getText().trim().replace(',', '.'));
        String destino = txtDestino.getText();

        return switch (tipo) {
            case ViajeEstandar.TIPO -> new ViajeEstandar(id, rut, km, destino,
                    elegido(cbCantidadPasajeros, "la cantidad de pasajeros"), elegido(cbMetodoPago, "el metodo de pago"));
            case ViajePrioritario.TIPO -> new ViajePrioritario(id, rut, km, destino,
                    elegido(cbNivelUrgencia, "el nivel de urgencia"), Integer.parseInt(txtTiempoEspera.getText().trim()));
            default ->  new ViajeVan(id, rut, km, destino,
                    Integer.parseInt(txtCantidadMaletas.getText().trim()),
                    "Si".equals(elegido(cbAyudaCarga, "requiere ayuda de carga")));

        };

    }

    private <T> T elegido(ComboBox<T> combo,String campo) {
        if(combo.getValue() == null){
            throw new IllegalArgumentException("Seleccione" + campo);
        }
        return combo.getValue();
    }

    private Viaje seleccionado() {
        Viaje v = tabla.getSelectionModel().getSelectedItem();
        if(v == null){
            mostrar("Seleccione un viaje de la tabla", false);
        }
        return v;
    }

    private void cargarTabla() {
        try {
            tabla.getItems().setAll(viajeDAO.obtenerTodos());
        }catch (PersistenciaException e){
            tabla.getItems().clear();
            mostrar(e.getMessage(), false);
        }
    }

    private void actualizarCamposPorTipo(){
        boolean estandar = ViajeEstandar.TIPO.equals(cbTipo.getValue());
        boolean prioritario = ViajePrioritario.TIPO.equals(cbTipo.getValue());
        boolean van = ViajeVan.TIPO.equals(cbTipo.getValue());
        cbCantidadPasajeros.setDisable(!estandar);
        cbMetodoPago.setDisable(!estandar);
        cbNivelUrgencia.setDisable(!prioritario);
        txtCantidadMaletas.setDisable(!prioritario);
        txtCantidadMaletas.setDisable(!van);
        cbAyudaCarga.setDisable(!van);

    }

    private void limpiar(){
        enEdicion = null;
        txtId.setDisable(false);
        cbPasajero.setDisable(false);
        cbTipo.setDisable(false);
        txtId.clear();
        txtDistancia.clear();
        txtDestino.clear();
        txtTiempoEspera.clear();
        txtCantidadMaletas.clear();
        cbPasajero.setValue(null);
        cbTipo.setValue(null);
        cbCantidadPasajeros.setValue(null);
        cbMetodoPago.setValue(null);
        cbNivelUrgencia.setValue(null);
        cbAyudaCarga.setValue(null);
        btnRegistrar.setText("Registrar");
        actualizarCamposPorTipo();
    }

    private void mostrar(String mensaje, boolean exito){
        lblMensaje.setText(mensaje);
    }

}

