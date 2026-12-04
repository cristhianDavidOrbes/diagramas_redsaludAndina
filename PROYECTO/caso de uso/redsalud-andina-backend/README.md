# RedSalud Andina — Backend Monolito Modular (Spring Boot 3.5 + Java 21)

Implementación concisa, hexagonal y verificada con **ArchUnit** del taller *Backend resiliente para teleconsulta rural: de los datos al código con Spring Boot*, basada en los diagramas de arquitectura y procesos guardados en ProcessFlow.

## Módulos y esquemas (9 contextos delimitados)

| Subdominio | Módulo (`co.edu.ucc.redsalud.*`) | Esquema Flyway | Responsabilidad clave |
| --- | --- | --- | --- |
| Core | `agenda` | `agenda` | Cupos de especialista con `@Version` (sin doble reserva) |
| Core | `interconsulta` | `interconsulta` | Máquina de estados `SOLICITADA → AGENDADA → ATENDIDA → CERRADA` |
| Core | `episodio` | `episodio` | Episodio clínico + adjuntos S3 cifrados con KMS (región única) |
| Core | `receta` | `receta` | Receta inmutable con firma KMS SHA-256 + despacho SQS FIFO |
| Soporte | `sincronizacion` | `sincronizacion` | `POST /sync/episodios` idempotente, Outbox + SQS FIFO, LWW doble valor / rechazo `409` |
| Soporte | `analitica` | `analitica` | Indicadores de adopción y SLO `>= 99,5 %` con Micrometer |
| Genérico | `identidad` | `identidad` | ACL OIDC/OAuth2 + ABAC (`@PreAuthorize` + `AuthorizationManager`) en servicio |
| Genérico | `legado` | `legado` | ACL SOAP + Resilience4j + caché L1/L2 + `GET /historial/{id}` con `X-Data-Freshness` |
| Genérico | `auditoria` | `auditoria` | Bitácora *append-only* con cadena SHA-256 + S3 Object Lock (`COMPLIANCE`) + reporte |

## Organización del código

Cada módulo agrupa sus reglas con nombres del negocio, como `agenda.cupos`, `interconsulta.derivacion` y `receta.prescripcion`. `entrada` contiene los controladores HTTP. `servicio` coordina los casos de uso que declara en `servicio.casos`. `persistencia` declara los contratos de repositorio y agrupa sus implementaciones en `jpa` y `memoria`. `mensajeria.entrada` y `mensajeria.salida` alojan los adaptadores del bus donde el módulo los necesita.

En Episodio, `adjuntos.AdjuntoCifrado` representa el archivo asociado a un episodio, `adjuntos.contrato.AdjuntoStoragePort` define la operación de almacenamiento y `adjuntos.s3.S3AdjuntoKmsAdapter` la implementa con S3 y cifrado KMS.

## Compilar y probar

Usa Java 21 y Maven desde la carpeta del `pom.xml` principal.

```powershell
# Probar el proyecto sin empaquetar ni abrir un servidor HTTP
mvn test
# Compilar solo Agenda
mvn -pl agenda -am compile
# Ejecutar ArchUnit y comprobar los límites de los nueve contextos
mvn -pl identidad -am '-Dtest=ArquitecturaTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

El POM raíz agrega exactamente nueve módulos. Las carpetas `<modulo>/` están al mismo nivel que el POM raíz. Cada una tiene su propio `pom.xml`, `src/` y genera un JAR en su `target/` al ejecutar `package`. Por ejemplo, `mvn -pl agenda package` genera el JAR de Agenda. **Identidad y Acceso** contiene el arranque del monolito, el punto de entrada HTTP y los canales del bus. Sus dependencias Maven de alcance `runtime` reúnen los otros ocho JARs para ejecutarlos juntos. ArchUnit comprueba que el código de los contextos conserve sus límites. El informe JaCoCo se genera en `identidad/target/site/jacoco-aggregate/` con `mvn verify`.

## Operación local con PostgreSQL

Ejecuta `RedSaludAndinaApplication` desde el IDE. El perfil predeterminado es `postgres`, Flyway prepara la base y la aplicación escucha en `127.0.0.1:8080`. Configura `DB_URL`, `DB_USER` y `DB_PASS` para tu PostgreSQL local. Si usas el servicio PostgreSQL de `docker-compose.yml`, la base y el usuario son `redsalud` y la contraseña de esa base es `redsalud_dev`.

Configura estas contraseñas al iniciar por primera vez. PostgreSQL guarda el hash BCrypt de cada cuenta. En arranques posteriores conserva las credenciales existentes.

| Cuenta | Rol | Contraseña inicial |
| --- | --- | --- |
| `MED-RURAL-1` | Médico rural | `REDSALUD_PASSWORD_MEDICO` |
| `ESP-CARD-1` | Especialista | `REDSALUD_PASSWORD_ESPECIALISTA` |
| `ADMIN-1` | Administrativo | `REDSALUD_PASSWORD_ADMIN` |
| `ADMIN-RED-1` | Admin de Red / TI | `REDSALUD_PASSWORD_ADMIN_RED` |

Abre [RedSalud Andina](http://127.0.0.1:8080/). El Admin de Red puede crear cuentas y asignar roles mediante la consola o `POST /api/v1/identidad/usuarios`. El catálogo usa datos ficticios, y la base conserva las operaciones ejecutadas.

El JWT contiene el identificador interno de la cuenta, el emisor y las fechas de emisión y vencimiento. La consola obtiene los datos de perfil por `GET /api/v1/identidad/perfil` con Bearer. Identidad consulta las asignaciones de pacientes al autorizar el acceso clínico.

PostgreSQL conserva las asignaciones de pacientes, las métricas, el historial local de prueba, la cola de farmacia y la bitácora de auditoría. Los adjuntos quedan cifrados con AES-256-GCM. Para guardarlos, configura `REDSALUD_ADJUNTOS_KEY` con una clave de 32 bytes codificada en Base64 y conserva esa misma clave para poder leerlos. Las recetas se firman con Ed25519 y su pedido queda en `receta.pedidos_farmacia`. La ruta de la clave de firma se configura mediante `REDSALUD_LOCAL_RECETA_CLAVE`.

La aplicación consulta la copia persistida del historial cuando `LEGADO_SOAP_URI` está vacío. Si se configura esa variable, consulta el servicio SOAP indicado. El perfil explícito `local` conserva los adaptadores en memoria para las pruebas existentes.

## Comunicación entre contextos

| Patrón | Recorrido |
| --- | --- |
| Request/reply | Interconsulta envía `ConsultarCupo` a Agenda y recibe la disponibilidad con el mismo identificador de correlación. Se prueba desde `GET /api/v1/interconsultas/{id}/cupos/{cupoId}`. |
| Request/reply | Antes de emitir la receta, Receta pide a Episodio que confirme que el episodio existe y corresponde al paciente. |
| Request/reply | Sincronización pide a Episodio aplicar la nota o los signos vitales y Episodio consulta los permisos a Identidad. |
| Publicador-suscriptor | Agenda publica `CupoReservado` después de guardar la reserva. Interconsulta pasa a `AGENDADA` si coincide el paciente. Analítica incrementa `redsalud.cupos.reservados` para el centro. |

Identidad verifica el acceso y Spring MVC dirige cada petición al controlador responsable. Los adaptadores intercambian mensajes por los canales locales de Spring Integration declarados en `identidad.mensajeria.CanalesMensajeriaConfig`. Sincronización compara el sello del centro con el sello persistido de cada campo y registra el resultado idempotente. Los eventos de cambios aplicados llegan a la cola duradera local desde el outbox.

## Documentación y ADRs
- [Mapa contexto → módulo → esquema, traducción ACL y tabla de conflictos](docs/tabla-contextos-esquemas.md)
- [ADR-001: Monolito modular](docs/adr/0001-monolito-modular.md)
- [ADR-002: Frontera con el legado (ACL + CQRS)](docs/adr/0002-frontera-legado-acl.md)
- [ADR-003: Offline-first e idempotencia](docs/adr/0003-offline-first-idempotencia.md)
- [ADR-004: Residencia, ABAC y auditoría inalterable](docs/adr/0004-residencia-y-auditoria.md)
- [Reporte reproducible de auditoría clínica](identidad/target/reporte-auditoria-ejemplo.md)
