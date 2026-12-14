package cl.duoc.BikeRegister.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class RegistroAcceso {

    private int id;
    private Vehiculo vehiculo;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;

    public RegistroAcceso(){}

    public RegistroAcceso(Vehiculo vehiculo, LocalDateTime fechaIngreso) {
        this.vehiculo = vehiculo;
        this.fechaIngreso = fechaIngreso;
    }

    public boolean estaDentro() {
        return fechaSalida == null;
    }

    public Duration getDuracion() {
        LocalDateTime fin = fechaSalida;
        if (fin == null){
            fin = LocalDateTime.now();
        }
        return Duration.between(fechaIngreso, fin);
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public Vehiculo getVehiculo(){
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo){
        this.vehiculo = vehiculo;
    }

    public LocalDateTime getFechaIngreso(){
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso){
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaSalida(){
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida){
        this.fechaSalida = fechaSalida;
    }
}
