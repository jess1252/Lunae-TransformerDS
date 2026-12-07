\# TAD — Árbol Binario de Búsqueda Balanceado (AVL)



\*\*Responsable de la documentación:\*\* Albert Jesús Mamani Huamani



\## 1. Especificación informal



El AVL es un árbol binario de búsqueda autobalanceado que permite almacenar, buscar y eliminar resultados de inferencia utilizando su identificador como clave única.



A diferencia del ABB convencional, mantiene automáticamente el equilibrio de sus subárboles mediante rotaciones.



\## 2. Especificación formal



\- Tipo: IndiceAvl.

\- Contrato: Estructuras.Indice.

\- Dominio: resultados de inferencia con identificadores de tipo long.

\- Estado inicial: raíz nula y cantidad igual a cero.

\- Representación: nodos enlazados con referencias izquierda, derecha y altura almacenada.



| Operación | Precondición | Postcondición |

|---|---|---|

| insertar(resultado) | Resultado no nulo | Inserta el resultado si su ID no existe, restaura el balance y devuelve true. |

| buscar(id) | ID de tipo long | Devuelve el resultado asociado o null si no existe. |

| eliminar(id) | ID de tipo long | Elimina el resultado si existe, restaura el balance y devuelve true. |

| enOrden() | Ninguna | Devuelve un arreglo de resultados ordenados por ID ascendente. |

| cantidad() | Ninguna | Devuelve la cantidad de nodos almacenados. |

| altura() | Ninguna | Devuelve la altura almacenada en la raíz o cero si el árbol está vacío. |



Las operaciones insertar y eliminar devuelven false cuando no se produce una modificación.



\## 3. Invariantes



\- Las claves del subárbol izquierdo son menores que la clave del nodo.

\- Las claves del subárbol derecho son mayores que la clave del nodo.

\- No existen identificadores duplicados.

\- El factor de balance de cada nodo pertenece al conjunto {-1, 0, 1}.

\- La altura de cada nodo es uno más que la altura máxima de sus hijos.

\- La altura de un árbol vacío es cero.

\- La cantidad registrada coincide con el número de nodos existentes.



\## 4. Factor de balance



FB = altura(izquierda) - altura(derecha)



\- FB = 0: ambos subárboles tienen igual altura.

\- FB = 1: el subárbol izquierdo es un nivel más alto.

\- FB = -1: el subárbol derecho es un nivel más alto.

\- FB mayor que 1 o menor que -1: se requiere rebalanceo.



\## 5. Rotaciones



| Caso | Condición | Solución |

|---|---|---|

| LL | FB > 1 y balance del hijo izquierdo >= 0 | Rotación derecha. |

| RR | FB < -1 y balance del hijo derecho <= 0 | Rotación izquierda. |

| LR | FB > 1 y balance del hijo izquierdo < 0 | Rotación izquierda del hijo y derecha del nodo. |

| RL | FB < -1 y balance del hijo derecho > 0 | Rotación derecha del hijo e izquierda del nodo. |



Las rotaciones conservan el orden de las claves y actualizan las alturas de los nodos involucrados.



\## 6. Complejidad computacional



| Operación | Tiempo en el peor caso |

|---|---|

| Insertar | O(log n) |

| Buscar | O(log n) |

| Eliminar | O(log n) |

| Recorrido inorden | O(n) |

| Consultar cantidad | O(1) |

| Consultar altura | O(1) |

| Rotación individual | O(1) |



El AVL mantiene una altura O(log n), evitando la degeneración característica del ABB convencional.



\## 7. Integración con TransformerDS



El AVL permite indexar los resultados de inferencia por identificador, garantizando búsquedas, inserciones y eliminaciones eficientes incluso cuando los identificadores se generan en orden ascendente.



Su implementación permite comparar experimentalmente la altura y el comportamiento del ABB convencional frente a una estructura autobalanceada.

