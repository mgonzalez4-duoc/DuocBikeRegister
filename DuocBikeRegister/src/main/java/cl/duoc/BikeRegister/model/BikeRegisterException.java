package cl.duoc.BikeRegister.model;

public class BikeRegisterException extends Exception {

    public BikeRegisterException(String mensaje){
        super(mensaje);
    }

    public BikeRegisterException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }


}
