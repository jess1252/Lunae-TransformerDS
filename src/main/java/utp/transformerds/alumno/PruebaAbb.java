
package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

public final class PruebaAbb {

    public static void main(String[] args) {

        IndiceAbb abb = new IndiceAbb();

        long[] ids = {50, 30, 70, 20, 40, 60, 80};

        // Prueba de insercion.
        for (long id : ids) {
            verificar(abb.insertar(crearResultado(id)),
                    "Insercion del ID " + id);
        }

        verificar(abb.cantidad() == 7, "Cantidad de nodos");

        // Prueba de busqueda.
        verificar(abb.buscar(40) != null, "Busqueda existente");
        verificar(abb.buscar(99) == null, "Busqueda inexistente");

        // Prueba de duplicados.
        verificar(!abb.insertar(crearResultado(50)),
                "Rechazo de ID duplicado");

        // Prueba de altura.
        verificar(abb.altura() == 3, "Altura del arbol");

        // Prueba de recorrido inorden.
        long[] esperado = {20, 30, 40, 50, 60, 70, 80};
        Resultado[] orden = abb.enOrden();

        verificar(orden.length == esperado.length,
                "Longitud del recorrido");

        for (int i = 0; i < esperado.length; i++) {
            verificar(orden[i].id() == esperado[i],
                    "Orden correcto en posicion " + i);
        }

        // Eliminar un nodo hoja.
        verificar(abb.eliminar(20), "Eliminar nodo hoja");

        // Eliminar un nodo con un hijo.
        verificar(abb.eliminar(30), "Eliminar nodo con un hijo");

        // Eliminar un nodo con dos hijos.
        verificar(abb.eliminar(50), "Eliminar nodo con dos hijos");

        verificar(abb.buscar(50) == null, "Verificar eliminacion");
        verificar(abb.cantidad() == 4, "Cantidad final");

        verificar(!abb.eliminar(99), "Eliminar ID inexistente");

        System.out.println();
        System.out.println("Todas las pruebas del ABB superadas.");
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

    private static void verificar(boolean condicion, String prueba) {

        if (!condicion) {
            throw new IllegalStateException("ERROR: " + prueba);
        }

        System.out.println("OK: " + prueba);
    }
}
