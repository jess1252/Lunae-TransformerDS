package utp.transformerds.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Servidor HTTP local que expone el modelo de clasificación como API REST.
 *
 * Rutas disponibles:
 *   GET  /           → sirve web/index.html
 *   GET  /static/*   → sirve archivos de web/
 *   POST /predecir   → body: texto plano, responde JSON con predicción
 *   GET  /estado     → JSON con info del servidor
 */
public final class ServidorHttp {

    private static final int PUERTO_DEFECTO = 8080;

    private ServidorHttp() {}

    public static void iniciar(Clasificador modelo, int puerto) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(puerto), 0);

        // Raíz y archivos estáticos
        servidor.createContext("/", intercambio -> {
            String ruta = intercambio.getRequestURI().getPath();
            if (ruta.equals("/") || ruta.equals("/index.html")) {
                servirHtml(intercambio);
            } else {
                responder(intercambio, 404, "text/plain", "No encontrado");
            }
        });

        // API de predicción
        servidor.createContext("/predecir", intercambio -> {
            if (!"POST".equalsIgnoreCase(intercambio.getRequestMethod())) {
                responder(intercambio, 405, "text/plain", "Solo POST");
                return;
            }
            try {
                String texto = new String(intercambio.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8).strip();
                if (texto.isEmpty()) {
                    responder(intercambio, 400, "application/json",
                            "{\"error\":\"El texto no puede estar vacío.\"}");
                    return;
                }
                if (texto.length() > 500) {
                    responder(intercambio, 400, "application/json",
                            "{\"error\":\"El texto supera los 500 caracteres.\"}");
                    return;
                }
                Solicitud solicitud = new Solicitud(System.currentTimeMillis(), texto);
                Resultado resultado = ServicioInferencia.predecir(modelo, solicitud);
                responder(intercambio, 200, "application/json", construirJson(resultado));
            } catch (Exception e) {
                responder(intercambio, 500, "application/json",
                        "{\"error\":\"" + escaparJson(e.getMessage()) + "\"}");
            }
        });
 // Estado del servidor
        servidor.createContext("/estado", intercambio -> {
            String json = String.format(Locale.ROOT,
                    "{\"clases\":%s,\"puerto\":%d}",
                    arrayJson(modelo.clases()), puerto);
            responder(intercambio, 200, "application/json", json);
        });

        servidor.setExecutor(null);
        servidor.start();

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║   Servidor activo en http://localhost:" + puerto + "    ║");
        System.out.println("  ║   Abre esa URL en tu navegador               ║");
        System.out.println("  ║   Presiona Ctrl+C para detener               ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.println();
    }

    // ── Sirve el HTML embebido ────────────────────────────────────────────

    private static void servirHtml(HttpExchange intercambio) throws IOException {
        // Busca primero web/index.html junto al JAR; si no existe usa el embebido
        Path externo = Path.of("web", "index.html");
        byte[] cuerpo;
        if (Files.exists(externo)) {
            cuerpo = Files.readAllBytes(externo);
        } else {
            cuerpo = htmlEmbebido().getBytes(StandardCharsets.UTF_8);
        }
        intercambio.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        intercambio.sendResponseHeaders(200, cuerpo.length);
        try (OutputStream os = intercambio.getResponseBody()) {
            os.write(cuerpo);
        }
    }
   // ── Helpers HTTP ─────────────────────────────────────────────────────

    private static void responder(HttpExchange intercambio, int codigo,
                                   String tipo, String cuerpo) throws IOException {
        intercambio.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        intercambio.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        intercambio.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream os = intercambio.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ── Construcción de JSON ──────────────────────────────────────────────

    private static String construirJson(Resultado resultado) {
        String[] clases = resultado.clases();
        double[] probs  = resultado.probabilidades();
        String[] etiquetas = resultado.etiquetas();

        // Ordenar por probabilidad descendente para mostrarlo así en la UI
        Integer[] orden = IntStream.range(0, probs.length).boxed().toArray(Integer[]::new);
        Arrays.sort(orden, (a, b) -> Double.compare(probs[b], probs[a]));

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"texto\":\"").append(escaparJson(resultado.solicitud().texto())).append("\",");
        sb.append("\"etiqueta\":\"").append(etiquetas.length > 0 ? escaparJson(etiquetas[0]) : "").append("\",");
        sb.append("\"clases\":[");
        for (int i = 0; i < orden.length; i++) {
            int idx = orden[i];
            sb.append(String.format(Locale.ROOT,
                    "{\"nombre\":\"%s\",\"prob\":%.6f}",
                    escaparJson(clases[idx]), probs[idx]));
            if (i < orden.length - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String arrayJson(String[] valores) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < valores.length; i++) {
            sb.append("\"").append(escaparJson(valores[i])).append("\"");
            if (i < valores.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String escaparJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
