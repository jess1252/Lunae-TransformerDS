
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class MatrizConfusion implements Estructuras.Matriz {

    private final int[][] celdas;
    private final boolean multi;
    private final int clases;

    public MatrizConfusion(int clases, boolean multi) {

        if (clases <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de clases debe ser positiva");
        }

        this.clases = clases;
        this.multi = multi;
        this.celdas = new int[clases][multi ? 4 : clases];
    }

    @Override
    public void registrar(int[] reales, int[] predichas) {

        validar(reales);
        validar(predichas);

        // Clasificacion de una sola etiqueta.
        if (!multi) {

            if (reales.length != 1 || predichas.length != 1) {
                throw new IllegalArgumentException(
                        "Se requiere una etiqueta por muestra");
            }

            celdas[reales[0]][predichas[0]]++;
            return;
        }

        // Clasificacion multietiqueta.
        for (int k = 0; k < clases; k++) {

            boolean real = contiene(reales, k);
            boolean predicha = contiene(predichas, k);

            if (real && predicha) {

                celdas[k][3]++; // TP

            } else if (!real && predicha) {

                celdas[k][1]++; // FP

            } else if (real && !predicha) {

                celdas[k][2]++; // FN

            } else {

                celdas[k][0]++; // TN
            }
        }
    }

    private void validar(int[] etiquetas) {

        if (etiquetas == null) {
            throw new IllegalArgumentException(
                    "El arreglo no puede ser nulo");
        }

        for (int etiqueta : etiquetas) {

            if (etiqueta < 0 || etiqueta >= clases) {
                throw new IllegalArgumentException(
                        "Indice de etiqueta invalido: " + etiqueta);
            }
        }
    }

    private static boolean contiene(int[] arreglo, int valor) {

        for (int elemento : arreglo) {

            if (elemento == valor) {
                return true;
            }
        }

        return false;
    }

    // Copia profunda para proteger los datos internos.
    @Override
    public int[][] copia() {

        int[][] resultado = new int[celdas.length][];

        for (int i = 0; i < celdas.length; i++) {
            resultado[i] = celdas[i].clone();
        }

        return resultado;
    }
}
