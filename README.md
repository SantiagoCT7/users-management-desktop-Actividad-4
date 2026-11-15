# users-management-desktop-hexagonal-ddd

Aplicación Desktop (CLI) en Java 17 con **arquitectura hexagonal + DDD**.

- Casos de uso originales: CRUDL y login de **Usuarios** (`User`).
- **Extensión CEA (Laboratorio de control de calidad):** CRUDL de **Muestras** (`Sample`),
  la muestra tomada de un lote de producto sobre la que se realizan los ensayos.

## Entidad Sample

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | `SampleId` | Código único asignado por el jefe de laboratorio |
| `productName` | `SampleProductName` | Producto analizado (mín. 3 caracteres) |
| `batchCode` | `SampleBatchCode` | Lote del producto del que se tomó la muestra |
| `receivedDate` | `LocalDate` | Fecha de recepción (`yyyy-MM-dd`) |
| `status` | `SampleStatus` | `RECEIVED`, `IN_ANALYSIS`, `ANALYZED`, `DISCARDED` |

## Mapa hexagonal

| Concepto | Ubicación |
|----------|-----------|
| Dominio | `domain/{model,valueobject,enums,exception}` |
| Puertos de entrada | `application/port/in/*SampleUseCase` |
| Puertos de salida | `application/port/out/*SamplePort` |
| Casos de uso | `application/service/*SampleService` |
| Adaptador de salida (MySQL, JDBC puro, sin ORM) | `infrastructure/adapter/persistence/repository/SampleRepositoryMySQL` |
| Adaptador de entrada (CLI) | `infrastructure/entrypoint/desktop/{controller,cli}` |
| Composición | `infrastructure/config/DependencyContainer` |

Flujo: `CLI handler → SampleController → *SampleUseCase (puerto in) → *SampleService → *SamplePort (puerto out) → SampleRepositoryMySQL → MySQL`.

## Base de datos

Script tipo backup: `database/backup_crud_laboratorio.sql` (MySQL local).
Configura `src/main/resources/application.properties` con host, puerto, nombre (`crud_usuarios`), usuario y clave.

## Ejecución

```bash
mvn clean test
mvn compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```
Menú CLI: opciones 1–6 usuarios (originales), 7–11 muestras (List, Find, Create, Update, Delete).
