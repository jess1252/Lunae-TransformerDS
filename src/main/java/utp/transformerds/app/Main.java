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

            // ── Comandos de control ───────────────────────────────────────
            String[] partes = texto.split("\\s+", 2);
            String cmd   = partes[0].toLowerCase();
            String valor = partes.length == 2 ? partes[1] : "";

            try {
                switch (cmd) {

                    case "ayuda" -> {
                        System.out.println();
                        System.out.println("  ┌─────────────────────────────────────────────────────┐");
                        System.out.println("  │  MODO RÁPIDO                                        │");
                        System.out.println("  │  Escribe cualquier frase y la clasifico al instante │");
                        System.out.println("  │  Ejemplo: pon una alarma mañana a las 7             │");
                        System.out.println("  ├─────────────────────────────────────────────────────┤");
                        System.out.println("  │  COMANDOS AVANZADOS                                 │");
                        System.out.println("  │  agregar FRASE   → encola la frase sin procesar     │");
                        System.out.println("  │  procesar        → clasifica la primera en la cola  │");
                        System.out.println("  │  frente          → muestra qué hay primero en cola  │");
                        System.out.println("  │  ultimo          → último resultado clasificado      │");
                        System.out.println("  │  desapilar       → saca el último del historial      │");
                        System.out.println("  │  buscar ID       → busca un resultado por número    │");
                        System.out.println("  │  eliminar ID     → borra un resultado por número    │");
                        System.out.println("  │  orden           → lista todos los resultados       │");
                        System.out.println("  │  estado          → muestra cola, pila e índices     │");
                        System.out.println("  │  salir / adios   → cierra la consola                │");
                        System.out.println("  └─────────────────────────────────────────────────────┘");
                        System.out.println();
                        System.out.println("  Clases que reconozco:");
                        System.out.println("    alarm_set       → poner alarmas");
                        System.out.println("    calendar_set    → agendar eventos o recordatorios");
                        System.out.println("    cooking_recipe  → recetas de cocina");
                        System.out.println("    email_sendemail → enviar correos");
                        System.out.println("    play_music      → reproducir música");
                        System.out.println("    weather_query   → consultar el clima");
                        System.out.println();
                    }

                    case "agregar" -> {
                        if (valor.isEmpty()) {
                            System.out.println("  IA > ¿Qué frase quieres encolar? Escribe: agregar TU FRASE");
                        } else {
                            long id = servicio.encolar(valor);
                            System.out.println("  IA > Encolada con ID #" + id + ". Escribe 'procesar' cuando quieras.");
                        }
                        System.out.println();
                    }

                    case "procesar" -> {
                        var resultado = servicio.procesar();
                        if (resultado == null) {
                            System.out.println("  IA > La cola está vacía. Usa 'agregar FRASE' primero.");
                        } else {
                            System.out.println("  IA > Resultado:");
                            imprimirResultado(resultado);
                        }
                        System.out.println();
                    }

                    case "frente" -> {
                        var solicitud = servicio.frente();
                        if (solicitud == null) {
                            System.out.println("  IA > La cola está vacía.");
                        } else {
                            System.out.println("  IA > Primera en cola → #" + solicitud.id()
                                    + ": \"" + solicitud.texto() + "\"");
                        }
                        System.out.println();
                    }

                    case "ultimo" -> {
                        var resultado = servicio.ultimo();
                        if (resultado == null) {
                            System.out.println("  IA > No hay resultados en el historial todavía.");
                        } else {
                            System.out.println("  IA > Último resultado clasificado:");
                            imprimirResultado(resultado);
                        }
                        System.out.println();
                    }

                    case "desapilar" -> {
                        var resultado = servicio.desapilar();
                        if (resultado == null) {
                            System.out.println("  IA > El historial está vacío.");
                        } else {
                            System.out.println("  IA > Saqué del historial:");
                            imprimirResultado(resultado);
                        }
                        System.out.println();
                    }

                    case "buscar" -> {
                        if (valor.isEmpty()) {
                            System.out.println("  IA > Indica el ID. Ejemplo: buscar 2");
                        } else {
                            var resultado = servicio.buscar(Long.parseLong(valor));
                            if (resultado == null) {
                                System.out.println("  IA > No encontré ningún resultado con ID #" + valor);
                            } else {
                                System.out.println("  IA > Encontrado:");
                                imprimirResultado(resultado);
                            }
                        }
                        System.out.println();
                    }

                    case "eliminar" -> {
                        if (valor.isEmpty()) {
                            System.out.println("  IA > Indica el ID. Ejemplo: eliminar 2");
                        } else {
                            boolean ok = servicio.eliminar(Long.parseLong(valor));
                            System.out.println(ok
                                ? "  IA > Resultado #" + valor + " eliminado de los índices ABB y AVL."
                                : "  IA > No existe ningún resultado con ID #" + valor);
                        }
                        System.out.println();
                    }

                    case "orden" -> {
                        var todos = servicio.enOrden();
                        if (todos.length == 0) {
                            System.out.println("  IA > Todavía no hay resultados clasificados.");
                        } else {
                            System.out.println("  IA > Todos los resultados (orden por ID):");
                            for (var r : todos) imprimirResultado(r);
                        }
                        System.out.println();
                    }

                    case "estado" -> {
                        System.out.println("  IA > " + servicio.estado());
                        System.out.println();
                    }

                    case "salir", "exit", "quit" -> {
                        System.out.println("  IA > ¡Hasta luego!");
                        System.out.println();
                        return;
                    }

                    default -> {
                        // Cualquier texto que no sea un comando → clasificar directamente
                        long id = servicio.encolar(texto);
                        var resultado = servicio.procesar();
                        System.out.println("  IA > Entendido. Aquí está mi análisis:");
                        imprimirResultado(resultado);
                        System.out.println();
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("  IA > Ese ID no es un número válido.");
                System.out.println();
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  IA > Ocurrió un error: " + e.getMessage());
                System.out.println();
            }
        }
    }

    /** Imprime un resultado de forma clara y alineada. */
    private static void imprimirResultado(utp.transformerds.ds.Resultado resultado) {
        ServicioInferencia.mostrar(resultado);
    }

    private static void ayuda() {
        System.out.println("""
                TransformerDS | UTP | Java
                Uso: java -jar transformer-ds.jar COMANDO [--opcion valor]

                demo [--ds referencia|alumno] [--epocas 14] [--salida resultados]
                entrenar [--datos data/massive-es] [--base modelo/base.tds] [--salida resultados]
                         [--epocas 14] [--lote 16] [--tasa 0.0015] [--semilla 42]
                         [--modo simple|multi] [--ds referencia|alumno]
                evaluar [--modelo resultados/modelo.tds] [--datos data/massive-es]
                        [--salida resultados] [--ds referencia|alumno]
                predecir --texto "pon una alarma" [--modelo resultados/modelo.tds]
                consola [--modelo resultados/modelo.tds] [--ds referencia|alumno]
                ventana [--modelo resultados/modelo.tds]
                servidor [--modelo resultados/modelo.tds] [--puerto 8080]
                verificar [--solo repo|cola|pila|abb|avl|arreglo|matriz]
                verificar-motor
                preparar-massive --origen es-ES.jsonl [--datos resultados/massive-es]
                preentrenar [--corpus data/massive-es/pretrain.txt] [--base resultados/base.tds]
                             [--epocas 8] [--semilla 2026]
                """);
    }

    private static final class Opciones {
        private final Map<String, String> valores = new HashMap<>();

        Opciones(String[] args, String... permitidas) {
            Set<String> permitidasSet = Set.of(permitidas);
            for (int i = 1; i < args.length; i += 2) {
                String bandera = args[i];
                if (!bandera.startsWith("--") || !permitidasSet.contains(bandera.substring(2))) {
                    throw new IllegalArgumentException("Opción desconocida para " + args[0] + ": " + bandera);
                }
                if (i + 1 == args.length || args[i + 1].startsWith("--")) {
                    throw new IllegalArgumentException("Falta valor para " + bandera);
                }
                if (valores.putIfAbsent(bandera.substring(2), args[i + 1]) != null) {
                    throw new IllegalArgumentException("Opción repetida: " + bandera);
                }
            }
        }

        String valor(String nombre, String defecto) { return valores.getOrDefault(nombre, defecto); }

        String requerida(String nombre) {
            String dato = valores.get(nombre);
            if (dato == null || dato.isBlank()) {
                throw new IllegalArgumentException("Falta --" + nombre);
            }
            return dato;
        }

        Path ruta(String nombre, String defecto) { return Path.of(valor(nombre, defecto)); }
        int entero(String nombre, int defecto) { return Integer.parseInt(valor(nombre, Integer.toString(defecto))); }
        long largo(String nombre, long defecto) { return Long.parseLong(valor(nombre, Long.toString(defecto))); }
        double decimal(String nombre, double defecto) { return Double.parseDouble(valor(nombre, Double.toString(defecto))); }

        Estructuras estructuras() {
            return switch (valor("ds", "referencia")) {
                case "referencia" -> {
                    System.out.println("Estructuras: referencia de Java (demo).");
                    yield new Referencia();
                }
                case "alumno" -> {
                    System.out.println("Estructuras: implementaciones del equipo.");
                    yield new Alumno();
                }
                default -> throw new IllegalArgumentException("--ds admite referencia o alumno.");
            };
        }
    }
}
