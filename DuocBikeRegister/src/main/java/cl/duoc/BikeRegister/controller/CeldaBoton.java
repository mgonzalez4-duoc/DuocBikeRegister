package cl.duoc.BikeRegister.controller;

import javafx.scene.control.Button;
import javafx.scene.control.TableCell;

import java.util.function.Consumer;

// Celda de tabla con un boton (por ejemplo "Salida" en cada fila).
// Consumer<S> es "algo que recibe la fila y hace una accion"; se pasa con una lambda:
//     new CeldaBoton<>("Salida", visita -> registrarSalidaDe(visita))
public class CeldaBoton<S> extends TableCell<S, String> {

    private final Button boton;

    public CeldaBoton(String texto, Consumer<S> accion) {
        boton = new Button(texto);
        boton.getStyleClass().add("boton-secundario");
        // getTableRow().getItem() es el objeto de la fila donde esta el boton
        boton.setOnAction(evento -> accion.accept(getTableRow().getItem()));
    }

    @Override
    protected void updateItem(String valor, boolean vacia) {
        super.updateItem(valor, vacia);
        setText(null);
        if (vacia) {
            setGraphic(null);
        } else {
            setGraphic(boton);
        }
    }
}
