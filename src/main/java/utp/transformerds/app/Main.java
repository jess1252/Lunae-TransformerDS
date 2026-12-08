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

