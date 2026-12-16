package org.example.Controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Label;


import org.example.Dao.PeliculaBDDAO;

import org.example.Dao.PersistenciaException;
import org.example.Model_clases.Pelicula3D;
import org.example.Model_clases.PeliculaHD;
import org.example.Model_clases.Peliculas;
import java.awt.*;



//conectamos el controllador a lo que pasa en la ventana(main-view-fxml) con el modelo y los dao
public class MainController {

    @FXML private ComboBox<String> cboTipo; //Elije el tipo de pelicula
    @FXML private TextField txtTitulo;  //cuadro para el titulo de la pelicula
    @FXML private TextField txtGenero;  //cuadro para el genero
    @FXML private TextField txtDuracion;//cuadro para la duracion
    @FXML private TextField txtPrecioBase;//cuadro para el precio base
    @FXML private TextField txtResolucion;//cuadro para la resolucion solo para peliculasHD
    @FXML private CheckBox chkLentes;//casillas "de incluye lentes" solo para las peliculas 3D
    @FXML private Label lblMensaje; //texto de abajo para mensajes

    //vamos a crear la tabla con la base del proyecto visto en clases
    // TableView<Peliculas> = tabla donde cada fila es un objeto Peliculas
    // TableColumn<Peliculas, Tipo> = columna que muestra un dato de ese Tipo
    @FXML private TableView<Peliculas> tablaPeliculas;
    @FXML private TableColumn<Peliculas, Integer> colId;
    @FXML private TableColumn<Peliculas, String> colTipo;
    @FXML private TableColumn<Peliculas, String> colTitulo;
    @FXML private TableColumn<Peliculas, String> colGenero;
    @FXML private TableColumn<Peliculas, Integer> colDuracion;
    @FXML private TableColumn<Peliculas, Integer> colPrecioBase;
    @FXML private TableColumn<Peliculas, Integer> colValorAgregado;
    @FXML private TableColumn<Peliculas, Integer> colPrecioFinal;

    private PeliculaBDDAO dao = new PeliculaBDDAO();
    //conect cada pelicula con getter de la super clase peliculas
    @FXML
    public void initialize() {
        cboTipo.getItems().addAll("HD","3D");
        cboTipo.setValue("HD");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));
        colPrecioBase.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colValorAgregado.setCellValueFactory(new PropertyValueFactory<>("valorAgregado"));
        colPrecioFinal.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));

        cambiarTipo();
        cargarTabla();
    }
    //boton para agregar
    @FXML
    private void agregar(){
        try{
            Peliculas nueva = construirPelicula(0);
            dao.insertar(nueva);
            mostrarMensaje("Guardada: " + nueva.mostrarDetalle());
            limpiar();
            cargarTabla();
        }catch (NumberFormatException e){
            mostrarError("Duracion y precio base deber ser enteros");
        }catch (IllegalArgumentException | PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }


    //boton para acualizar
    @FXML
    private void actualizar(){
        Peliculas seleccionado = tablaPeliculas.getSelectionModel().getSelectedItem();
        if(seleccionado == null){
            mostrarError("Selecciona una pelicula de la tabla para actualizar.");
            return;
        }
        try{
            Peliculas modificada = construirPelicula(seleccionado.getId());
            dao.actualizar(modificada);
            mostrarMensaje("Actualizada: " + modificada.mostrarDetalle());
            limpiar();
            cargarTabla();
        }catch (NumberFormatException e) {
            mostrarError("Duración y precio base deben ser números enteros.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }

    }
    //boton para eliminar
    @FXML
    private void eliminar(){
        Peliculas seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una película de la tabla para eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar '" + seleccionada.getTitulo() + "'?", ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText(null);
        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                dao.eliminar(seleccionada.getId()); // borra por id
                mostrarMensaje("Eliminada: " + seleccionada.getTitulo());
                limpiar();
                cargarTabla();
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }
    //boton para limpiar osea deja el formulario en blanco y quita la seleccion de la tabla
    @FXML
    private void limpiar(){
        txtTitulo.clear();
        txtGenero.clear();
        txtDuracion.clear();
        txtPrecioBase.clear();
        txtResolucion.clear();
        chkLentes.setSelected(false);
        tablaPeliculas.getSelectionModel().clearSelection();
    }
    //esto es para copiar los datos de la tabla para poder editarlos
    @FXML
    private void seleccionarFila() {
        Peliculas p = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
    }

        cboTipo.setValue(p.getTipo());
        cambiarTipo();
        txtTitulo.setText(p.getTitulo());
        txtGenero.setText(p.getGenero());
        txtDuracion.setText(String.valueOf(p.getDuracion()));
        txtPrecioBase.setText(String.valueOf(p.getPrecioBase()));

        if (p instanceof PeliculaHD) {
            txtResolucion.setText(((PeliculaHD) p).getResolucion());
        } else if (p instanceof Pelicula3D) {
            chkLentes.setSelected(((Pelicula3D) p).isIncluyeLentes());
        }
    }
    //si la PELICULA ES HD ACTIVA RESOLUCION Y BLOQUEA LENTES Y SI ES 3D AL REVEZ
    @FXML
    private void cambiarTipo() {
        boolean esHD = "HD".equals(cboTipo.getValue());
        txtResolucion.setDisable(!esHD);
    }
    //PONE LAS PELICULAS DE MYSQL EN UNA TABLA
    private void cargarTabla() {
        try {
            tablaPeliculas.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tablaPeliculas.getItems().clear();
            mostrarError(e.getMessage());
        }
    }

    //lee el formulario y crea la clase herencia correcta que seria hd o 3d
    private Peliculas construirPelicula(int id) {
        String titulo = txtTitulo.getText();
        String genero = txtGenero.getText();
        if (titulo.isEmpty() || genero.isEmpty()) {
            throw  new IllegalArgumentException("Titulo y genero deben ser obligatorio.");
        }
        int duracion = leerEntero(txtDuracion.getText().trim());
        int precioBase = leerEntero(txtPrecioBase.getText().trim());

        if ("HD".equals(cboTipo.getValue())) {
            return new PeliculaHD(id, titulo, genero, duracion, precioBase, txtResolucion.getText());
        } else {
            return new Pelicula3D(id, titulo, genero, duracion, precioBase, chkLentes.isSelected());
        }
    }
    private int leerEntero(String texto) {
        String soloNumeros = texto.replaceAll("[^0-9]","");
        return Integer.parseInt(soloNumeros);
    }

    //muestra mensaje de exito
    private void mostrarMensaje(String texto) {
        lblMensaje.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        lblMensaje.setText(texto);
    }

    //muetsra mensaje de error
    private void mostrarError(String texto) {
        lblMensaje.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
        lblMensaje.setText(texto);
    }






}
