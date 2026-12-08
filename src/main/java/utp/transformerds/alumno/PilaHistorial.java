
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
