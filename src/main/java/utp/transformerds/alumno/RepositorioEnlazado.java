package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

/**
 * REPOSITORIO CON LISTA ENLAZADA SIMPLE
 * ======================================
 * Almacena muestras de entrenamiento en una lista enlazada donde cada nodo
 * apunta al siguiente. Se mantiene el orden en que se insertaron los datos.
 *
 * Estructura en memoria:
 *   cabeza -> [Nodo A] -> [Nodo B] -> [Nodo C] -> null
 *                                        ^
 *                                       cola
 *
 * Operaciones y su complejidad:
 *   - insertar : O(n) por la verificación de duplicados
 *   - buscar   : O(n) recorre nodo a nodo hasta encontrar el ID
 *   - eliminar : O(n) igual, recorre hasta encontrarlo
 *   - recorrer : O(n) copia todos los nodos a un arreglo
 *   - cantidad : O(1) usa un contador interno
 */
public final class RepositorioEnlazado implements Estructuras.Repositorio {

    // ── Nodo interno ──────────────────────────────────────────────────────
    // Cada nodo guarda una muestra y una referencia al siguiente nodo.
    // Es privado y estático: solo existe para uso interno de esta clase.
    private static final class Nodo {
        Muestra muestra;   // dato almacenado en este nodo
        Nodo siguiente;    // enlace al próximo nodo (null si es el último)

        Nodo(Muestra muestra) {
            this.muestra = muestra;
        }
    }

    // Referencia al primer nodo de la lista (null si está vacía)
    private Nodo cabeza;

    // Referencia al último nodo (permite insertar al final en O(1))
    private Nodo cola;

    // Cantidad de elementos actualmente en la lista
    private int tamaño;

    /**
     * Inserta una muestra al final de la lista.
     * Rechaza la inserción si ya existe una muestra con el mismo ID.
     * Retorna true si se insertó, false si el ID ya existía.
     */
    public boolean insertar(Muestra muestra) {
        // Recorremos toda la lista buscando un ID igual al nuevo
        for (Nodo n = cabeza; n != null; n = n.siguiente) {
            if (n.muestra.id().equals(muestra.id())) {
                return false; // ID duplicado: no se inserta
            }
        }

        Nodo nuevo = new Nodo(muestra);

        if (cola == null) {
            // Lista vacía: el nuevo nodo es cabeza Y cola a la vez
            cabeza = nuevo;
            cola = nuevo;
        } else {
            // Lista con elementos: enlazamos al final y movemos cola
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamaño++;
        return true;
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
/**
     * Retorna la cantidad de muestras almacenadas actualmente.
     */
    public int cantidad() {
        return tamaño;
    }

    /**
     * Devuelve un arreglo nuevo con todas las muestras en orden de inserción.
     * Es una COPIA: modificar el arreglo no afecta la lista interna.
     */
    public Muestra[] recorrer() {
        Muestra[] resultado = new Muestra[tamaño];
        int i = 0;
        for (Nodo n = cabeza; n != null; n = n.siguiente) {
            resultado[i++] = n.muestra;
        }
        return resultado;
    }
}
