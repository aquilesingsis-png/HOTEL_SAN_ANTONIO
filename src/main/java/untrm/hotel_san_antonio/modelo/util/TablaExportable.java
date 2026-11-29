package untrm.hotel_san_antonio.modelo.util;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Una tabla lista para guardarse como PDF o como Excel.
 *
 * @param titulo      titulo del informe
 * @param hoja        nombre de la hoja de Excel
 * @param descripcion lineas bajo el titulo (filtros usados, fecha de emision...)
 * @param encabezados nombres de las columnas
 * @param filas       los datos, todo como texto
 * @param numericas   indices de las columnas con importes: van a la derecha y en Excel son numeros
 * @param pesos       ancho relativo de cada columna
 * @param resumen     pares etiqueta / valor que se muestran al final (totales)
 */
public record TablaExportable(String titulo, String hoja, List<String> descripcion, List<String> encabezados,
                              List<List<String>> filas, Set<Integer> numericas, double[] pesos,
                              List<String[]> resumen) {

    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (!(otro instanceof TablaExportable t)) return false;
        return titulo.equals(t.titulo) && hoja.equals(t.hoja) && descripcion.equals(t.descripcion)
                && encabezados.equals(t.encabezados) && filas.equals(t.filas) && numericas.equals(t.numericas)
                && Arrays.equals(pesos, t.pesos) && resumen.equals(t.resumen);
    }

    @Override
    public int hashCode() {
        int resultado = titulo.hashCode();
        resultado = 31 * resultado + hoja.hashCode();
        resultado = 31 * resultado + descripcion.hashCode();
        resultado = 31 * resultado + encabezados.hashCode();
        resultado = 31 * resultado + filas.hashCode();
        resultado = 31 * resultado + numericas.hashCode();
        resultado = 31 * resultado + Arrays.hashCode(pesos);
        resultado = 31 * resultado + resumen.hashCode();
        return resultado;
    }

    @Override
    public String toString() {
        return "TablaExportable[titulo=" + titulo + ", hoja=" + hoja + ", descripcion=" + descripcion
                + ", encabezados=" + encabezados + ", filas=" + filas + ", numericas=" + numericas
                + ", pesos=" + Arrays.toString(pesos) + ", resumen=" + resumen + "]";
    }
}
