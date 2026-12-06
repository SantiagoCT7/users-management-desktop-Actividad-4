# Diagrama Entidad-Relacion (DER) - CEA Laboratorio de control de calidad

![DER](DER.png)

Relaciones principales (cardinalidad):

| Relacion | Cardinalidad | Implementacion |
|----------|--------------|----------------|
| Cliente - Lote | 1 : N | `batches.customer_id` -> `customers.id` (FK) |
| Lote - Muestra | 1 : N | `samples.batch_code` -> `batches.batch_code` (**referencia logica**, sin FK fisica) |
| Muestra - Ensayo | 1 : N (la muestra se reutiliza en varios ensayos) | `tests.sample_id` -> `samples.id` (FK) |
| Tipo de ensayo - Ensayo | 1 : N | `tests.test_type_id` -> `test_types.id` (FK) |
| Analista (usuario) - Ensayo | 1 : N | `tests.analyst_id` -> `users.id` (FK) |
| Ensayo - Medida | 1 : N | `measurements.test_id` -> `tests.id` (FK, ON DELETE CASCADE) |
| Lote - Certificado | 1 : N | `certificates.batch_code` -> `batches.batch_code` (FK) |
| Director (usuario) - Certificado | 1 : N (opcional hasta que se firma) | `certificates.signed_by` -> `users.id` (FK, NULL permitido) |

Las tablas `users` y `samples` son las de las Actividades 1 a 3 y **no se modificaron**.

## Codigo fuente del diagrama (Mermaid)

El archivo [`DER.mmd`](DER.mmd) contiene el codigo; se puede editar en https://mermaid.live y exportar de nuevo a PNG.
Si cambias el esquema, actualiza `DER.mmd`/`DER.png`, `modelo-relacional.md` y los scripts de `database/`.
