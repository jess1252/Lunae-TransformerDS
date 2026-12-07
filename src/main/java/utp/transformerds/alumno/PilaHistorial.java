
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class PilaHistorial implements Estructuras.Pila {

    private static final class Nodo {

        final Resultado resultado;
        final Nodo abajo;

        Nodo(Resultado resultado, Nodo abajo) {
            this.resultado = resultado;
            this.abajo = abajo;
        }
    }

    private Nodo cima;
    private int cantidad;

    @Override
    public void apilar(Resultado resultado) {
        cima = new Nodo(resultado, cima);
        cantidad++;
    }

    @Override
    public Resultado cima() {
        return cima == null ? null : cima.resultado;
    }

    @Override
    public Resultado desapilar() {

        if (cima == null) {
            return null;
        }

        Resultado resultado = cima.resultado;
        cima = cima.abajo;
        cantidad--;

        return resultado;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }
}
/**
     * Busca una muestra por su ID recorriendo la lista de inicio a fin.
     * Retorna la muestra si la encuentra, o null si no existe.
     */
    public Muestra buscar(String id) {
        for (Nodo n = cabeza; n != null; n = n.siguiente) {
            if (n.muestra.id().equals(id)) {
                return n.muestra;
            }
        }
        return null;
    }

    /**
     * Elimina la muestra con el ID dado.
     * Maneja 3 casos: eliminar cabeza, eliminar cola, eliminar nodo del medio.
     * Retorna true si se eliminó, false si el ID no existía.
     */
    public boolean eliminar(String id) {
        Nodo anterior = null;
        for (Nodo n = cabeza; n != null; n = n.siguiente) {
            if (n.muestra.id().equals(id)) {
                if (anterior == null) {
                    // Caso 1: el nodo a eliminar es la cabeza
                    cabeza = n.siguiente;
                } else {
                    // Caso 2 y 3: saltamos el nodo enlazando anterior con siguiente
                    anterior.siguiente = n.siguiente;
                }
                if (n.siguiente == null) {
                    // El nodo eliminado era la cola: actualizamos cola
                    cola = anterior;
                }
                tamaño--;
                return true;
            }
            anterior = n;
        }
        return false; // No se encontró el ID
    }
