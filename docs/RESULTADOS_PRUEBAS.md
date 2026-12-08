\# Resultados de pruebas de estructuras de datos



\*\*Proyecto:\*\* Lunae TransformerDS  

\*\*Responsable:\*\* Albert Jesús Mamani Huamani



\## 1. Objetivo



Comprobar el funcionamiento de las estructuras de datos implementadas y comparar el comportamiento de los árboles ABB y AVL ante inserciones ordenadas.



\## 2. Pruebas funcionales



| Estructura | Aspectos evaluados | Resultado |

|---|---|---|

| Cola FIFO | Inserción, extracción, frente y reutilización | 9/9 |

| Pila LIFO | Apilamiento, extracción, cima y reutilización | 9/9 |

| ABB | Inserción, búsqueda, eliminación y recorrido | Superado |

| AVL | Rotaciones, balanceo, búsqueda y eliminación | Superado |

| Etiquetas | Codificación de categorías | Pendiente de confirmar |

| Matriz de confusión | Clasificación simple y multietiqueta | Pendiente de confirmar |



\## 3. Comparación entre ABB y AVL



| Elementos | Altura ABB | Altura AVL | Búsqueda ABB (ns) | Búsqueda AVL (ns) |

|---:|---:|---:|---:|---:|

| 10 | 10 | 4 | 108 | 180 |

| 100 | 100 | 7 | 817 | 94 |

| 1000 | 1000 | 10 | 3188 | 60 |



\## 4. Análisis de resultados



El ABB presenta un crecimiento lineal de su altura cuando recibe identificadores ordenados. En cambio, el AVL mantiene una altura reducida mediante rotaciones y operaciones de balanceo.



Con 1000 elementos, el ABB alcanzó una altura de 1000 niveles, mientras que el AVL alcanzó únicamente 10.



En esta ejecución, la búsqueda en el AVL fue aproximadamente 53 veces más rápida para 1000 elementos. Los tiempos son referenciales y pueden variar según el equipo y las condiciones de ejecución.



\## 5. Reproducción de las pruebas



Después de compilar el proyecto, ejecutar:



```bash

java -cp target/classes utp.transformerds.alumno.PruebaAbb

java -cp target/classes utp.transformerds.alumno.PruebaAvl

java -cp target/classes utp.transformerds.alumno.ComparacionArboles

```



Las pruebas adicionales se encuentran en `src/test/java` y se ejecutan mediante sus métodos `main`.



\## 6. Conclusiones



\- La cola mantiene el orden FIFO de las solicitudes.

\- La pila permite recuperar resultados siguiendo el orden LIFO.

\- El ABB permite organizar y recuperar resultados mediante identificadores.

\- El AVL reduce la altura del árbol mediante balanceo.

\- Las pruebas permiten comprobar el comportamiento de las estructuras de manera independiente.



Las pruebas se realizaron en una rama de integración local con las dependencias recuperadas del proyecto original.

