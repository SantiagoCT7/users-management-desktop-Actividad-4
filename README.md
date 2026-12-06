# users-management-desktop-hexagonal-ddd

Aplicación Desktop (CLI) en Java 17 con **arquitectura hexagonal + DDD**.

- Casos de uso originales: CRUDL y login de **Usuarios** (`User`).
- **CEA (Laboratorio de control de calidad):** CRUDL de **Muestras** (`Sample`) — Actividad 3.
- **Actividad 4:** cinco consultas del CEA con JDBC sobre una **base de datos remota**, exportación a
  **JSON / Excel / PDF** (patrón Strategy) y **notificación por correo** (SMTP).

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
| Puertos de entrada | `application/port/in/*UseCase` |
| Puertos de salida | `application/port/out/*Port`, `ReportExporter` |
| Casos de uso | `application/service/*Service` |
| Adaptador de salida (MySQL, JDBC puro, sin ORM) | `infrastructure/adapter/persistence/repository/{SampleRepositoryMySQL,LabReportQueryJdbcAdapter}` |
| Adaptadores de exportación (Strategy) | `infrastructure/adapter/export/{Json,Excel,Pdf}ReportExporter` |
| Adaptador de correo (SMTP) | `infrastructure/adapter/email/JavaMailEmailSenderAdapter` |
| Adaptador de entrada (CLI) | `infrastructure/entrypoint/desktop/{controller,cli}` |
| Composición | `infrastructure/config/DependencyContainer` |

---

# Actividad 4 — Consultas, base remota, exportación y notificación

## 1. Menú de consola

| Opción | Descripción |
|--------|-------------|
| 1–6 | Usuarios (sin cambios) |
| 7–11 | Muestras (sin cambios) |
| **12** | Consulta 1 – Clientes registrados |
| **13** | Consulta 2 – Historial de ensayos de un cliente |
| **14** | Consulta 3 – Ensayos realizados en un periodo |
| **15** | Consulta 4 – Productos más ensayados |
| **16** | Consulta 5 – Clientes facturados por encima de un monto |
| **17** | Exportar el último resultado (JSON / Excel / PDF) |
| **18** | Enviar la notificación por correo del último archivo exportado |

Cada consulta (12–16) imprime la tabla y pregunta si se desea exportar; después de exportar ofrece enviar el correo.
El mismo resultado puede exportarse varias veces (una por formato) con la opción 17.

## 2. Consultas implementadas

Se tomaron del listado del CEA y se adaptaron al vocabulario del laboratorio: *clientes* = empresas que envían
productos, *compras / ventas* = ensayos facturados. SQL completo con valores de ejemplo en
[`database/03_consultas_actividad4.sql`](database/03_consultas_actividad4.sql); el código está en
`LabReportQueryJdbcAdapter` y usa `PreparedStatement` para todos los valores ingresados.

| N.º menú | Enunciado original del CEA | Filtros | Tipo |
|----------|----------------------------|---------|------|
| 12 | #1 Lista de todos los clientes registrados en el sistema | `region` (opcional; vacío = todas) | Filtro parametrizado |
| 13 | #9 Historial de compras de un cliente específico | `customer_id` | Cruce de 5 tablas |
| 14 | #23 Detalles de las compras realizadas durante un período de tiempo específico | `from`, `to` (`yyyy-MM-dd`) | Cruce de 4 tablas + rango de fechas |
| 15 | #8 Detalles de los productos más vendidos | `since` (def. `2026-01-01`), `limit` (def. 5) | **Agregación** (COUNT, SUM) |
| 16 | #16 Lista de clientes con compras superiores a cierto monto | `min_amount` | **Agregación** (GROUP BY + HAVING) |

### Resultado esperado con los datos de prueba (`02_dml_laboratorio.sql`)

**12 – región vacía:** 6 clientes (CLI-001 … CLI-006) ordenados por nombre. Con `Caribe`: 2 filas
(`CLI-005 Frigorifico Costa Norte`, `CLI-001 Lacteos del Caribe S.A.`).

**13 – `CLI-001`:** 7 ensayos, del más reciente al más antiguo (primera fila: `2026-11-14 | MUE-005 | Protein content | PASSED | 75000.00`).
`CLI-006` no tiene ensayos y devuelve 0 filas.

**14 – `2026-11-10` a `2026-11-20`:** 6 ensayos (ids 8 a 13), desde `2026-11-12 MUE-003 Moisture (Diana Rios, PENDING)` hasta `2026-11-19 MUE-007 Fat content (Carlos Pardo, FAILED)`.

**15 – desde `2026-01-01`, límite 5:**

| product_name | samples | total_tests | passed_tests | billed_amount |
|--------------|---------|-------------|--------------|---------------|
| Leche entera UHT | 3 | 7 | 7 | 545000.00 |
| Yogurt natural | 2 | 3 | 1 | 275000.00 |
| Jugo de naranja | 2 | 3 | 2 | 190000.00 |
| Queso campesino | 2 | 3 | 1 | 150000.00 |
| Carne molida de res | 1 | 2 | 2 | 195000.00 |

Orden: primero por `total_tests`; los empates se desempatan por `billed_amount` (mayor primero). Por eso *Carne molida de res* (2 ensayos) queda al final.

**16 – monto mínimo `250000`:**

| customer_id | customer_name | city | total_tests | billed_amount |
|-------------|---------------|------|-------------|---------------|
| CLI-001 | Lacteos del Caribe S.A. | Cartagena | 7 | 545000.00 |
| CLI-005 | Frigorifico Costa Norte | Barranquilla | 4 | 300000.00 |
| CLI-002 | Alimentos Andinos Ltda. | Bogota | 3 | 275000.00 |

## 3. Base de datos remota

El proyecto usa **MySQL**; los servicios *Aiven for MySQL* y *TiDB Cloud* son compatibles, por lo que se reutiliza el
mismo adaptador JDBC y solo cambia la configuración de conexión (`db.*` y `db.ssl.mode=REQUIRED`).

Scripts (en `database/`):

| Archivo | Contenido |
|---------|-----------|
| `01_ddl_laboratorio.sql` | **DDL**: crea las 8 tablas (`users`, `samples` idénticas a la Actividad 3, más `customers`, `batches`, `test_types`, `tests`, `measurements`, `certificates`) |
| `02_dml_laboratorio.sql` | **DML**: datos de prueba ficticios |
| `03_consultas_actividad4.sql` | Las 5 consultas con valores de ejemplo |
| `backup_crud_laboratorio.sql` | Script local de la Actividad 3 (se conserva) |

Pasos de migración:

1. Crear el servicio MySQL en Aiven (o TiDB Cloud) y copiar *host, puerto, base, usuario y contraseña*.
2. Ejecutar el DDL y luego el DML sobre la base remota (`mysql --ssl-mode=REQUIRED -h HOST -P PUERTO -u USUARIO -p BASE < database/01_ddl_laboratorio.sql`, y lo mismo con `02_...`; o desde MySQL Workbench / DBeaver).
3. Configurar las credenciales **fuera del repositorio** (sección 5) y ejecutar las consultas 12–16.

Modelos: DER en [`docs/DER.md`](docs/DER.md) (imagen `docs/DER.png`, fuente `docs/DER.mmd`) y modelo relacional en
[`docs/modelo-relacional.md`](docs/modelo-relacional.md). Coinciden con los scripts DDL/DML.

## 4. Exportación (patrón Strategy)

```
ReportExporter  (contrato común: application/port/out)
 ├─ JsonReportExporter    → .json
 ├─ ExcelReportExporter   → .xlsx  (hoja "Result" + hoja "Info")
 └─ PdfReportExporter     → .pdf   (A4 horizontal, encabezado repetido por página)
ExportReportService (contexto) elige la estrategia según ExportFormat
```

Los exportadores no usan librerías externas (el `pom.xml` no cambia). Los archivos se guardan en `exports/`
(configurable con `report.output.dir`) con el nombre `<codigo-consulta>_<yyyyMMdd_HHmmss>.<ext>`.
La carpeta `exports/` está en `.gitignore`.

## 5. Configuración y seguridad (parámetros para el docente)

`src/main/resources/application.properties` contiene **solo valores de ejemplo**. Los valores reales se leen, en este orden
(gana el último):

1. `application.properties` del classpath (placeholders).
2. Archivo externo: la ruta de la variable `USERS_MANAGEMENT_CONFIG`, o `~/.users-management/application.properties`.
   Plantilla: [`config/application-local.properties.example`](config/application-local.properties.example).
3. Variables de entorno (clave en mayúsculas y con `_`).

| Propiedad | Variable de entorno | Descripción |
|-----------|--------------------|-------------|
| `db.host` | `DB_HOST` | Host del servicio MySQL remoto |
| `db.port` | `DB_PORT` | Puerto |
| `db.name` | `DB_NAME` | Nombre de la base |
| `db.username` | `DB_USERNAME` | Usuario |
| `db.password` | `DB_PASSWORD` | Contraseña (nunca en el repositorio) |
| `db.ssl.mode` | `DB_SSL_MODE` | `REQUIRED` en Aiven / TiDB Cloud; `DISABLED` en local |
| `smtp.host` / `smtp.port` | `SMTP_HOST` / `SMTP_PORT` | Brevo: `smtp-relay.brevo.com` / `587` (STARTTLS) |
| `smtp.username` / `smtp.password` | `SMTP_USERNAME` / `SMTP_PASSWORD` | Login SMTP y clave SMTP de Brevo |
| `smtp.from.address` / `smtp.from.name` | `SMTP_FROM_ADDRESS` / `SMTP_FROM_NAME` | Remitente verificado |
| `report.notification.to` | `REPORT_NOTIFICATION_TO` | Cuenta de prueba que recibe la notificación |
| `report.output.dir` | `REPORT_OUTPUT_DIR` | Carpeta de exportación (por defecto `exports`) |

Ejemplo en PowerShell:

```powershell
$env:DB_HOST="mysql-xxxx.aivencloud.com"; $env:DB_PORT="12345"; $env:DB_NAME="defaultdb"
$env:DB_USERNAME="avnadmin"; $env:DB_PASSWORD="***"; $env:DB_SSL_MODE="REQUIRED"
$env:SMTP_HOST="smtp-relay.brevo.com"; $env:SMTP_PORT="587"
$env:SMTP_USERNAME="***"; $env:SMTP_PASSWORD="***"; $env:SMTP_FROM_ADDRESS="remitente@dominio.com"
$env:REPORT_NOTIFICATION_TO="cuenta-de-prueba@gmail.com"
mvn compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```

Medidas de seguridad: las contraseñas no se versionan; `DatabaseConfig` y `SmtpConfig` ocultan la contraseña en `toString()`;
todas las consultas usan `PreparedStatement`; las consultas, los archivos exportados y el correo **no incluyen** contraseñas
(la tabla `users` solo se consulta por `name`); los datos de prueba son ficticios.

## 6. Manejo de fallos

| Situación | Comportamiento |
|-----------|----------------|
| Base remota caída o credenciales inválidas | La consola arranca igual (conexión perezosa). La consulta muestra `[DATABASE ERROR] ...` y vuelve al menú. Timeout de conexión: 10 s. |
| Falla el correo (SMTP caído, clave inválida) | El archivo exportado **se conserva**. La consola muestra por separado `Export status : OK` y `Notification status : FAILED - <causa>`. Timeout SMTP: 10 s. |
| Filtro inválido (fecha, número) | Mensaje `Invalid filter: ...` sin tocar la base. |

Para provocar los fallos en la sustentación: usar un `DB_HOST` o `DB_PASSWORD` incorrecto, y un `SMTP_PASSWORD` incorrecto.

## 7. Ejecución

```bash
mvn clean test
mvn compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```

## 8. Flujo de una consulta (para la sustentación)

`Main` → `UserManagementCli` (menú, `MenuOption.REPORT_*`) → `RunReportHandler` → `ReportController` →
`RunLabReportUseCase` (puerto de entrada) → `RunLabReportService` (valida filtros) → `LabReportQueryPort` (puerto de salida) →
`LabReportQueryJdbcAdapter` (SQL + `PreparedStatement`) → MySQL remoto →
`ReportResult` → `ExportReportService` → `ReportExporter` (`Json/Excel/Pdf`) → archivo →
`ReportNotificationService` → `EmailSenderPort` → `JavaMailEmailSenderAdapter` → SMTP (Brevo).
