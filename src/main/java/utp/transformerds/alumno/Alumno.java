
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class Alumno implements Estructuras {

    @Override
    public Repositorio repositorio() {
        return new RepositorioEnlazado();
    }

    @Override
    public Cola cola() {
        return new ColaInferencia();
    }

    @Override
    public Pila pila() {
        return new PilaHistorial();
    }

    @Override
    public Indice abb() {
        return new IndiceAbb();
    }

    @Override
    public Indice avl() {
        return new IndiceAvl();
    }

    @Override
    public Etiquetas etiquetas() {
        return new ArregloEtiquetas();
    }

    @Override
    public Matriz matriz(int clases, boolean multi) {
        return new MatrizConfusion(clases, multi);
    }
}
