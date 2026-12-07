
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class ArregloEtiquetas implements Estructuras.Etiquetas {

    @Override
    public int[] codificar(String[] clases, String[] etiquetas) {

        int[] resultado = new int[etiquetas.length];
        boolean[] utilizadas = new boolean[clases.length];

        for (int i = 0; i < etiquetas.length; i++) {

            int indice = -1;

            // Buscar la posición de la etiqueta.
            for (int j = 0; j < clases.length; j++) {
                if (clases[j].equals(etiquetas[i])) {
                    indice = j;
                    break;
                }
            }

            // Validar etiquetas desconocidas o repetidas.
            if (indice == -1 || utilizadas[indice]) {
                throw new IllegalArgumentException(
                    "Etiqueta desconocida o repetida: " + etiquetas[i]
                );
            }

            utilizadas[indice] = true;
            resultado[i] = indice;
        }

        return resultado;
    }
}
