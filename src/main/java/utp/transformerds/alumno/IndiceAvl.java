
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class IndiceAvl implements Estructuras.Indice {

    private static final class Nodo {

        Resultado resultado;
        Nodo izq;
        Nodo der;
        int altura = 1;

        Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }

    private Nodo raiz;
    private int cantidad;

    private static int altura(Nodo nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private static void actualizarAltura(Nodo nodo) {
        nodo.altura = 1 + Math.max(
                altura(nodo.izq), altura(nodo.der));
    }

    private static int balance(Nodo nodo) {
        return nodo == null ? 0
                : altura(nodo.izq) - altura(nodo.der);
    }

    // Rotacion simple a la derecha.
    private static Nodo rotarDerecha(Nodo y) {

        Nodo x = y.izq;
        Nodo temporal = x.der;

        x.der = y;
        y.izq = temporal;

        actualizarAltura(y);
        actualizarAltura(x);

        return x;
    }

    // Rotacion simple a la izquierda.
    private static Nodo rotarIzquierda(Nodo x) {

        Nodo y = x.der;
        Nodo temporal = y.izq;

        y.izq = x;
        x.der = temporal;

        actualizarAltura(x);
        actualizarAltura(y);

        return y;
    }

    // Restaurar el equilibrio del arbol.
    private static Nodo balancear(Nodo nodo) {

        actualizarAltura(nodo);

        int factor = balance(nodo);

        if (factor > 1) {

            // Caso izquierda-derecha.
            if (balance(nodo.izq) < 0) {
                nodo.izq = rotarIzquierda(nodo.izq);
            }

            return rotarDerecha(nodo);
        }

        if (factor < -1) {

            // Caso derecha-izquierda.
            if (balance(nodo.der) > 0) {
                nodo.der = rotarDerecha(nodo.der);
            }

            return rotarIzquierda(nodo);
        }

        return nodo;
    }

    @Override
    public boolean insertar(Resultado resultado) {

        int anterior = cantidad;

        raiz = insertar(raiz, resultado);

        return cantidad > anterior;
    }

    private Nodo insertar(Nodo nodo, Resultado resultado) {

        if (nodo == null) {
            cantidad++;
            return new Nodo(resultado);
        }

        long id = resultado.id();

        if (id < nodo.resultado.id()) {

            nodo.izq = insertar(nodo.izq, resultado);

        } else if (id > nodo.resultado.id()) {

            nodo.der = insertar(nodo.der, resultado);

        } else {

            return nodo;
        }

        return balancear(nodo);
    }

    @Override
    public Resultado buscar(long id) {

        Nodo actual = raiz;

        while (actual != null) {

            if (id < actual.resultado.id()) {

                actual = actual.izq;

            } else if (id > actual.resultado.id()) {

                actual = actual.der;

            } else {

                return actual.resultado;
            }
        }

        return null;
    }

    @Override
    public boolean eliminar(long id) {

        int anterior = cantidad;

        raiz = eliminar(raiz, id);

        return cantidad < anterior;
    }

    private Nodo eliminar(Nodo nodo, long id) {

        if (nodo == null) {
            return null;
        }

        if (id < nodo.resultado.id()) {

            nodo.izq = eliminar(nodo.izq, id);

        } else if (id > nodo.resultado.id()) {

            nodo.der = eliminar(nodo.der, id);

        } else {

            cantidad--;

            if (nodo.izq == null) {
                return nodo.der;
            }

            if (nodo.der == null) {
                return nodo.izq;
            }

            Nodo sucesor = minimo(nodo.der);

            nodo.resultado = sucesor.resultado;

            cantidad++;

            nodo.der = eliminar(
                    nodo.der, sucesor.resultado.id());
        }

        return balancear(nodo);
    }

    private Nodo minimo(Nodo nodo) {

        while (nodo.izq != null) {
            nodo = nodo.izq;
        }

        return nodo;
    }

    @Override
    public Resultado[] enOrden() {

        Resultado[] arreglo = new Resultado[cantidad];

        int[] indice = {0};

        inorden(raiz, arreglo, indice);

        return arreglo;
    }

    private void inorden(
            Nodo nodo, Resultado[] arreglo, int[] indice) {

        if (nodo == null) {
            return;
        }

        inorden(nodo.izq, arreglo, indice);

        arreglo[indice[0]++] = nodo.resultado;

        inorden(nodo.der, arreglo, indice);
    }

    @Override
    public int cantidad() {
        return cantidad;
    }

    @Override
    public int altura() {
        return altura(raiz);
    }
}
