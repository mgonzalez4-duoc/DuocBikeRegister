package cl.duoc.BikeRegister.controller;

import javafx.scene.shape.SVGPath;

// Iconos de la interfaz, dibujados con SVGPath (lineas en un cuadro de 24 x 24).
// El color y el grosor los pone el CSS (clase "icono").
public class Iconos {

    public static final String BICICLETA = "M5.5 17.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7z M18.5 17.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7z M15 6a1 1 0 1 0 0-2 1 1 0 0 0 0 2z M12 17.5V14l-3-3 4-3 2 3h2";
    public static final String INICIO = "M3 10.5 12 3l9 7.5 M5 9v11h14V9 M10 20v-6h4v6";
    public static final String ACCESO = "M14 3h5a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-5 M3 12h12 M11 8l4 4-4 4";
    public static final String ESTUDIANTES = "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M22 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75";
    public static final String HISTORIAL = "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M12 6v6l4 2";
    public static final String SALIDA = "M10 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5 M16 17l5-5-5-5 M21 12H9";
    public static final String DESCARGAR = "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4 M7 10l5 5 5-5 M12 15V3";
    public static final String ARCHIVO = "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z M14 2v6h6";
    public static final String PAPELERA = "M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2";

    // Crea el icono listo para poner en un boton: boton.setGraphic(Iconos.crear(Iconos.INICIO))
    public static SVGPath crear(String forma) {
        SVGPath icono = new SVGPath();
        icono.setContent(forma);
        icono.getStyleClass().add("icono");
        return icono;
    }
}
