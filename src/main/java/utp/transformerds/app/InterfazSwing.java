package utp.transformerds.app;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Interfaz gráfica Swing para el clasificador de intenciones.
 * Fondo blanco, barra de búsqueda redondeada y barras de probabilidad animadas.
 */
public final class InterfazSwing {

    // ── Colores ──────────────────────────────────────────────────────────
    private static final Color BLANCO       = Color.WHITE;
    private static final Color FONDO        = new Color(0xF8FAFC);
    private static final Color BORDE_CAMPO  = new Color(0xE2E8F0);
    private static final Color BORDE_FOCUS  = new Color(0x6366F1);
    private static final Color AZUL_1       = new Color(0x6366F1);
    private static final Color AZUL_2       = new Color(0x3B82F6);
    private static final Color TEXTO_OSCURO = new Color(0x1E293B);
    private static final Color TEXTO_GRIS   = new Color(0x64748B);
    private static final Color BARRA_BG     = new Color(0xF1F5F9);
    private static final Color BADGE_BG     = new Color(0xEDE9FE);
    private static final Color BADGE_TEXTO  = new Color(0x6366F1);
    private static final Color AMARILLO_BG  = new Color(0xFEFCE8);
    private static final Color AMARILLO_BRD = new Color(0xFDE68A);

    // ── Descripciones y emojis por clase ─────────────────────────────────
    private static final String[][] INFO = {
        {"alarm_set",       "⏰", "Configurar una alarma o temporizador"},
        {"calendar_set",    "📅", "Crear un evento, cita o recordatorio"},
        {"cooking_recipe",  "🍳", "Buscar o pedir una receta de cocina"},
        {"email_sendemail", "📧", "Redactar y enviar un correo electrónico"},
        {"play_music",      "🎵", "Reproducir música, canciones o listas"},
        {"weather_query",   "🌤", "Consultar el clima o la previsión del tiempo"},
    };

    private static String emoji(String clase) {
        for (String[] row : INFO) if (row[0].equals(clase)) return row[1];
        return "🤖";
    }
    private static String desc(String clase) {
        for (String[] row : INFO) if (row[0].equals(clase)) return row[2];
        return clase;
    }

    // ── Sugerencias ──────────────────────────────────────────────────────
    private static final String[] SUGERENCIAS = {
        "pon una alarma a las 7",
        "qué tiempo hará mañana",
        "pon una canción de jazz",
        "recuerda que tengo reunión el lunes",
        "envía un correo a mamá",
        "cómo hago pasta carbonara",
    };
