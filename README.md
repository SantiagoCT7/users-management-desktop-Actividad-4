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


## Actividad 4 — Consultas, reportes y notificaciones

### Alcance del CEA y consultas implementadas
El documento CEA combina requisitos de un **laboratorio de control de calidad** (muestras, ensayos, medidas y certificados; páginas 1–3) con un listado de consultas de **ventas/inventario** (páginas 3–5). Son dominios distintos. Para mantener consistencia con los requisitos funcionales del laboratorio ya implementados en Actividad 3, esta entrega incorpora cinco consultas del laboratorio. Antes de sustentar, confirma con el docente si acepta esta adaptación o si exige seleccionar literalmente cinco consultas del listado comercial. No se afirma que estas cinco sean enunciados literales de ese listado.

1. Ensayos realizados por lote — filtro: código de lote; cruza muestras, ensayos y tipos de ensayo.
2. Medidas registradas por ensayo — filtro: código de ensayo; cruza ensayos, muestras y medidas.
3. Cantidad de ensayos por tipo — agregación `COUNT` y sumas condicionales; sin filtro.
4. Ensayos que no cumplen los criterios — filtro: código de lote; identifica resultados no satisfactorios.
5. Certificados emitidos por lote — filtro: código de lote; muestra fecha, firma y estado.

### Arquitectura
- Puerto de salida: `application/port/out/LaboratoryQueryPort`.
- Adaptador JDBC: `infrastructure/adapter/persistence/repository/LaboratoryQueryJdbcAdapter` (usa `PreparedStatement`).
- Caso de uso: `application/service/GenerateLaboratoryReportService`.
- Strategy: `ReportExporter` y sus estrategias `JsonReportExporter`, `ExcelReportExporter`, `PdfReportExporter`; `ReportExporterFactory` selecciona formato.
- Entrada: opción 12 del menú de consola (`LaboratoryReportsHandler`).
- Correo: reutiliza `EmailSenderPort` y `JavaMailEmailSenderAdapter` existentes.

### Base de datos remota
Ejecuta primero el script de Actividad 3 y luego `database/actividad_4_ddl_dml.sql` sobre la misma base MySQL remota. El script agrega tipos de ensayo, ensayos, medidas y certificados, e incluye datos de demostración. El adaptador utiliza la conexión JDBC compartida que ya crea `DependencyContainer`; por tanto, configura `src/main/resources/application.properties` con los datos de tu servicio MySQL remoto. La URL JDBC usa `sslMode=REQUIRED`; verifica los requisitos TLS/certificado específicos del proveedor.

### Dependencias nuevas
Se añadieron Apache POI para `.xlsx` y Apache PDFBox para `.pdf`. JSON se genera directamente. Requiere Java 17 y Maven.

### Configuración SMTP y seguridad
Configura los parámetros mediante variables de entorno (tienen prioridad sobre `application.properties`): `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM_ADDRESS` y `SMTP_FROM_NAME`. `AppProperties` aplica esta prioridad sin modificar el archivo versionado. Para pruebas locales también puedes editar `application.properties`, pero no hagas commit de secretos. No incluyas contraseñas en reportes ni correos.

### Ejecución
1. Ejecuta `database/actividad_4_ddl_dml.sql` en la base remota.
2. Configura conexión y SMTP.
3. Ejecuta `mvn clean test` y luego `mvn compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main`.
4. Selecciona `[12] Laboratory queries and report export`, una consulta, su filtro, formato y opcionalmente correo.
5. Los reportes quedan en la carpeta `reportes/`. Si falla el correo, el archivo exportado se conserva.

### Limitaciones que debes validar antes de entregar
- Las consultas 1, 2, 4 y 5 requieren registros asociados a los códigos indicados; los datos de demostración usan `LOTE-2026-001`, `LOTE-2026-014`, `MUE-001`, `MUE-002`, `ENS-001` a `ENS-003`.
- El PDF de esta implementación presenta hasta 48 filas en una página; para grandes volúmenes conviene paginar.
- La conexión remota y SMTP solo funcionarán después de introducir credenciales válidas del proveedor.
- El esquema de certificados registra la firma como texto de demostración; no equivale a una firma digital criptográfica.

### Resultados esperados con los datos de demostración

Después de ejecutar `database/actividad_4_ddl_dml.sql`, los resultados orientativos son:

| Consulta | Entrada | Resultado esperado |
|---|---|---|
| 1 | `LOTE-2026-001` | Dos ensayos: `ENS-001` (Acidez) y `ENS-002` (Temperatura), asociados a `MUE-001`. |
| 2 | `ENS-001` | Una medida: Acidez = 6.5 pH, observación “Dentro del rango”. |
| 3 | Sin filtro | Acidez: 2 ensayos (1 satisfactorio y 1 no satisfactorio); Temperatura: 1 (satisfactorio); Densidad: 0. |
| 4 | `LOTE-2026-014` | Un ensayo no satisfactorio: `ENS-003`, muestra `MUE-002`, Acidez 5.4 pH. |
| 5 | `LOTE-2026-001` | Un certificado: `CERT-001`, estado `VALID`, con firma de demostración. |

Estos resultados corresponden exclusivamente a los datos semilla incluidos en el script; cambiar los datos cambia los resultados.

### Flujo Git sugerido

El enunciado limita cada Pull Request a un máximo de 10 archivos modificados o creados. Divide los cambios en ramas cortas y PR pequeños, por ejemplo: (1) esquema SQL + documentación de consultas; (2) puerto, caso de uso y adaptador JDBC; (3) contrato Strategy y exportadores; (4) integración del menú, correo y configuración. Abre cada PR hacia `main` en tu fork y evita commits directos a `main`. Ajusta cada grupo para que ningún PR supere los 10 archivos.
