
package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

public final class PruebaAvl {

    public static void main(String[] args) {

        // Comprobar los cuatro casos de rotacion.
        probarRotacion("LL", new long[]{30, 20, 10});
        probarRotacion("RR", new long[]{10, 20, 30});
        probarRotacion("LR", new long[]{30, 10, 20});
        probarRotacion("RL", new long[]{10, 30, 20});

        IndiceAvl avl = new IndiceAvl();

        // Insertar 100 elementos consecutivos.
        for (long id = 1; id <= 100; id++) {
            verificar(avl.insertar(crearResultado(id)),
                    "Insercion del ID " + id);
        }

        verificar(avl.cantidad() == 100,
                "Cantidad de elementos");

        verificar(avl.altura() <= 8,
                "Altura controlada del AVL");

        // Comprobar busquedas.
        verificar(avl.buscar(50) != null,
                "Busqueda existente");

        verificar(avl.buscar(200) == null,
                "Busqueda inexistente");

        // Comprobar IDs duplicados.
        verificar(!avl.insertar(crearResultado(50)),
                "Rechazo de ID duplicado");

        // Eliminar los primeros 50 elementos.
        for (long id = 1; id <= 50; id++) {
            verificar(avl.eliminar(id),
                    "Eliminar ID " + id);
        }

        verificar(avl.cantidad() == 50,
                "Cantidad despues de eliminar");

        verificar(avl.altura() <= 7,
                "Altura despues de eliminar");

        verificar(avl.buscar(25) == null,
                "Verificar ID eliminado");

        verificar(!avl.eliminar(200),
                "Eliminar ID inexistente");

        // Comprobar recorrido inorden.
        Resultado[] orden = avl.enOrden();

        verificar(orden.length == 50,
                "Longitud del recorrido");

        for (int i = 0; i < orden.length; i++) {
            verificar(orden[i].id() == i + 51,
                    "Orden correcto en posicion " + i);
        }

        System.out.println();
        System.out.println("Todas las pruebas del AVL superadas.");
    }

    private static void probarRotacion(
            String nombre, long[] ids) {

        IndiceAvl avl = new IndiceAvl();

        for (long id : ids) {
            avl.insertar(crearResultado(id));
        }

        verificar(avl.altura() == 2,
                "Rotacion " + nombre);

        Resultado[] orden = avl.enOrden();

        verificar(orden.length == 3
                && orden[0].id() == 10
                && orden[1].id() == 20
                && orden[2].id() == 30,
                "Inorden de rotacion " + nombre);
    }

    private static Resultado crearResultado(long id) {

        Solicitud solicitud = new Solicitud(id, "Prueba " + id);

        return new Resultado(
                solicitud,
                new String[]{"prueba"},
                new double[]{1.0},
                new String[]{"prueba"}
        );
    }

    private static void verificar(
            boolean condicion, String prueba) {

        if (!condicion) {
            throw new IllegalStateException("ERROR: " + prueba);
        }

        System.out.println("OK: " + prueba);
    }
}
