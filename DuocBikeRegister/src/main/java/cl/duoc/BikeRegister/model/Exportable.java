package cl.duoc.BikeRegister.model;

// Interfaz para todo lo que se puede exportar como una fila de tabla.
public interface Exportable {

    // Nombres de las columnas
    String[] encabezados();

    // Valores de esta fila, en el mismo orden que los encabezados
    String[] valores();
}