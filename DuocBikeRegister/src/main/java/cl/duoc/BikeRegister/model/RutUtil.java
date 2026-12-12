package cl.duoc.BikeRegister.model;

public class RutUtil {

    public static String calcularDv(String rut){
        int suma = 0;
        int multiplicador = 2;

        for (int i = rut.length() -1; i >=0; i--){
            int digito = Character.getNumericValue(rut.charAt(i));
            suma = suma + digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7){
                multiplicador = 2;
            }
        }

        int resultado = 11 - (suma % 11);
        if (resultado == 11){
            return "0";
        } else if (resultado == 10){
            return "K";
        } else {
            return String.valueOf(resultado);
        }
    }

    public static boolean esValido(String rut, String dv){
        if (rut == null || dv == null){
            return false;
        }

        rut = rut.trim();
        dv = dv.trim().toUpperCase();

        if (!rut.matches("\\d{7,8}")){
            return false;
        }
        return calcularDv(rut).equals(dv);
    }

    public static String formatear(String rut, String dv){
        String conPuntos = "";
        int contador = 0;
        for (int i = rut.length() - 1; i>=0; i--){
            conPuntos = rut.charAt(i) + conPuntos;
            contador ++;
            if (contador == 3 && i > 0){
                conPuntos = "." + conPuntos;
                contador = 0;
            }
        }
        return conPuntos + "-" + dv.toUpperCase();
    }


}
