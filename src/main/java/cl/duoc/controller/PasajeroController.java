package cl.duoc.controller;

import cl.duoc.App;
import cl.duoc.dao.MySqlPasajeroDAO;
import cl.duoc.dao.PasajeroDAO;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Pasajero;
import cl.duoc.repository.PasajeroRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class PasajeroController {
    private final PasajeroRepository pasajeroRepository = new PasajeroRepository();

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private TableView<Pasajero> tabla;
    @FXML private TableColumn<Pasajero,String> colNombre;
    @FXML private TableColumn<Pasajero,String> colTelefono;
    @FXML private TableColumn<Pasajero,String> colRut;
    @FXML private Label lblMensaje;

    private boolean editando;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        cargarTabla();
    }

    @FXML
    private void onRegistrar(){
        try{
            Pasajero p = new Pasajero(txtRut.getText(),txtNombre.getText(),txtTelefono.getText());
            if(editando){
                pasajeroRepository.actualizar(p);
                mostrar("Datos de pasajero actualizado", true);
            }else {
                pasajeroRepository.insertar(p);
                mostrar("Datos de pasajero registrados", true);
            }
            limpiar();
            cargarTabla();
        }catch (IllegalArgumentException | PersistenciaException e){
            mostrar(e.getMessage(), false);
        }
    }

    @FXML
    private void onEditar(){
        Pasajero p = tabla.getSelectionModel().getSelectedItem();
        if(p == null){
            mostrar("Seleccione un pasajero de la tabla", false);
            return;
        }
        editando = true;
        txtRut.setText(p.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(p.getNombreCompleto());
        txtTelefono.setText(p.getTelefono());
        btnRegistrar.setText("Guardar acmbios de registro");
    }

    @FXML
    private void onEliminar(){
        Pasajero p = tabla.getSelectionModel().getSelectedItem();
        if(p == null){
            mostrar("Seleccione un pasajero de la tabla", false);
            return;
        }
        try {
            pasajeroRepository.eliminar(p);
            limpiar();
            cargarTabla();
            mostrar("Pasajero eliminado", true);
        }catch (PersistenciaException e){
            mostrar(e.getMessage(), false);
        }
    }
    @FXML
    private void onIrAViajes() throws IOException{
        App.irA((Stage) tabla.getScene().getWindow(), "main-view.fxml");
    }

    private void cargarTabla(){
        try {
            tabla.getItems().setAll(pasajeroRepository.obtenerTodos());
        }catch (PersistenciaException e){
            tabla.getItems().clear();
            mostrar(e.getMessage(), false);
        }
    }
    private void limpiar(){
        editando = false;
        txtRut.setDisable(false);
        txtNombre.clear();
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrar.setText("Registrar");
    }

    private void mostrar(String mensaje, boolean exito){
        lblMensaje.setText(mensaje);
    }

}
