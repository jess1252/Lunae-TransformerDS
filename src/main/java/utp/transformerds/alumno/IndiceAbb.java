
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class IndiceAbb implements Estructuras.Indice {

    private static final class Nodo {

        Resultado resultado;
        Nodo izq;
        Nodo der;

        Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }

    private Nodo raiz;
    private int cantidad;

    // Insertar un resultado sin permitir IDs duplicados.
    @Override
    public boolean insertar(Resultado resultado) {

        if (raiz == null) {
            raiz = new Nodo(resultado);
            cantidad++;
            return true;
        }

        return insertar(raiz, resultado);
    }

    private boolean insertar(Nodo nodo, Resultado resultado) {

        long clave = resultado.id();

        if (clave < nodo.resultado.id()) {

            if (nodo.izq == null) {
                nodo.izq = new Nodo(resultado);
                cantidad++;
                return true;
            }

            return insertar(nodo.izq, resultado);

        } else if (clave > nodo.resultado.id()) {

            if (nodo.der == null) {
                nodo.der = new Nodo(resultado);
                cantidad++;
                return true;
            }

            return insertar(nodo.der, resultado);
        }

        return false;
    }

    // Buscar un resultado mediante su ID.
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

    // Eliminar un resultado del árbol.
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

            // Caso de un nodo con dos hijos.
            Nodo sucesor = minimo(nodo.der);
            nodo.resultado = sucesor.resultado;

            cantidad++;
            nodo.der = eliminar(
                nodo.der, sucesor.resultado.id()
            );
        }

        return nodo;
    }

    private Nodo minimo(Nodo nodo) {

        while (nodo.izq != null) {
            nodo = nodo.izq;
        }

        return nodo;
    }

    // Recorrido inorden.
    @Override
    public Resultado[] enOrden() {

        Resultado[] resultados = new Resultado[cantidad];
        int[] indice = {0};

        inorden(raiz, resultados, indice);

        return resultados;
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

    private int altura(Nodo nodo) {

        if (nodo == null) {
            return 0;
        }

        return 1 + Math.max(
            altura(nodo.izq), altura(nodo.der)
        );
    }
}
