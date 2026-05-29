# Solucion del proyecto

- **Proyecto:** HOTEL MALIGNO - Sistema de Gestion de Reservas
- **Alumno/a:** <!-- Nombre y apellidos -->
- **Repositorio:** <!-- URL del repositorio -->

## 1. Resumen del proyecto

- **Problema que resuelve:** Gestion de las reservas de un hotel, permitiendo registrar clientes, hacer reservas de habitaciones y reportar incidencias durante la estancia.
- **Usuarios principales:** Recepcionistas y personal del hotel que necesitan gestionar las reservas y las incidencias de los huespedes.
- **Funcionalidades principales:** CRUD de clientes, CRUD de reservas, CRUD de incidencias, exportacion de datos a ficheros JSON, generacion de informes en TXT.
- **Entidades principales:** 
  - `Cliente` - datos personales del huesped
  - `Habitacion` - informacion de las habitaciones del hotel
  - `Reserva` - vincula un cliente con una habitacion en un periodo
  - `Incidencia` - problemas reportados durante una reserva
- **Estructura del proyecto:**
  - `app/` - punto de entrada y menus de consola
  - `model/` - clases de dominio (data classes)
  - `service/` - logica de negocio con validaciones
  - `repository/` - acceso a datos (H2, MongoDB, ficheros)
  - `validator/` - validaciones con expresiones regulares
  - `exception/` - excepciones propias
  - `util/` - conexiones a bases de datos

## 2. Instalacion y ejecucion

```bash
./gradlew run
```

- **Requisitos previos:** JDK 21, Gradle (incluido en el wrapper), conexion a internet para descargar dependencias.
- **Configuracion necesaria:** Para MongoDB Atlas, editar `src/main/kotlin/util/ConexionMongo.kt` con la cadena de conexion real. H2 funciona en modo embebido sin configuracion adicional.
- **Datos de prueba incluidos:** `sql/datos_prueba.sql` contiene habitaciones y clientes de ejemplo. Ejecutar con `./gradlew run` que inicializa las tablas automaticamente.

## 3. Diseno y modelo

- **Clases principales:**
  - `Cliente` - datos del cliente (NIF, nombre, email, telefono)
  - `Habitacion` - datos de la habitacion (numero, tipo, precio, disponible)
  - `Reserva` - datos de la reserva (id, idCliente, habitacion, fechas, estado)
  - `Incidencia` - datos de la incidencia (id, idReserva, descripcion, fecha, resuelta)
- **Relaciones importantes:**
  - `Repositorio<T, ID>` es una interfaz generica que define el contrato de acceso a datos.
  - `ClienteDao`, `ReservaDao`, `HabitacionDao`, `IncidenciaRepository` implementan `Repositorio`.
  - Los servicios dependen de la interfaz `Repositorio` (DIP).
- **Genericos usados:** `Repositorio<T, ID>` es una interfaz generica que permite reutilizar el mismo contrato para cualquier entidad del dominio.
- **Colecciones usadas:** `List<T>` para devolver resultados de busquedas y `MutableList` para ir agregando resultados en las consultas.
- **Principios SOLID aplicados:**
  - **SRP:** Cada clase tiene una unica responsabilidad. Los DAO solo acceden a datos, los servicios solo contienen logica de negocio, los validadores solo validan.
  - **DIP:** Los servicios (`ClienteService`, `ReservaService`) dependen de la interfaz `Repositorio<T, ID>`, no de las implementaciones concretas. Ver `src/main/kotlin/repository/Repositorio.kt`.
- **Patrones de diseno:**
  - **DAO:** `ClienteDao`, `ReservaDao`, `HabitacionDao` siguen el patron Data Access Object para separar el acceso a H2 de la logica de negocio.
  - **Repository:** `IncidenciaRepository` sigue el patron Repository para MongoDB.
  - **Singleton:** `ConexionH2` y `ConexionMongo` son objetos que mantienen una unica instancia de conexion.

## 4. Persistencia

### Ficheros

- **Ficheros usados:** 
  - `data/clientes.json` - exportacion de clientes
  - `data/reservas.json` - exportacion de reservas
  - `data/incidencias.json` - exportacion de incidencias
  - `data/informe_reservas.txt` - informe de texto
  - `config/configuracion.json` - configuracion del sistema
- **Formato y contenido:** JSON para datos estructurados, TXT para informes legibles.
- **Lectura/escritura:** Exportacion de listas de entidades a JSON, generacion de informe de reservas en TXT.
- **Clase responsable:** `FicheroRepository` en `src/main/kotlin/repository/FicheroRepository.kt`.
- **Errores controlados:** Si el fichero no existe o no se puede escribir, se lanza `FicheroException`.

### MongoDB

- **Base de datos:** `hotel_maligno`
- **Colecciones:** `incidencias` - almacena las incidencias reportadas en el hotel.
- **Documento de ejemplo:**
```json
{
  "_id": ObjectId("..."),
  "numeroHabitacion": 101,
  "descripcion": "Aire acondicionado no funciona",
  "fecha": "2026-05-29T10:30:00",
  "resuelta": false
}
```
- **Operaciones realizadas:** Insertar incidencia, consultar por id, listar todas, buscar por habitacion, buscar no resueltas, marcar como resuelta, eliminar.
- **Clase responsable:** `IncidenciaRepository` en `src/main/kotlin/repository/IncidenciaRepository.kt`.

### Base de datos relacional

- **SGBD utilizado:** H2 en modo embebido (fichero `./data/hotelmaligno`).
- **Script SQL:** `sql/schema.sql` y `sql/datos_prueba.sql`.
- **Tablas y relaciones:**
  - `clientes` (id, nombre, email, telefono) - datos de los huespedes
  - `habitaciones` (numero, tipo, precio_noche, disponible) - catalogo de habitaciones
  - `reservas` (id, id_cliente, numero_habitacion, fecha_entrada, fecha_salida, estado, pagada) - reservas con FK a clientes y habitaciones
- **Operaciones CRUD:** Clientes, habitaciones y reservas tienen CRUD completo via DAO.
- **Consultas parametrizadas:** Todas las consultas SQL usan `PreparedStatement` con parametros `?` para evitar inyeccion SQL. Ejemplo en `src/main/kotlin/repository/ClienteDao.kt`.
- **Gestion de conexion y cierre:** `ConexionH2` gestiona la conexion con inicializacion diferida y metodo `cerrarConexion()`.

## 5. Validaciones y errores

- **Expresiones regulares:**
  - **Email:** `^[\w.-]+@[\w.-]+\.\w{2,}$` - Valido: `juan@email.com`, No valido: `juan@.com`
  - **Telefono:** `^\+?\d{9,15}$` - Valido: `612345678`, No valido: `123`
  - **NIF:** `^\d{8}[A-Z]$` - Valido: `12345678A`, No valido: `1234A`
- **Excepciones controladas:** Se controlan errores de conexion, busquedas sin resultado, operaciones CRUD fallidas, formato de fecha incorrecto, validaciones de datos.
- **Excepciones propias:** `EntidadNoEncontradaException`, `ValidacionException`, `ConexionBaseDatosException`, `FicheroException`, `MongoDBException`.

## 6. Pruebas y evidencias

- **Pruebas realizadas:** Manuales mediante el menu de consola con datos de prueba.
- **Datos de prueba:** `sql/datos_prueba.sql` contiene 5 habitaciones y 2 clientes de ejemplo.
- **Evidencia de ejecucion:** (Incluir captura de pantalla o salida de consola)
- **Evidencia de ficheros:** Los ficheros JSON se generan en `data/` al usar la opcion de exportacion.
- **Evidencia de MongoDB:** Las incidencias se insertan y consultan en MongoDB Atlas.
- **Evidencia de SQL:** Clientes, habitaciones y reservas se almacenan en H2.

## 7. Refactorizacion, documentacion y Git

- **Refactorizaciones aplicadas:** Separacion de la logica de menu en funciones independientes (`menuClientes`, `menuReservas`, etc.) para mejorar la legibilidad y mantenibilidad del codigo.
- **Codigo limpio:** Nombres de variables descriptivos, funciones con responsabilidad unica, ausencia de codigo duplicado, estructura de paquetes clara.
- **Documentacion:** Este archivo `SOLUCION_2526_PRO_u9_proyecto.md` contiene la documentacion completa del proyecto.
- **Control de versiones:** Git con commits descriptivos siguiendo el desarrollo progresivo del proyecto.

## 8. Problemas encontrados y soluciones

| Problema | Solucion aplicada | Enlace o evidencia |
|----------|-------------------|--------------------|
| Dependencias de MongoDB y H2 pueden dar conflictos | Aislar cada tipo de persistencia en su propio repositorio | `repository/` |
| Las fechas no se serializan bien con Gson | Usar formato ISO con `DateTimeFormatter` | `IncidenciaRepository.kt` |
| Dos funciones main en el proyecto | Delegar desde la clase principal a `app/Main.kt` | `src/main/kotlin/Main.kt` |

## 9. Respuestas a los criterios de evaluacion

### 9.1. Diseno general

El proyecto HOTEL MALIGNO es un sistema de gestion de reservas para un hotel. Resuelve el problema de organizar clientes, habitaciones, reservas e incidencias de forma centralizada. Va dirigido a recepcionistas y personal del hotel.

**Entidades principales:** Cliente, Habitacion, Reserva, Incidencia.
**Funcionalidades:** CRUD completo de clientes, reservas e incidencias, exportacion a JSON, generacion de informes.
**Estructura:** Separacion en capas siguiendo la estructura recomendada: `app/`, `model/`, `service/`, `repository/`, `validator/`, `exception/`, `util/`.

### 9.2. Clases y objetos

Las clases principales son `Cliente`, `Habitacion`, `Reserva` e `Incidencia` en `src/main/kotlin/model/`. Todas son `data class` porque su funcion principal es almacenar datos. Los servicios (`ClienteService`, `ReservaService`, `IncidenciaService`) contienen la logica de negocio. Los DAO y repositorios gestionan la persistencia.

### 9.3. Encapsulacion y visibilidad

Las propiedades de las data classes son `val` o `var` segun corresponda. Las constantes como `ESTADO_PENDIENTE` son `const val` dentro del companion object de `Reserva`. Los servicios encapsulan la logica de negocio y llaman a los validadores antes de operar.

### 9.4. Colecciones

Se usa `List<T>` para devolver resultados de busquedas (consultas a base de datos). Se usa `MutableList` internamente en los DAO para ir agregando resultados de `ResultSet`. La eleccion es `List` porque es la interfaz mas simple y adecuada para colecciones de solo lectura.

### 9.5. Genericos

La interfaz `Repositorio<T, ID>` en `src/main/kotlin/repository/Repositorio.kt` es generica. Recibe el tipo de entidad `T` y el tipo de identificador `ID`. Esto permite que cualquier DAO o repositorio implemente el mismo contrato sin repetir codigo.

### 9.6. Herencia, interfaces o clases abstractas

`Repositorio<T, ID>` es una interfaz que define el contrato de CRUD. `ClienteDao`, `ReservaDao`, `HabitacionDao` e `IncidenciaRepository` la implementan. Esto permite aplicar polimorfismo: los servicios pueden trabajar con cualquier implementacion de `Repositorio`.

### 9.7. Expresiones regulares

En `src/main/kotlin/validator/Validador.kt`:
- Email: `^[\w.-]+@[\w.-]+\.\w{2,}$` - Valido: `juan@email.com`, No valido: `juan@.com`
- Telefono: `^\+?\d{9,15}$` - Valido: `612345678`, No valido: `abc`
- NIF: `^\d{8}[A-Z]$` - Valido: `12345678A`, No valido: `12345678`

### 9.8. Ficheros

`FicheroRepository` en `src/main/kotlin/repository/FicheroRepository.kt` permite exportar clientes, reservas e incidencias a JSON, y generar informes en TXT. Usa la libreria Gson para serializacion. Los ficheros se guardan en `data/`. Si falla la lectura/escritura se lanza `FicheroException`.

### 9.9. MongoDB

Base de datos `hotel_maligno` en MongoDB Atlas, coleccion `incidencias`. Los documentos tienen campos: `_id`, `numeroHabitacion`, `descripcion`, `fecha`, `resuelta`. Operaciones: insertar, buscar por id, listar todas, buscar por habitacion, buscar no resueltas, actualizar estado, eliminar. Clase responsable: `IncidenciaRepository`.

### 9.10. Base de datos relacional

SGBD: H2 embebido. Tablas: `clientes`, `habitaciones`, `reservas` con claves foraneas. Script SQL en `sql/schema.sql`. CRUD completo implementado en `ClienteDao`, `HabitacionDao` y `ReservaDao`. Las consultas usan `PreparedStatement` con parametros. La conexion se gestiona desde `ConexionH2`.

### 9.11. Excepciones

Excepciones propias: `EntidadNoEncontradaException`, `ValidacionException`, `ConexionBaseDatosException`, `FicheroException`, `MongoDBException`. Se capturan en los menus de la aplicacion mostrando mensajes descriptivos al usuario.

### 9.12. SOLID y buenas practicas

- **SRP:** `ClienteDao` solo accede a la tabla de clientes, `Validador` solo valida datos, `ClienteService` solo contiene logica de negocio.
- **DIP:** `ClienteService` recibe un `Repositorio<Cliente, String>` en su constructor, no una implementacion concreta de `ClienteDao`.

### 9.13. Librerias externas

- **org.mongodb:mongodb-driver-sync:** Cliente oficial de MongoDB para conexion con Atlas.
- **com.h2database:h2:** Base de datos relacional embebida.
- **com.google.code.gson:gson:** Serializacion y deserializacion JSON para ficheros.
- **org.slf4j:slf4j-simple:** Logs de las librerias.
- **io.kotest:kotest-runner-junit5:** Framework de testing.

### 9.14. Pruebas y evidencias

Pruebas manuales ejecutando la aplicacion y probando cada opcion del menu. Los datos de prueba se insertan mediante `sql/datos_prueba.sql`. La aplicacion permite verificar CRUD de clientes, reservas e incidencias, asi como la exportacion a ficheros.

### 9.15. Refactorizacion y codigo limpio

Se han extraido los menus a funciones independientes (`menuClientes`, `menuReservas`, `menuIncidencias`, `menuExportar`) para evitar una funcion main demasiado larga. Los nombres de variables y funciones son descriptivos y en espanol.

### 9.16. Patrones de diseno

- **DAO:** Clases `ClienteDao`, `ReservaDao`, `HabitacionDao` encapsulan el acceso a H2.
- **Repository:** `IncidenciaRepository` encapsula el acceso a MongoDB.
- **Singleton:** `ConexionH2` y `ConexionMongo` mantienen una unica conexion activa.
- **Dependency Injection:** Los servicios reciben sus dependencias por constructor.

### 9.17. Documentacion

La documentacion completa del proyecto esta en `SOLUCION_2526_PRO_u9_proyecto.md` y el enunciado en `README.md`. El codigo incluye nombres descriptivos que facilitan su comprension. Los ficheros exportados e importados se guardan en la raiz del proyecto para facilitar su localizacion.

### 9.18. Control de versiones

Se usa Git con commits descriptivos. El repositorio contiene todo el codigo fuente, scripts SQL, ficheros de configuracion y datos de ejemplo.

## 10. Conclusiones

- **Que he aprendido:** A integrar tres mecanismos de persistencia (ficheros, MongoDB y SQL) en una misma aplicacion Kotlin, aplicar principios SOLID y patrones de diseno DAO/Repository.
- **Que mejoraria si tuviera mas tiempo:** Anyadiria pruebas automatizadas con Kotest, validacion de disponibilidad de habitaciones por fechas, y una interfaz grafica sencilla.
- **Decision tecnica mas importante:** Usar H2 como base de datos relacional embebida para facilitar la correccion sin necesidad de instalar un SGBD externo.

## 11. Autoevaluacion

### 11.1. Programacion

| Criterio | Puntuacion/Nivel | Justificacion de la puntuacion |
|----------|------------------|--------------------------------|
| Completitud de requisitos minimos | 7.5 | Se incluyen POO (data classes), colecciones (List), genericos (Repositorio<T, ID>), herencia/interfaces (Repositorio), regex (Validador), excepciones propias, SOLID (SRP y DIP), librerias externas. |
| Acceso a ficheros | 7.5 | FicheroRepository exporta a JSON y genera informes TXT con control de errores mediante FicheroException. |
| Integracion de MongoDB | 7.5 | IncidenciaRepository conecta con MongoDB Atlas, operaciones CRUD completas en coleccion incidencias. |
| Base de datos relacional y operaciones CRUD | 7.5 | H2 con tres tablas relacionadas, CRUD completo mediante DAO, consultas parametrizadas con PreparedStatement. |
| Preguntas de evaluacion de Programacion | 7.5 | Preguntas respondidas con referencias al codigo y justificacion tecnica. |

### 11.2. Entornos de Desarrollo

| Criterio | Puntuacion/Nivel | Justificacion de la puntuacion |
|----------|------------------|--------------------------------|
| Refactorizacion y codigo limpio | 7.5 | Extraccion de menus a funciones separadas, nombres descriptivos, estructura clara de paquetes. |
| Patrones de diseno | 7.5 | DAO, Repository, Singleton y DI implementados y documentados. |
| Documentacion | 7.5 | SOLUCION_2526_PRO_u9_proyecto.md completo con todas las secciones requeridas. |
| Control de versiones | 5 | Uso basico de Git con commits descriptivos. |
| Preguntas de evaluacion de Entornos de Desarrollo | 7.5 | Preguntas respondidas con ejemplos y enlaces al codigo. |
