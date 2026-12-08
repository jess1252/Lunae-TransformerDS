package utp.transformerds.alumno;

import utp.transformerds.ds.Solicitud;
import utp.transformerds.ds.Resultado;

public final class PruebaColaPila {

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("ERROR: " + mensaje);
        }

        System.out.println("OK: " + mensaje);
    }

    public static void main(String[] args) {

        var alumno = new Alumno();

        Solicitud s1 = new Solicitud(1, "Alarma");
        Solicitud s2 = new Solicitud(2, "Musica");

        String[] clases = {"Alarma", "Musica", "Clima"};

        Resultado r1 = new Resultado(
                s1, clases,
                new double[]{0.9, 0.05, 0.05},
                new String[]{"Alarma"});

        Resultado r2 = new Resultado(
                s2, clases,
                new double[]{0.05, 0.9, 0.05},
                new String[]{"Musica"});

        System.out.println("PRUEBAS DE COLA FIFO");

        var cola = alumno.cola();

        verificar(cola.cantidad() == 0, "Cola inicial vacia");
        verificar(cola.frente() == null, "Frente vacio");
        verificar(cola.desencolar() == null, "Salida vacia");

        cola.encolar(s1);
        cola.encolar(s2);

        verificar(cola.cantidad() == 2, "Cantidad de solicitudes");
        verificar(cola.frente().id() == 1, "Frente correcto");
        verificar(cola.desencolar().id() == 1, "Primera salida FIFO");
        verificar(cola.desencolar().id() == 2, "Segunda salida FIFO");
        verificar(cola.cantidad() == 0, "Cola final vacia");

        cola.encolar(s1);

        verificar(cola.desencolar().id() == 1, "Reutilizar cola");

        System.out.println("\nPRUEBAS DE PILA LIFO");

        var pila = alumno.pila();

        verificar(pila.cantidad() == 0, "Pila inicial vacia");
        verificar(pila.cima() == null, "Cima vacia");
        verificar(pila.desapilar() == null, "Salida vacia");

        pila.apilar(r1);
        pila.apilar(r2);

        verificar(pila.cantidad() == 2, "Cantidad de resultados");
        verificar(pila.cima().id() == 2, "Cima correcta");
        verificar(pila.desapilar().id() == 2, "Primera salida LIFO");
        verificar(pila.desapilar().id() == 1, "Segunda salida LIFO");
        verificar(pila.cantidad() == 0, "Pila final vacia");

        pila.apilar(r1);

        verificar(pila.desapilar().id() == 1, "Reutilizar pila");

        System.out.println("\nTODAS LAS PRUEBAS SUPERADAS");
    }
}