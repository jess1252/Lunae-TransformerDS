package utp.transformerds.alumno;

import java.util.Arrays;

public final class PruebaEtiquetasMatriz {

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("ERROR: " + mensaje);
        }
        System.out.println("OK: " + mensaje);
    }

    public static void main(String[] args) {

        var alumno = new Alumno();

        String[] clases = {"Alarma", "Musica", "Clima"};

        System.out.println("PRUEBAS DE ETIQUETAS");

        var etiquetas = alumno.etiquetas();

        verificar(Arrays.equals(
                etiquetas.codificar(clases, new String[]{"Alarma"}),
                new int[]{0}), "Etiqueta Alarma");

        verificar(Arrays.equals(
                etiquetas.codificar(clases, new String[]{"Musica"}),
                new int[]{1}), "Etiqueta Musica");

        verificar(Arrays.equals(
                etiquetas.codificar(clases, new String[]{"Clima"}),
                new int[]{2}), "Etiqueta Clima");

        System.out.println("\nMATRIZ DE CONFUSION SIMPLE");

        var matriz = alumno.matriz(3, false);

        matriz.registrar(new int[]{0}, new int[]{0});
        matriz.registrar(new int[]{1}, new int[]{2});
        matriz.registrar(new int[]{2}, new int[]{2});

        int[][] datos = matriz.copia();

        verificar(datos[0][0] == 1, "Prediccion correcta Alarma");
        verificar(datos[1][2] == 1, "Error de clasificacion");
        verificar(datos[2][2] == 1, "Prediccion correcta Clima");

        datos[0][0] = 99;

        verificar(matriz.copia()[0][0] == 1,
                "Proteccion de datos internos");

        System.out.println("\nMATRIZ MULTIETIQUETA");

        var multi = alumno.matriz(3, true);

        multi.registrar(new int[]{0}, new int[]{0, 1});

        int[][] m = multi.copia();

        verificar(m[0][3] == 1, "Verdadero positivo");
        verificar(m[1][1] == 1, "Falso positivo");
        verificar(m[2][0] == 1, "Verdadero negativo");

        multi.registrar(new int[]{2}, new int[]{});

        verificar(multi.copia()[2][2] == 1, "Falso negativo");

        System.out.println("\nTODAS LAS PRUEBAS SUPERADAS");
    }
}