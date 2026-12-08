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

    // ── HTML embebido ─────────────────────────────────────────────────────

    private static String htmlEmbebido() {
        return """
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Lunae · Clasificador de intenciones</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }

    body {
      font-family: 'Segoe UI', system-ui, sans-serif;
      background: #f8fafc;
      color: #1e293b;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 0 1rem 4rem;
    }

    /* ── Logo / título ── */
    .logo-area {
      margin-top: 80px;
      text-align: center;
      transition: margin 0.4s ease;
    }
    .logo-area.compacto { margin-top: 24px; }

    .logo {
      font-size: 2.8rem;
      font-weight: 800;
      letter-spacing: -1px;
      background: linear-gradient(135deg, #6366f1, #3b82f6, #0ea5e9);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
    .subtitulo {
      margin-top: 4px;
      font-size: 0.9rem;
      color: #64748b;
    }

    /* ── Barra de búsqueda ── */
    .barra-wrap {
      margin-top: 32px;
      width: 100%;
      max-width: 620px;
      transition: margin 0.4s ease;
    }
    .barra-wrap.compacto { margin-top: 16px; }

    .barra {
      display: flex;
      align-items: center;
      background: #fff;
      border: 1.5px solid #e2e8f0;
      border-radius: 999px;
      padding: 0 16px;
      box-shadow: 0 2px 12px rgba(0,0,0,0.07);
      transition: box-shadow 0.2s, border-color 0.2s;
    }
    .barra:focus-within {
      border-color: #6366f1;
      box-shadow: 0 4px 20px rgba(99,102,241,0.15);
    }

    .barra-icono {
      color: #94a3b8;
      font-size: 1.1rem;
      flex-shrink: 0;
    }

    .barra input {
      flex: 1;
      border: none;
      outline: none;
      font-size: 1rem;
      padding: 14px 12px;
      background: transparent;
      color: #1e293b;
    }
    .barra input::placeholder { color: #94a3b8; }

    .barra button {
      background: linear-gradient(135deg, #6366f1, #3b82f6);
      color: #fff;
      border: none;
      border-radius: 999px;
      padding: 8px 20px;
      font-size: 0.88rem;
      font-weight: 600;
      cursor: pointer;
      flex-shrink: 0;
      transition: opacity 0.2s, transform 0.1s;
    }
    .barra button:hover { opacity: 0.9; }
    .barra button:active { transform: scale(0.97); }
    .barra button:disabled { opacity: 0.5; cursor: not-allowed; }

    /* ── Sugerencias ── */
    .sugerencias {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 14px;
      justify-content: center;
    }
    .sug {
      background: #fff;
      border: 1px solid #e2e8f0;
      border-radius: 999px;
      padding: 6px 14px;
      font-size: 0.8rem;
      color: #475569;
      cursor: pointer;
      transition: background 0.15s, border-color 0.15s;
      white-space: nowrap;
    }
    .sug:hover { background: #f1f5f9; border-color: #6366f1; color: #6366f1; }

    /* ── Resultado ── */
    .resultado {
      margin-top: 28px;
      width: 100%;
      max-width: 620px;
      display: none;
    }
    .resultado.visible { display: block; }

    .resultado-cabeza {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 16px;
    }
    .etiqueta-principal {
      font-size: 1.3rem;
      font-weight: 800;
      color: #1e293b;
    }
    .badge-intent {
      background: #ede9fe;
      color: #6366f1;
      font-size: 0.75rem;
      font-weight: 700;
      padding: 3px 10px;
      border-radius: 999px;
      text-transform: uppercase;
      letter-spacing: 0.4px;
    }

    .descripcion-intent {
      font-size: 0.88rem;
      color: #64748b;
      margin-bottom: 20px;
    }

    /* Barras de probabilidad */
    .barras { display: grid; gap: 10px; }

    .fila-clase {
      display: grid;
      grid-template-columns: 160px 1fr 52px;
      align-items: center;
      gap: 10px;
    }
    .nombre-clase {
      font-size: 0.82rem;
      color: #475569;
      font-family: 'Cascadia Code', Consolas, monospace;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    .fila-clase.top .nombre-clase { color: #1e293b; font-weight: 700; }

    .barra-bg {
      background: #f1f5f9;
      border-radius: 999px;
      height: 10px;
      overflow: hidden;
    }
    .barra-relleno {
      height: 100%;
      border-radius: 999px;
      background: linear-gradient(90deg, #6366f1, #3b82f6);
      transition: width 0.6s cubic-bezier(0.16, 1, 0.3, 1);
    }
    .fila-clase.top .barra-relleno {
      background: linear-gradient(90deg, #6366f1, #0ea5e9);
    }
    .porcentaje {
      font-size: 0.82rem;
      font-weight: 700;
      color: #334155;
      text-align: right;
    }

    /* Divisor y texto analizado */
    .texto-analizado {
      margin-top: 20px;
      padding: 12px 16px;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
      border-radius: 10px;
      font-size: 0.85rem;
      color: #64748b;
    }
    .texto-analizado span { color: #1e293b; font-style: italic; }

    /* ── Spinner ── */
    .spinner {
      display: none;
      width: 22px; height: 22px;
      border: 3px solid #e2e8f0;
      border-top-color: #6366f1;
      border-radius: 50%;
      animation: girar 0.7s linear infinite;
      flex-shrink: 0;
    }
    .spinner.activo { display: block; }
    @keyframes girar { to { transform: rotate(360deg); } }

    /* ── Error ── */
    .error-msg {
      display: none;
      margin-top: 12px;
      padding: 10px 16px;
      background: #fef2f2;
      border: 1px solid #fecaca;
      border-radius: 8px;
      font-size: 0.85rem;
      color: #dc2626;
    }
    .error-msg.visible { display: block; }

    /* ── Footer ── */
    footer {
      margin-top: auto;
      padding-top: 48px;
      font-size: 0.75rem;
      color: #cbd5e1;
      text-align: center;
    }

    /* ── Responsive ── */
    @media (max-width: 480px) {
      .fila-clase { grid-template-columns: 120px 1fr 44px; }
      .logo { font-size: 2rem; }
    }
  </style>
</head>
<body>

  <div class="logo-area" id="logoArea">
    <div class="logo">Lunae</div>
    <div class="subtitulo">Clasificador de intenciones · MASSIVE es-ES</div>
  </div>

  <div class="barra-wrap" id="barraWrap">
    <div class="barra">
      <span class="barra-icono">🔍</span>
      <input
        type="text"
        id="entrada"
        placeholder="Escribe una orden o pregunta..."
        autocomplete="off"
        maxlength="500"
      />
      <div class="spinner" id="spinner"></div>
      <button id="btnBuscar" onclick="clasificar()">Clasificar</button>
    </div>

    <div class="sugerencias">
      <span class="sug" onclick="usarSugerencia(this)">pon una alarma a las 7</span>
      <span class="sug" onclick="usarSugerencia(this)">qué tiempo hará mañana</span>
      <span class="sug" onclick="usarSugerencia(this)">pon una canción de jazz</span>
      <span class="sug" onclick="usarSugerencia(this)">recuerda que tengo reunión el lunes</span>
      <span class="sug" onclick="usarSugerencia(this)">envía un correo a mamá</span>
      <span class="sug" onclick="usarSugerencia(this)">cómo hago pasta carbonara</span>
    </div>
  </div>

  <div class="resultado" id="resultado">
    <div class="resultado-cabeza">
      <div class="etiqueta-principal" id="etiquetaPrincipal"></div>
      <div class="badge-intent" id="badgeIntent"></div>
    </div>
    <div class="descripcion-intent" id="descripcionIntent"></div>
    <div class="barras" id="barras"></div>
    <div class="texto-analizado">
      Texto analizado: <span id="textoAnalizado"></span>
    </div>
  </div>

  <div class="error-msg" id="errorMsg"></div>

  <footer>TransformerDS · UTP · Algoritmos y Estructuras de Datos</footer>

<script>
  const DESCRIPCIONES = {
    alarm_set:       "Configurar una alarma o temporizador",
    calendar_set:    "Crear un evento, cita o recordatorio en el calendario",
    cooking_recipe:  "Buscar o pedir una receta de cocina",
    email_sendemail: "Redactar y enviar un correo electrónico",
    play_music:      "Reproducir música, canciones o listas",
    weather_query:   "Consultar el clima o la previsión del tiempo"
  };

  const EMOJIS = {
    alarm_set:       "⏰",
    calendar_set:    "📅",
    cooking_recipe:  "🍳",
    email_sendemail: "📧",
    play_music:      "🎵",
    weather_query:   "🌤️"
  };

  const entrada   = document.getElementById("entrada");
  const spinner   = document.getElementById("spinner");
  const btn       = document.getElementById("btnBuscar");
  const logoArea  = document.getElementById("logoArea");
  const barraWrap = document.getElementById("barraWrap");

  // Enter dispara la búsqueda
  entrada.addEventListener("keydown", e => {
    if (e.key === "Enter") clasificar();
  });

  function usarSugerencia(el) {
    entrada.value = el.textContent;
    clasificar();
  }

  async function clasificar() {
    const texto = entrada.value.trim();
    if (!texto) { entrada.focus(); return; }

    ocultarError();
    mostrarSpinner(true);
    btn.disabled = true;

    try {
      const resp = await fetch("/predecir", {
        method: "POST",
        headers: { "Content-Type": "text/plain; charset=UTF-8" },
        body: texto
      });

      const datos = await resp.json();

      if (!resp.ok || datos.error) {
        mostrarError(datos.error || "Error del servidor.");
        return;
      }

      mostrarResultado(datos, texto);

      // Compactar el logo para dar espacio al resultado
      logoArea.classList.add("compacto");
      barraWrap.classList.add("compacto");

    } catch (e) {
      mostrarError("No se pudo conectar con el servidor Java. Asegúrate de que esté ejecutándose.");
    } finally {
      mostrarSpinner(false);
      btn.disabled = false;
    }
  }

  function mostrarResultado(datos, textoOriginal) {
    const contenedor = document.getElementById("resultado");
    const top = datos.clases[0];
    const emoji = EMOJIS[top.nombre] || "🤖";
    const desc  = DESCRIPCIONES[top.nombre] || top.nombre;

    document.getElementById("etiquetaPrincipal").textContent = emoji + " " + top.nombre;
    document.getElementById("badgeIntent").textContent       = (top.prob * 100).toFixed(1) + "%";
    document.getElementById("descripcionIntent").textContent = desc;
    document.getElementById("textoAnalizado").textContent    = textoOriginal;

    // Barras
    const barrasEl = document.getElementById("barras");
    barrasEl.innerHTML = "";
    datos.clases.forEach((c, i) => {
      const pct = (c.prob * 100).toFixed(1);
      const fila = document.createElement("div");
      fila.className = "fila-clase" + (i === 0 ? " top" : "");
      fila.innerHTML = `
        <div class="nombre-clase">${c.nombre}</div>
        <div class="barra-bg">
          <div class="barra-relleno" style="width:0%" data-ancho="${c.prob * 100}%"></div>
        </div>
        <div class="porcentaje">${pct}%</div>
      `;
      barrasEl.appendChild(fila);
    });

    contenedor.classList.add("visible");

    // Animar barras después de que el DOM esté listo
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        document.querySelectorAll(".barra-relleno").forEach(el => {
          el.style.width = el.dataset.ancho;
        });
      });
    });
  }

  function mostrarSpinner(activo) {
    spinner.classList.toggle("activo", activo);
  }

  function mostrarError(msg) {
    const el = document.getElementById("errorMsg");
    el.textContent = msg;
    el.classList.add("visible");
  }

  function ocultarError() {
    document.getElementById("errorMsg").classList.remove("visible");
  }
</script>
</body>
</html>
""";
    }
}
