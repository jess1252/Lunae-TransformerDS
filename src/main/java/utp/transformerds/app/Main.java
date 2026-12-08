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

