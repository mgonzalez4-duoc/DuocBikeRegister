package cl.duoc.BikeRegister.controller;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.layout.VBox;

// Celda de tabla con dos lineas: un titulo en negrita y un detalle gris.
// El valor de la columna se escribe con un salto de linea: "Ana Pérez\n12.345.678-5"
public class CeldaDosLineas<S> extends TableCell<S, String> {

    @Override
    protected void updateItem(String texto, boolean vacia) {
        super.updateItem(texto, vacia);
        setText(null);
        if (vacia || texto == null) {
            setGraphic(null);
            return;
        }
        String[] partes = texto.split("\n");
        Label titulo = new Label(partes[0]);
        titulo.getStyleClass().add("celda-titulo");
        VBox caja = new VBox(1, titulo);
        if (partes.length > 1) {
            Label detalle = new Label(partes[1]);
            detalle.getStyleClass().add("celda-detalle");
            caja.getChildren().add(detalle);
        }
        setGraphic(caja);
    }
}
