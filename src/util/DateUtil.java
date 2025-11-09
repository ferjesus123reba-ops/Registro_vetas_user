
package util;


import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
    public static Date convertirFecha(Object valor) {
        try {
            if (valor instanceof java.util.Date) {
                return (Date) valor;
            }
            String fechaStr = valor.toString();
            return new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr);
        } catch (Exception e) {
            return new Date();
        }
    }
}
