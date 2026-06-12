markdown# Smart Enterprise Integrator (Java 21)

Este proyecto es una aplicación de backend moderna desarrollada en **Java 21** que demuestra la integración con APIs REST externas, procesamiento de datos inmutables y concurrencia avanzada. La arquitectura sigue los principios de **Arquitectura Hexagonal (Clean Architecture)** para garantizar el desacoplamiento y la mantenibilidad del código.

## 🚀 Características Clave

*   **Java 21 Native**: Uso intensivo de características modernas como *Records*, *Switch Expressions* y ámbitos optimizados.
*   **Hilos Virtuales (Virtual Threads)**: Procesamiento concurrente masivo y eficiente utilizando `newVirtualThreadPerTaskExecutor` para simular operaciones de red bloqueantes sin saturar el sistema operativo.
*   **Jackson 3.x**: Integración con la última generación inmutable de Jackson para el mapeo y persistencia de datos JSON.
*   **Arquitectura Hexagonal**: Separación estricta de responsabilidades en tres capas (`domain`, `application` e `infrastructure`).
*   **Robustez**: Métodos de búsqueda seguros utilizando contenedores `Optional<T>` y cobertura de pruebas unitarias con **JUnit 6**.

---

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje**: Java 21 (OpenJDK)
*   **Gestor de Dependencias**: Maven
*   **Procesamiento JSON**: Jackson Databind (`tools.jackson.core`) v3.2.0
*   **Testing**: JUnit Jupiter API & Engine v6.1.0

---

## 📐 Estructura de Paquetes (Arquitectura Hexagonal)

```text
com.fvn.smart
│
├── domain/                      --> Reglas puras de negocio (Entidades y Contratos)
│   ├── models/                  --> Estructuras de datos principales (Records inmutables)
│   ├── enums/                   --> Tipos estáticos del negocio (ej. Rol)
│   └── repository/              --> Interfaces/Puertos que la infraestructura debe implementar
│
├── application/                 --> Casos de Uso y orquestación del flujo
│   ├── dto/                     --> Objetos de Transferencia de Datos de red
│   └── usecase/                 --> Orquestadores de la lógica empresarial
│
├── infrastructure/              --> Detalles técnicos, adaptadores y librerías externas
│   ├── http/                    --> Cliente HTTP moderno de Java para consumo de APIs
│   ├── persistence/             --> Implementación de persistencia local en archivos JSON
│   └── process/                 --> Procesamiento concurrente (Virtual Threads)
│
└── SistemaIntegrador.java       --> Punto de entrada del sistema (Orquestador principal)
```

---

## 🔄 Flujo de Ejecución del Sistema

1.  **Descarga**: El sistema se conecta de forma asíncrona a la API externa de `JSONPlaceholder` y descarga la lista de usuarios mediante `HttpClient`.
2.  **Filtrado y Transformación**: Mediante la API de *Streams*, se acotan los datos (IDs ≤ 8) y se realiza una transformación (Map) hacia el modelo de dominio interno.
3.  **Reglas de Negocio (Switch Expresión)**: Se evalúa la paridad del ID del empleado para asignarle automáticamente su puesto (`DEVELOPER` para IDs pares, `MANAGER` para impares) y calcular su salario base correspondiente de forma inmutable.
4.  **Auditoría Local**: La lista limpia se exporta con formato *pretty-print* a un archivo local llamado `auditoria_empleados.json`.
5.  **Simulación Concurrente**: Se abre un ejecutor de hilos virtuales para simular el trámite en paralelo de "Alta en la Seguridad Social" de todos los empleados contratados, manejando latencias aleatorias y políticas seguras de interrupción de hilos.

---

## 🧪 Pruebas Unitarias

El diseño desacoplado permite realizar pruebas unitarias sobre los casos de uso aislando por completo la infraestructura de red y disco mediante la técnica de *Mocking* manual.

Para ejecutar los tests automatizados desde la terminal, utiliza:
```bash
mvn test
```

---

## ⚙️ Requisitos y Puesta en Marcha

### Prerrequisitos
*   **JDK 21** o superior instalado correctamente en las variables de entorno.
*   **Apache Maven 3.9+** configurado.

### Configuración
1.  Clona el repositorio en tu máquina local.
2.  Sincroniza las dependencias de Maven.
    3