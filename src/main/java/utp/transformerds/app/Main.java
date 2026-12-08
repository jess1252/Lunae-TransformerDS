package utp.transformerds.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import utp.transformerds.ai.Ajuste;
import utp.transformerds.ai.Evaluacion;
import utp.transformerds.ai.Preentrenamiento;
import utp.transformerds.ai.VerificarMotor;
import utp.transformerds.alumno.Alumno;
import utp.transformerds.data.Massive;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Referencia;
import utp.transformerds.ds.Solicitud;

public final class Main {
    private static final String DATOS = "data/massive-es";
    private static final String BASE = "modelo/base.tds";
    private static final String SALIDA = "resultados";
    private static final String MODELO = "resultados/modelo.tds";
    private static final int EPOCAS = 14;

    private Main() {}

    public static void main(String[] args) {
        try {
            ejecutar(args.length == 0 ? new String[]{"ventana"} : args);
        } catch (IOException | IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

private static void ejecutar(String[] args) throws IOException {
        switch (args[0]) {
            case "demo" -> demo(new Opciones(args, "ds", "salida", "epocas"));
            case "entrenar" -> entrenar(new Opciones(args, "datos", "base", "salida", "epocas",
                    "lote", "tasa", "semilla", "modo", "ds"));
            case "evaluar" -> evaluar(new Opciones(args, "modelo", "datos", "salida", "ds"));
            case "predecir" -> {
                var o = new Opciones(args, "modelo", "texto");
                var modelo = Ajuste.cargar(o.ruta("modelo", MODELO));
                ServicioInferencia.mostrar(ServicioInferencia.predecir(modelo, new Solicitud(1, o.requerida("texto"))));
            }
            case "consola" -> {
                var o = new Opciones(args, "modelo", "ds");
                consola(new ServicioInferencia(Ajuste.cargar(o.ruta("modelo", MODELO)), o.estructuras()));
            }
            case "preparar-massive" -> {
                var o = new Opciones(args, "origen", "datos");
                Massive.preparar(Path.of(o.requerida("origen")), o.ruta("datos", "resultados/massive-es"));
            }
            case "preentrenar" -> {
                var o = new Opciones(args, "corpus", "base", "epocas", "semilla");
                int epocas = o.entero("epocas", 8);
                if (epocas < 1 || epocas > 100) {
                    throw new IllegalArgumentException("El preentrenamiento admite 1–100 épocas.");
                }
                Preentrenamiento.ejecutar(o.ruta("corpus", DATOS + "/pretrain.txt"),
                        o.ruta("base", "resultados/base.tds"), epocas, o.largo("semilla", 2026));
            }
            case "ventana" -> {
                var o = new Opciones(args, "modelo");
                InterfazSwing.abrir(Ajuste.cargar(o.ruta("modelo", MODELO)));
            }
            case "servidor" -> {
                var o = new Opciones(args, "modelo", "puerto");
                int puerto = o.entero("puerto", 8080);
                if (puerto < 1024 || puerto > 65535) {
                    throw new IllegalArgumentException("El puerto debe estar entre 1024 y 65535.");
                }
                ServidorHttp.iniciar(Ajuste.cargar(o.ruta("modelo", MODELO)), puerto);
                // Bloquear el hilo principal para mantener el servidor vivo
                try { Thread.currentThread().join(); } catch (InterruptedException ignored) {}
            }
            case "verificar" -> {
                var o = new Opciones(args, "solo");
                if (!VerificarEstructuras.ejecutar(o.valor("solo", "todas"))) {
                    System.exit(2);
                }
            }
            case "verificar-motor" -> {
                new Opciones(args);
                VerificarMotor.ejecutar();
            }
            case "ayuda", "--help", "-h" -> {
                new Opciones(args);
                ayuda();
            }
            default -> throw new IllegalArgumentException("Comando desconocido. Ejecuta: java -jar transformer-ds.jar ayuda");
        }
    }
private static void entrenar(Opciones o) throws IOException {
        Estructuras ds = o.estructuras();
        boolean multi = switch (o.valor("modo", "simple")) {
            case "simple" -> false;
            case "multi" -> true;
            default -> throw new IllegalArgumentException("--modo admite simple o multi.");
        };
        var config = new Ajuste.Config(o.entero("epocas", EPOCAS), o.entero("lote", 16),
                o.decimal("tasa", 0.0015), o.largo("semilla", 42), multi);
        Ajuste.entrenar(o.ruta("base", BASE), o.ruta("datos", DATOS), o.ruta("salida", SALIDA), config, ds);
    }

    private static void evaluar(Opciones o) throws IOException {
        Evaluacion.ejecutar(Ajuste.cargar(o.ruta("modelo", MODELO)), o.ruta("datos", DATOS),
                o.ruta("salida", SALIDA), o.estructuras());
    }

    private static void demo(Opciones o) throws IOException {
        Estructuras ds = o.estructuras();
        if (ds instanceof Alumno && !VerificarEstructuras.ejecutar("todas")) {
            throw new IllegalStateException("Completa las estructuras que fallaron y vuelve a compilar.");
        }
        Path datos = Path.of(DATOS);
        Path salida = o.ruta("salida", SALIDA);
        var config = new Ajuste.Config(o.entero("epocas", EPOCAS), 16, 0.0015, 42, false);
        Ajuste.entrenar(Path.of(BASE), datos, salida, config, ds);
        var modelo = Ajuste.cargar(salida.resolve("modelo.tds"));
        Evaluacion.ejecutar(modelo, datos, salida, ds);
        var servicio = new ServicioInferencia(modelo, ds);
        servicio.encolar("pon una alarma para mañana a las siete");
        servicio.encolar("qué temperatura hará mañana en madrid");
        servicio.encolar("pon una canción de mi lista de música");
        System.out.println("\nCola antes de procesar | " + servicio.estado());
        for (int i = 0; i < 3; i++) {
            ServicioInferencia.mostrar(servicio.procesar());
        }
        System.out.println("\nÚltimo resultado en la pila");
        ServicioInferencia.mostrar(servicio.ultimo());
        System.out.println("\nBúsqueda del ID 2 por ABB y AVL");
        ServicioInferencia.mostrar(servicio.buscar(2));
        System.out.println("Eliminación del ID 2 en ambos índices: " + servicio.eliminar(2));
        System.out.println("Estado final | " + servicio.estado());
    }


    // ── Saludos y expresiones que la consola reconoce directamente ───────
    private static final String[] SALUDOS = {
        "hola", "buenas", "buenos dias", "buenos días", "buenas tardes",
        "buenas noches", "hey", "hi", "ola", "saludos", "que tal", "qué tal"
    };
    private static final String[] DESPEDIDAS = {
        "adios", "adiós", "chau", "chao", "bye", "hasta luego",
        "nos vemos", "hasta pronto", "ciao"
    };
    private static final String[] AGRADECIMIENTOS = {
        "gracias", "thanks", "muchas gracias", "genial", "perfecto",
        "excelente", "bien", "ok", "okey", "cool", "chevere", "chévere"
    };

    private static boolean coincide(String texto, String[] lista) {
        String limpio = texto.strip().toLowerCase();
        for (String s : lista) {
            if (limpio.equals(s)) return true;
        }
        return false;
    }

    private static void consola(ServicioInferencia servicio) throws IOException {
        var lector = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        // Mensaje de bienvenida
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║         IA de Clasificacion de Intenciones           ║");
        System.out.println("║              Escribe 'ayuda' para comenzar           ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  Puedes escribirme directamente una frase y la clasifico,");
        System.out.println("  o usar los comandos avanzados (escribe 'ayuda').");
        System.out.println();

        for (;;) {
            System.out.print("  Tú > ");
            System.out.flush();
            String linea = lector.readLine();
            if (linea == null) return;

            String texto = linea.strip();
            if (texto.isEmpty()) continue;

            // ── Respuestas conversacionales ───────────────────────────────
            if (coincide(texto, SALUDOS)) {
                System.out.println("  IA > ¡Hola! Cuéntame algo y te digo de qué trata.");
                System.out.println("       Puedo reconocer: alarmas, calendario, recetas,");
                System.out.println("       correos, música y clima.");
                System.out.println();
                continue;
            }
            if (coincide(texto, DESPEDIDAS)) {
                System.out.println("  IA > ¡Hasta luego! Fue un gusto ayudarte.");
                System.out.println();
                return;
            }
            if (coincide(texto, AGRADECIMIENTOS)) {
                System.out.println("  IA > ¡De nada! ¿Hay algo más que quieras clasificar?");
                System.out.println();
                continue;
            }
