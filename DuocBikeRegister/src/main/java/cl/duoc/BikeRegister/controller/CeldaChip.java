package cl.duoc.BikeRegister.controller;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;

// Celda de tabla que muestra el texto como una etiqueta de color ("chip").
// Herencia: extiende TableCell y sobrescribe updateItem(), que JavaFX llama
// cada vez que la celda debe mostrar un valor nuevo.
public class CeldaChip<S> extends TableCell<S, String> {

    @Override
    protected void updateItem(String texto, boolean vacia) {
        super.updateItem(texto, vacia);
        setText(null);
        if (vacia || texto == null) {
            setGraphic(null);
            return;
        }
        Label chip = new Label("● " + texto);
        if (texto.equals("Ingreso") || texto.equals("Dentro")) {
            chip.getStyleClass().add("chip-dentro");      // verde
        } else if (texto.startsWith("Dentro")) {
            chip.getStyleClass().add("chip-aviso");       // amarillo: "Dentro +12 h"
        } else {
            chip.getStyleClass().add("chip-fuera");       // gris: "Salida", "Salió"
        }
        setGraphic(chip);
    }
}
