package cl.duoc.BikeRegister.config;

public class Configuracion {

    // RN-03: cada estudiante puede registrar como maximo 2 vehiculos
    public static final int MAX_VEHICULOS_POR_USUARIO = 2;

    // RN-09: cantidad de estacionamientos del recinto
    public static final int CAPACIDAD_ESTACIONAMIENTOS = 50;

    private Configuracion() {
        // no se crean objetos de esta clase: solo se usan sus constantes
    }
}