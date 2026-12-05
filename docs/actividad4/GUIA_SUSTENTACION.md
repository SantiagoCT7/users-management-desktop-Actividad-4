# Guía de sustentación — Actividad 4

El video solicitado por el enunciado debe durar mínimo 10 minutos, con cámara encendida y explicación con voz propia. Esta guía es un orden sugerido; realiza y muestra las acciones realmente en tu computador.

## Guion sugerido (10–12 minutos)

1. **Presentación (1 min):** nombre, código, asignatura, grupo y CEA: Sistema de Gestión de Ensayos en Laboratorio de Control de Calidad.
2. **Arquitectura (1 min):** muestra el proyecto de Actividad 3, el menú CLI y las capas hexagonales. Explica que se conserva User y Sample.
3. **Base remota (1 min):** muestra el proveedor, la base MySQL, las tablas `samples`, `test_types`, `laboratory_tests`, `measurements` y `quality_certificates`. No muestres contraseñas.
4. **Cinco consultas (3 min):** ejecuta las opciones 1 a 5 desde la opción 12 del menú; usa los datos semilla documentados en README.
5. **Strategy (2 min):** exporta una misma consulta a JSON, Excel y PDF; abre cada archivo y muestra los registros.
6. **Notificación (1 min):** introduce un correo de prueba, genera el reporte y muestra el mensaje recibido.
7. **Manejo de fallos y código (1–2 min):** provoca una falla controlada de conexión o SMTP. Explica `LaboratoryQueryPort`, `LaboratoryQueryJdbcAdapter`, `ReportExporter`, sus tres estrategias y el adaptador JavaMail. Comprueba que el archivo queda conservado cuando falla el correo.

## Comprobaciones previas

- [ ] La base remota responde y contiene el esquema y los datos semilla.
- [ ] Se ejecutan las cinco consultas desde la consola.
- [ ] Se exporta una misma consulta a `.json`, `.xlsx` y `.pdf`.
- [ ] Se abre y revisa el contenido de los tres archivos.
- [ ] Se recibe el correo de prueba.
- [ ] Se demuestra al menos un fallo y la recuperación al menú o conservación del archivo.
- [ ] Se muestra el código desde la opción de consola hasta el adaptador JDBC.
- [ ] El video dura al menos 10 minutos, con cámara encendida.
- [ ] El video está publicado en YouTube o Google Drive desde la cuenta institucional y el enlace permite verlo.

No incluyas credenciales, contraseñas, tokens ni información privada en la grabación.
