package utp.transformerds.app;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ai.Evaluacion;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** La cola, la pila y los dos árboles reciben trabajo real de la consola. */
final class ServicioInferencia {
    private final Clasificador modelo;
    private final Estructuras.Cola cola;
    private final Estructuras.Pila historial;
    private final Estructuras.Indice abb;
    private final Estructuras.Indice avl;
    private long siguiente = 1;

    ServicioInferencia(Clasificador modelo, Estructuras ds) {
        this.modelo = modelo;
        cola = ds.cola();
        historial = ds.pila();
        abb = ds.abb();
        avl = ds.avl();
    }

    long encolar(String texto) {
        cola.encolar(new Solicitud(siguiente, texto));
        return siguiente++;
    }

    Resultado procesar() {
        Solicitud solicitud = cola.frente();
        if (solicitud == null) {
            return null;
        }
        Resultado resultado = predecir(modelo, solicitud);
        if (!abb.insertar(resultado)) {
            throw new IllegalStateException("El ABB rechazó un resultado nuevo.");
        }
        if (!avl.insertar(resultado)) {
            abb.eliminar(resultado.id());
            throw new IllegalStateException("El AVL rechazó un resultado nuevo.");
        }
        historial.apilar(resultado);
        cola.desencolar();
        return resultado;
    }
