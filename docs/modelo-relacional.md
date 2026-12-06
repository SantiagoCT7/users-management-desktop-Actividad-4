# Modelo relacional - CEA Laboratorio de control de calidad

Notacion: **PK** clave primaria, *FK* clave foranea, `UK` unica, `?` admite NULL.

```
users(id PK, name, email UK, password, role, status, created_at, updated_at)

customers(id PK, name, contact_email, phone?, city, region, registered_at)

batches(batch_code PK, customer_id FK -> customers.id, produced_date, units)

samples(id PK, product_name, batch_code, received_date, status, created_at, updated_at)
        batch_code ~> batches.batch_code          (referencia logica)

test_types(id PK, code UK, name, unit, min_required?, max_allowed?, price)

tests(id PK, sample_id FK -> samples.id, test_type_id FK -> test_types.id,
      analyst_id FK -> users.id, performed_at, result, fee)

measurements(id PK, test_id FK -> tests.id, parameter, measured_value, unit)

certificates(id PK, batch_code FK -> batches.batch_code, issued_at,
             signed_by? FK -> users.id, status)
```

## Dominios de los campos enumerados

| Campo | Valores |
|-------|---------|
| `users.role` | ADMIN, MEMBER, REVIEWER |
| `users.status` | ACTIVE, INACTIVE, PENDING, BLOCKED |
| `samples.status` | RECEIVED, IN_ANALYSIS, ANALYZED, DISCARDED |
| `tests.result` | PENDING, PASSED, FAILED |
| `certificates.status` | DRAFT, SIGNED |

## Decisiones de diseno

* **Muestra reutilizable:** `tests.sample_id` no es unico, por lo que una muestra puede tener varios ensayos.
* **Condiciones minimas por tipo de ensayo:** `test_types.min_required` y `max_allowed` guardan los limites que fija la normativa para cada tipo.
* **Certificado por lote:** se emite sobre `batches` (no sobre la muestra) y solo es valido cuando `status = SIGNED` y `signed_by` es el director.
* **Sin FK fisica `samples.batch_code -> batches.batch_code`:** el CRUD de muestras de la Actividad 3 permite registrar
  una muestra con cualquier codigo de lote. Una FK fisica cambiaria ese comportamiento. Si se desea, se puede agregar despues con:
  `ALTER TABLE samples ADD CONSTRAINT fk_samples_batch FOREIGN KEY (batch_code) REFERENCES batches (batch_code);`
* **Integridad de ensayos:** no se puede borrar una muestra que ya tiene ensayos (FK `RESTRICT` por defecto); es intencional para conservar la trazabilidad del laboratorio.

## Correspondencia con las consultas implementadas

| Consulta | Tablas que usa |
|----------|----------------|
| 1 - Clientes registrados | `customers` |
| 2 - Historial de ensayos de un cliente | `customers`, `batches`, `samples`, `tests`, `test_types` |
| 3 - Ensayos de un periodo | `tests`, `samples`, `test_types`, `users` |
| 4 - Productos mas ensayados | `samples`, `tests` |
| 5 - Clientes por monto facturado | `customers`, `batches`, `samples`, `tests` |
