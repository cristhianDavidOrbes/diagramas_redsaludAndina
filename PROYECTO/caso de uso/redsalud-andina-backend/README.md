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

## Demo local

Cuando quieras probar la web, puedes ejecutar la clase `RedSaludAndinaApplication` desde el IDE con el perfil `local`. Desde Maven, instala primero los JARs de cada módulo en tu repositorio local y ejecuta el módulo de arranque.

```powershell
mvn install -DskipTests
mvn -pl identidad spring-boot:run '-Dspring-boot.run.profiles=local'
```

Abre [RedSalud Andina](http://127.0.0.1:8080/). La consola web usa la API del mismo servidor. Puedes elegir médico rural (`MED-RURAL-1`), especialista (`ESP-CARD-1`) o administración (`ADMIN-1`). La contraseña de las cuentas ficticias es `RedSaludLocal2026!`, configurable mediante `REDSALUD_LOCAL_PASSWORD`. El catálogo expone métodos, parámetros, cabeceras, cuerpos de ejemplo y respuestas. El token JWT se conserva en memoria durante la sesión.

El perfil `local` escucha en loopback, exige JWT para las APIs clínicas y usa adaptadores en memoria. Para probar persistencia con PostgreSQL, inicia Docker Compose y selecciona el perfil `postgres` en el módulo de arranque. La prueba Testcontainers se omite si Docker está inactivo.

## Comunicación entre contextos

| Patrón | Recorrido |
| --- | --- |
| Request/reply | Interconsulta envía `ConsultarCupo` a Agenda y recibe la disponibilidad con el mismo identificador de correlación. Se prueba desde `GET /api/v1/interconsultas/{id}/cupos/{cupoId}`. |
| Request/reply | Antes de emitir la receta, Receta pide a Episodio que confirme que el episodio existe y corresponde al paciente. |
| Publicador-suscriptor | Agenda publica `CupoReservado` después de guardar la reserva. Interconsulta pasa a `AGENDADA` si coincide el paciente. Analítica incrementa `redsalud.cupos.reservados` para el centro. |

Identidad verifica el acceso y Spring MVC dirige cada petición por método y ruta al controlador responsable. Los adaptadores intercambian mensajes por los canales locales de Spring Integration declarados en `identidad.mensajeria.CanalesMensajeriaConfig`. Los hechos se difunden a los suscriptores y las consultas reciben una respuesta correlacionada. La demo usa adaptadores en memoria para las integraciones externas. Sincronización registra idempotencia, conflictos y outbox. La aplicación de esos cambios sobre el registro de Episodio sigue pendiente.

## Documentación y ADRs
- [Mapa contexto → módulo → esquema, traducción ACL y tabla de conflictos](docs/tabla-contextos-esquemas.md)
- [ADR-001: Monolito modular](docs/adr/0001-monolito-modular.md)
- [ADR-002: Frontera con el legado (ACL + CQRS)](docs/adr/0002-frontera-legado-acl.md)
- [ADR-003: Offline-first e idempotencia](docs/adr/0003-offline-first-idempotencia.md)
- [ADR-004: Residencia, ABAC y auditoría inalterable](docs/adr/0004-residencia-y-auditoria.md)
- [Reporte reproducible de auditoría clínica](identidad/target/reporte-auditoria-ejemplo.md)
