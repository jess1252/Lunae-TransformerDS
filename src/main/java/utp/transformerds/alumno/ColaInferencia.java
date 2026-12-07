
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Solicitud;

public final class ColaInferencia implements Estructuras.Cola {

    private static final class Nodo {

        final Solicitud solicitud;
        Nodo siguiente;

        Nodo(Solicitud solicitud) {
            this.solicitud = solicitud;
        }
    }

    private Nodo frente;
    private Nodo ultimo;
    private int cantidad;

    @Override
    public void encolar(Solicitud solicitud) {

        Nodo nuevo = new Nodo(solicitud);

        if (ultimo == null) {
            frente = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }

        ultimo = nuevo;
        cantidad++;
    }

    @Override
    public Solicitud frente() {
        return frente == null ? null : frente.solicitud;
    }

    @Override
    public Solicitud desencolar() {

        if (frente == null) {
            return null;
        }

        Solicitud solicitud = frente.solicitud;
        frente = frente.siguiente;

        if (frente == null) {
            ultimo = null;
        }

        cantidad--;

        return solicitud;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }
}
