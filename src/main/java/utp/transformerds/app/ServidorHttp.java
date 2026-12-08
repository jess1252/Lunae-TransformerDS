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

