
package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;
import utp.transformerds.ds.Estructuras;

public final class ComparacionArboles {

    public static void main(String[] args) {

        int[] tamanos = {10, 100, 1000};

        System.out.println("COMPARACION ABB Y AVL");
        System.out.println("---------------------");

        for (int n : tamanos) {

            IndiceAbb abb = new IndiceAbb();
            IndiceAvl avl = new IndiceAvl();

            for (long id = 1; id <= n; id++) {

                Resultado resultado = crearResultado(id);

                abb.insertar(resultado);
                avl.insertar(resultado);
            }

            System.out.println("\nElementos: " + n);
            System.out.println("Altura ABB: " + abb.altura());
            System.out.println("Altura AVL: " + avl.altura());

            long tiempoAbb = medirBusqueda(abb, n);
            long tiempoAvl = medirBusqueda(avl, n);

            System.out.println("Busqueda ABB: "
                    + tiempoAbb + " ns");

            System.out.println("Busqueda AVL: "
                    + tiempoAvl + " ns");
        }
    }

    private static long medirBusqueda(
            Estructuras.Indice indice, int n) {

        // Calentamiento previo.
        for (int i = 0; i < 1000; i++) {
            indice.buscar(n);
        }

        long inicio = System.nanoTime();

        for (int i = 0; i < 1000; i++) {

            if (indice.buscar(n) == null) {
                throw new IllegalStateException(
                        "Resultado no encontrado");
            }
        }

        return (System.nanoTime() - inicio) / 1000;
    }

    private static Resultado crearResultado(long id) {

        return new Resultado(
                new Solicitud(id, "Prueba " + id),
                new String[]{"prueba"},
                new double[]{1.0},
                new String[]{"prueba"}
        );
    }
}
