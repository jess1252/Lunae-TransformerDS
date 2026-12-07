# TransformerDS — Proyecto Final en Java

**Universidad Tecnológica del Perú (UTP)**

**Curso:** Algoritmos y Estructuras de Datos  
**Año:** 2026
<img width="1647" height="1046" alt="image" src="https://github.com/user-attachments/assets/bf76721a-aa10-44f2-85c2-51eb22349180" />
prueba de funcionamiento correcto 
## 1. Descripción del proyecto

TransformerDS es un sistema de clasificación de solicitudes en español mediante un modelo Transformer. El proyecto integra estructuras de datos implementadas en Java para gestionar el entrenamiento, la evaluación, el procesamiento de solicitudes y la recuperación de resultados.

El objetivo es aplicar estructuras de datos y analizar su funcionamiento, complejidad y eficiencia dentro de un sistema de inteligencia artificial.

## 2. Tecnologías utilizadas

- Java 17 o superior.
- Maven.
- Git y GitHub.
- Transformer Encoder.
- Dataset MASSIVE es-ES.
- Biblioteca estándar de Java.

## 3. Instalación y compilación

Clonar el repositorio:

```bash
git clone https://github.com/jess1252/TransformerDS-Java.git
cd TransformerDS-Java
```

El repositorio es privado y requiere acceso autorizado.

Verificar la instalación de Java:

```bash
java -version
```

Compilar el proyecto:

```bash
java Compilar.java
```

Alternativamente, con Maven instalado:

```bash
mvn package
```

El proyecto puede abrirse en NetBeans, IntelliJ IDEA o Eclipse como proyecto Maven.

## 4. Dataset

Se utiliza un subconjunto del dataset MASSIVE en español, destinado a la clasificación de intenciones.

| Partición | Registros |
|---|---:|
| Entrenamiento | 960 |
| Validación | 191 |
| Prueba | 280 |
| Total | 1431 |

El conjunto contiene seis clases de clasificación.

El entrenamiento utiliza exclusivamente train.csv y valid.csv. El conjunto test.csv se reserva para la evaluación final.

La información y licencia del dataset se encuentran en la carpeta data/.

## 5. Estructuras de datos implementadas

| Estructura | Clase | Función |
|---|---|---|
| Lista enlazada | RepositorioEnlazado | Almacenamiento de registros. |
| Arreglo | ArregloEtiquetas | Gestión de etiquetas. |
| Matriz | MatrizConfusion | Evaluación de clasificaciones. |
| Cola | ColaInferencia | Procesamiento FIFO de solicitudes. |
| Pila | PilaHistorial | Historial LIFO de resultados. |
| ABB | IndiceAbb | Indexación y búsqueda por ID. |
| AVL | IndiceAvl | Indexación balanceada por ID. |

Las implementaciones se encuentran en src/main/java/utp/transformerds/alumno/.

Los contratos de las estructuras están definidos en ds/Estructuras.java.

## 6. Complejidad computacional de los árboles

| Operación | ABB, peor caso | AVL, peor caso |
|---|---|---|
| Inserción | O(n) | O(log n) |
| Búsqueda | O(n) | O(log n) |
| Eliminación | O(n) | O(log n) |
| Recorrido inorden | O(n) | O(n) |
| Consulta de altura | O(n) | O(1) |
| Consulta de cantidad | O(1) | O(1) |

El AVL utiliza rotaciones LL, RR, LR y RL para conservar el equilibrio de sus nodos.

## 7. Entrenamiento del modelo

Ejecutar:

```bash
java -jar transformer-ds.jar entrenar --ds alumno
```

Configuración utilizada:

| Parámetro | Valor |
|---|---:|
| Épocas | 14 |
| Tamaño de lote | 16 |
| Tasa de aprendizaje | 0.0015 |
| Semilla | 42 |
| Clases | 6 |

El modelo selecciona la época con mayor macro-F1 de validación, utilizando la pérdida como criterio de desempate.

La ejecución verificada seleccionó la época 14, con un macro-F1 de validación de 0.9532.

## 8. Evaluación del modelo

Ejecutar:

```bash
java -jar transformer-ds.jar evaluar --ds alumno
```

Resultados obtenidos:

| Indicador | Resultado |
|---|---:|
| Solicitudes evaluadas | 280 |
| Exactitud | 91.79% |
| Macro-F1 | 0.9167 |
| Pérdida de prueba | 0.3173 |
| Predicciones correctas | 257 |
| Predicciones incorrectas | 23 |

Estos resultados corresponden al conjunto de prueba y a la configuración indicada.

## 9. Demostración del sistema

```bash
java -jar transformer-ds.jar demo --ds alumno
```

La demostración realiza las siguientes operaciones:

1. Verifica las siete estructuras de datos.
2. Entrena y evalúa el modelo.
3. Agrega tres solicitudes a la cola.
4. Procesa las solicitudes mediante el Transformer.
5. Almacena los resultados en la pila.
6. Indexa los resultados en el ABB y AVL.
7. Consulta el último resultado.
8. Busca un resultado por ID.
9. Elimina un resultado de ambos índices.

Para realizar predicciones individuales:

```bash
java -jar transformer-ds.jar predecir --texto "pon una alarma para mañana a las siete"
```

Para utilizar la consola interactiva:

```bash
java -jar transformer-ds.jar consola --ds alumno
```

Comandos de la consola:

```text
agregar qué temperatura hará mañana
agregar reproduce una canción de rock
agregar pon una alarma
estado
procesar
procesar
frente
ultimo
buscar 1
orden
eliminar 1
desapilar
estado
salir
```

## 10. Verificaciones y pruebas

Verificación general:

```bash
java -jar transformer-ds.jar verificar
```

Resultado: siete de siete estructuras aprobadas.

Verificación del motor de IA:

```bash
java -jar transformer-ds.jar verificar-motor
```

Resultado: tres comprobaciones aprobadas.

Pruebas complementarias del ABB:

```bash
java -cp transformer-ds.jar utp.transformerds.alumno.PruebaAbb
```

Resultado: ocho comprobaciones aprobadas.

Pruebas complementarias del AVL:

```bash
java -cp transformer-ds.jar utp.transformerds.alumno.PruebaAvl
```

Resultado: once comprobaciones aprobadas.

## 11. Comparación experimental ABB vs. AVL

Ejecutar:

```bash
java -cp transformer-ds.jar utp.transformerds.alumno.ComparacionArboles
```

Se insertaron secuencias ascendentes idénticas en ambas estructuras.

| Nodos | Altura ABB | Altura AVL | Reducción de altura |
|---:|---:|---:|---:|
| 10 | 10 | 4 | 60% |
| 100 | 100 | 7 | 93% |
| 1000 | 1000 | 10 | 99% |

En todos los casos se verificaron los recorridos inorden y las búsquedas.

Los resultados demuestran la ventaja del balanceo del AVL frente a la degeneración del ABB cuando se insertan claves ascendentes.

La reducción porcentual corresponde a la altura del árbol, no al tiempo de ejecución.

## 12. Arquitectura del modelo Transformer

El motor utiliza un Transformer Encoder didáctico con:

- Una capa de codificación.
- Dos cabezas de atención.
- Dimensión de representación de 24.
- Embeddings de tokens y posiciones.
- Autoatención bidireccional.
- Conexiones residuales.
- Normalización.
- Red feed-forward.

El ajuste supervisado utiliza el optimizador Adam para actualizar los parámetros del encoder y de la cabeza de clasificación.

El encoder base se encuentra en modelo/base.tds.

Para reproducir el preentrenamiento:

```bash
java -jar transformer-ds.jar preentrenar --corpus data/massive-es/pretrain.txt --base resultados/base.tds --epocas 8 --semilla 2026
```

## 13. Documentación y evidencias

- [Contratos y casos límite](docs/CONTRATOS.md)
- [Guía de entrega y sustentación](docs/ENTREGA.md)
- [TAD formal del ABB](docs/TAD_ABB.md)
- [TAD formal del AVL](docs/TAD_AVL.md)
- [Pruebas ABB](docs/evidencias/pruebas-abb.txt)
- [Pruebas AVL](docs/evidencias/pruebas-avl.txt)
- [Comparación experimental](docs/evidencias/comparacion-arboles.txt)
- [Verificación de estructuras](docs/evidencias/verificacion-estructuras.txt)
- [Verificación del motor](docs/evidencias/verificacion-motor.txt)
- [Evaluación final](docs/evidencias/evaluacion-final.txt)
- [Métricas](docs/evidencias/metrics.json)
- [Historial de validación](docs/evidencias/historial_validacion.csv)
- [Matriz de confusión](docs/evidencias/confusion_matrix.csv)
## 14. Archivos generados

Los resultados de cada ejecución se almacenan en resultados/.

| Archivo | Descripción |
|---|---|
| modelo.tds | Modelo ajustado. |
| metrics.json | Métricas de evaluación. |
| historial_validacion.csv | Métricas por época. |
| confusion_matrix.csv | Matriz de confusión. |
| predicciones.csv | Predicciones del conjunto de prueba. |

## 15. Integrantes y contribuciones

### Integrantes del equipo

| Apellidos y nombres | Usuario de GitHub |
|---|---|
| Cruz Hinojosa, Francisco Jesús | j9dep7-oss |
| Mamani Huamani, Albert Jesús | jess1252 |
| Saraza Sucasaire, Gabriel Milandro | Gabriel Milan |
| Hurtado Alvarez, Joel Antonio | joan1416 |

### Contribuciones individuales

**Albert Jesús Mamani Huamani — jess1252**

- Creación y configuración del repositorio GitHub.
- Documentación formal del TAD ABB y AVL.
- Desarrollo de pruebas complementarias del ABB.
- Desarrollo de pruebas de rotaciones y eliminación del AVL.
- Comparación experimental de alturas entre ABB y AVL.
- Corrección de la documentación de complejidad del AVL.
- Verificación del entrenamiento, evaluación e integración del sistema.
- Actualización del README y registro de evidencias.

**Francisco Jesús Cruz Hinojosa — j9dep7-oss**

- Desarrollo de la interfaz gráfica Lunae mediante Java Swing.
- Implementación del servidor HTTP.
- Incorporación de recursos gráficos y componentes visuales.
- Integración de la interfaz gráfica con el modelo Transformer.
- Mejoras en la presentación de los resultados de clasificación.
- Participación en las correcciones y mejoras de versiones anteriores.
- Colaboración en el desarrollo grupal del proyecto.

**Gabriel Milandro Saraza Sucasaire — Gabriel Milan**

- Participación en la implementación de pilas y colas.
- Desarrollo de operaciones para el procesamiento de solicitudes.
- Colaboración en la gestión del historial de resultados.
- Revisión y corrección de estructuras de datos.
- Participación en las pruebas de funcionamiento del sistema.
- Aportes en el desarrollo de los avances anteriores.
- Colaboración en la revisión y mejora del código fuente.

**Joel Antonio Hurtado Alvarez — joan1416**

- Participación en el desarrollo de pilas y colas.
- Colaboración en las operaciones de almacenamiento y recuperación de datos.
- Revisión del funcionamiento de las estructuras implementadas.
- Corrección de errores en versiones anteriores del proyecto.
- Participación en las pruebas e integración de componentes.
- Aportes en la organización y mejora del código fuente.
- Colaboración en el desarrollo de los avances grupales.

### Consideraciones sobre las contribuciones

El proyecto fue desarrollado de manera colaborativa durante
las diferentes etapas del curso, mediante reuniones grupales,
intercambio de archivos, implementación de estructuras de
datos, pruebas y correcciones del código fuente.

Parte de las contribuciones se realizó de manera local,
sin acceso directo al repositorio GitHub. Por este motivo,
el historial de commits no representa la totalidad de los
aportes realizados por cada integrante durante el desarrollo
del proyecto.

## 16. Conclusiones

El proyecto integra estructuras de datos con un sistema de clasificación de solicitudes basado en inteligencia artificial.

Las siete estructuras superaron las verificaciones generales. El modelo alcanzó una exactitud de 91.79% y un macro-F1 de 0.9167 en el conjunto de prueba.

La comparación experimental permitió comprobar que el AVL conserva una altura significativamente menor que el ABB convencional ante inserciones ascendentes, manteniendo el orden y la recuperación de los datos.
## 16. Conclusiones

El proyecto integra estructuras de datos con un sistema de clasificación de solicitudes basado en inteligencia artificial.

Las siete estructuras superaron las verificaciones generales. El modelo alcanzó una exactitud de 91.79% y un macro-F1 de 0.9167 en el conjunto de prueba.

La comparación experimental permitió comprobar que el AVL conserva una altura significativamente menor que el ABB convencional ante inserciones ascendentes, manteniendo el orden y la recuperación de los datos.

## 17. Referencias

- [Attention Is All You Need](https://arxiv.org/abs/1706.03762)
- [BERT: Pre-training of Deep Bidirectional Transformers](https://arxiv.org/abs/1810.04805)
- Documentación y licencia del dataset MASSIVE incluida en el proyecto.
## 18. Interfaz grafica Lunae

La version final incorpora Lunae, una interfaz grafica
para la clasificacion de intenciones mediante el modelo
Transformer implementado en Java.

### Ejecutar interfaz grafica

java -jar transformer-ds.jar ventana

### Ejecutar servidor HTTP

java -jar transformer-ds.jar servidor

### Contribucion

Francisco Jesus Cruz Hinojosa entrego la version con
interfaz Swing, servidor HTTP y recursos graficos.

Albert Jesus Mamani Huamani realizo la integracion
con el repositorio, conservando las estructuras de
datos, pruebas, documentacion y evidencias anteriores.

Gabriel Milandro Saraza Sucasaire implemento pilas y colas, proceso de solicitudes,
historial de resultados, estructura de datos y prueba de funcionamiento.

La consola se conserva para demostrar las operaciones
de cola, pila, ABB y AVL.

