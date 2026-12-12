package cl.duoc.BikeRegister;

import cl.duoc.BikeRegister.model.RutUtil;

import java.sql.SQLOutput;

public class PruebaRut {

    public static void main(String[] args){
        probar("12345678", "5", true);
        probar("10000013", "K", true);
        probar("10000013", "k", true);
        probar("10000004", "0", true);
        probar("9876543", "3", true);
        probar("12345678", "9", false);
        probar("12.345.678", "5", false);
        probar("123", "1", false);
        probar("", "5", false);
    }

    private static void probar(String rut, String dv, boolean esperado){

        boolean resultado = RutUtil.esValido(rut, dv);
        String marca = "OK ";
        if (resultado != esperado){
            marca = "FALLA";
        }
        String calculado = "-";
        if(rut.matches("\\d{7,8}")){
            calculado = RutUtil.calcularDv(rut);
        }
        System.out.println(marca + " " + rut + "-" + dv + " -> " + resultado + " (DV calculado: " + calculado + ")");
    }
}
