package controllers;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Producto;

public class VentasController implements Initializable {

    // --- TABLA INVENTARIO ---
    @FXML private TableView<Producto> tablaInventario;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    // --- TABLA CARRITO ---
    @FXML private TableView<Producto> tablaCarrito;
    @FXML private TableColumn<Producto, String> colNombreCarr;
    @FXML private TableColumn<Producto, Double> colPrecioCarr;

    @FXML private Label labelTotal;

    private ObservableList<Producto> listaInventario;
    private ObservableList<Producto> listaCarrito;
    private double total = 0.0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listaInventario = FXCollections.observableArrayList();
        listaCarrito = FXCollections.observableArrayList();

        // Configurar columnas (deben coincidir con los atributos de Producto.java)
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        colNombreCarr.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecioCarr.setCellValueFactory(new PropertyValueFactory<>("precio"));

        tablaInventario.setItems(listaInventario);
        tablaCarrito.setItems(listaCarrito);

        cargarProductosDelProfesor();
    }

    private void cargarProductosDelProfesor() {
        // Leemos 'productos.dat' desde la raíz del proyecto
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("productos.dat"))) {
            ArrayList<Producto> datos = (ArrayList<Producto>) ois.readObject();
            listaInventario.addAll(datos);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error leyendo productos.dat: " + e.getMessage()).show();
            e.printStackTrace();
        }
    }

    @FXML
    private void agregarAlCarrito(ActionEvent event) {
        Producto p = tablaInventario.getSelectionModel().getSelectedItem();
        if (p != null && p.getStock() > 0) {
            p.setStock(p.getStock() - 1); // Bajamos stock
            listaCarrito.add(p);          // Agregamos al carrito
            
            total += p.getPrecio();
            labelTotal.setText("Total: $" + total);
            
            tablaInventario.refresh();    // Refrescamos para ver el stock bajar
        } else {
            new Alert(Alert.AlertType.WARNING, "Sin stock o sin selección").show();
        }
    }
    
    @FXML
    private void confirmarCompra(ActionEvent event) {
        if (!listaCarrito.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Compra por $" + total + " confirmada.").show();
            // Aquí iría la lógica para guardar el ticket.txt
            listaCarrito.clear();
            total = 0;
            labelTotal.setText("Total: $0.0");
        }
    }
}