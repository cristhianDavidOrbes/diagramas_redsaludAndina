package co.edu.ucc.redsalud;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.data.repository.Repository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Reglas para los nueve contextos de RedSalud Andina.
 * Los paquetes reflejan las responsabilidades de cada contexto. Aquí se definen
 * sus roles arquitectónicos para verificar las dependencias y aislar la tecnología.
 */
@AnalyzeClasses(
        packages = "co.edu.ucc.redsalud",
        importOptions = ImportOption.DoNotIncludeTests.class)
public class ArquitecturaTest {

    private static final String BASE_PACKAGE = "co.edu.ucc.redsalud";

    private static final String[] JAVA = {"java.."};
    private static final String[] MODELOS = {
            "..agenda.cupos", "..analitica.indicadores", "..auditoria.trazas",
            "..episodio.clinica", "..episodio.adjuntos", "..episodio.error",
            "..identidad.politica", "..interconsulta.derivacion", "..legado.historial",
            "..receta.prescripcion", "..sincronizacion.lote", "..sincronizacion.outbox"
    };
    private static final String[] CONTRATOS_ENTRADA = {"..servicio.casos.."};
    private static final String[] SERVICIOS = {"..servicio"};
    private static final String[] CONTRATOS_SALIDA = {
            "..persistencia", "..auditoria.archivo", "..episodio.adjuntos.contrato",
            "..identidad.credenciales", "..identidad.auditoria", "..mensajeria.contrato",
            "..legado.acl", "..legado.cache", "..receta.firma", "..receta.farmacia",
            "..sincronizacion.outbox.contrato"
    };

    private static final String ENTRADA_HTTP = BASE_PACKAGE + ".*.entrada";
    private static final String PERSISTENCIA_JPA = "..persistencia.jpa..";
    private static final String PERSISTENCIA_MEMORIA = "..persistencia.memoria..";
    private static final String[] ADAPTADORES_ENTRADA = {ENTRADA_HTTP, "..mensajeria.entrada.."};
    private static final String[] ADAPTADORES_SALIDA = {
            PERSISTENCIA_JPA, PERSISTENCIA_MEMORIA, "..mensajeria.salida..", "..analitica.metricas..",
            "..auditoria.archivo.s3..", "..auditoria.archivo.postgres..",
            "..episodio.adjuntos.s3..", "..episodio.adjuntos.postgres..",
            "..identidad.credenciales.local..", "..identidad.credenciales.postgres..",
            "..identidad.oidc..", "..legado.acl.soap..", "..legado.acl.memoria..",
            "..legado.cache.dosniveles..", "..receta.farmacia.sqs..", "..receta.firma.local..",
            "..sincronizacion.outbox.sqs.."
    };
    private static final String[] CONFIGURACION = {
            "..configuracion..", "..identidad.seguridad..", "..identidad.mensajeria"
    };
    private static final String[] PAQUETES_TECNICOS = paquetes(
            ADAPTADORES_ENTRADA, ADAPTADORES_SALIDA, CONFIGURACION);
    private static final String[] CASOS_DE_USO = paquetes(CONTRATOS_ENTRADA, CONTRATOS_SALIDA, SERVICIOS);

    @ArchTest
    static final ArchRule ningunModuloPuedeDependerDeOtro = slices()
            .matching(BASE_PACKAGE + ".(*)..")
            .should().notDependOnEachOther()
            .allowEmptyShould(true)
            .as("QUÉ NO PUEDE HACER: ningún contexto delimitado puede importar o depender de otro contexto");

    @ArchTest
    static final ArchRule ningunModuloPuedeTenerCiclos = slices()
            .matching(BASE_PACKAGE + ".(*)..")
            .should().beFreeOfCycles()
            .allowEmptyShould(true)
            .as("QUÉ NO PUEDE HACER: prohibido cualquier ciclo de dependencias entre módulos");

    @ArchTest
    static final ArchRule ningunSubpaquetePuedeTenerCiclos = slices()
            .matching(BASE_PACKAGE + ".(**)")
            .should().beFreeOfCycles()
            .allowEmptyShould(true)
            .as("QUÉ NO PUEDE HACER: prohibido cualquier ciclo entre paquetes internos");

    @ArchTest
    static final ArchRule prohibidasRelacionesJpaEntreModulos = fields()
            .that().areDeclaredInClassesThat().areAnnotatedWith(Entity.class)
            .and(esRelacionJpa())
            .should(noApuntarAOtroContexto())
            .allowEmptyShould(true)
            .as("REGLA DE ORO (Bloque 1.4): prohibido @ManyToOne/@OneToMany/@OneToOne/@ManyToMany cruzando módulos");

    @ArchTest
    static final ArchRule dominioSoloPuedeUsarJavaYDominio = classes()
            .that().resideInAnyPackage(MODELOS)
            .should().onlyDependOnClassesThat().resideInAnyPackage(paquetes(JAVA, MODELOS))
            .allowEmptyShould(true)
            .as("QUÉ SÍ PUEDE HACER dominio: usar Java estándar y los paquetes de modelos del mismo contexto");

    @ArchTest
    static final ArchRule dominioNoPuedeUsarFrameworksNiOtrasCapas = noClasses()
            .that().resideInAnyPackage(MODELOS)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.validation..",
                    "jakarta.servlet..",
                    "jakarta.transaction..",
                    "jakarta.xml..",
                    "javax.xml..",
                    "software.amazon..",
                    "io.awspring..",
                    "io.github.resilience4j..",
                    "com.github.benmanes..",
                    "io.micrometer..",
                    "io.opentelemetry..",
                    "org.slf4j..",
                    "com.fasterxml.jackson..")
            .orShould().dependOnClassesThat().resideInAnyPackage(paquetes(CASOS_DE_USO, PAQUETES_TECNICOS))
            .allowEmptyShould(true)
            .as("QUÉ NO PUEDE HACER dominio: depender de frameworks, contratos, casos de uso o adaptadores");

    @ArchTest
    static final ArchRule dominioNoPuedeLlevarAnotacionesDeFramework = noClasses()
            .that().resideInAnyPackage(MODELOS)
            .should().beAnnotatedWith(Entity.class)
            .orShould().beAnnotatedWith(Service.class)
            .orShould().beAnnotatedWith(Component.class)
            .orShould().beAnnotatedWith(org.springframework.stereotype.Repository.class)
            .orShould().beAnnotatedWith(RestController.class)
            .orShould().beAnnotatedWith(PreAuthorize.class)
            .orShould().beAnnotatedWith(enPaquete("org.springframework"))
            .orShould().beAnnotatedWith(enPaquete("jakarta.persistence"))
            .allowEmptyShould(true)
            .as("QUÉ NO PUEDE HACER dominio: usar anotaciones de Spring o JPA");

    @ArchTest
    static final ArchRule puertosEntradaSoloPuedenUsarJavaYDominio = classes()
            .that().resideInAnyPackage(CONTRATOS_ENTRADA)
            .should().onlyDependOnClassesThat().resideInAnyPackage(paquetes(JAVA, MODELOS, CONTRATOS_ENTRADA))
            .allowEmptyShould(true)
            .as("Los contratos de entrada solo usan Java estándar, modelos y otros contratos de entrada");

    @ArchTest
    static final ArchRule puertosSalidaSoloPuedenUsarJavaYDominio = classes()
            .that().resideInAnyPackage(CONTRATOS_SALIDA)
            .should().onlyDependOnClassesThat().resideInAnyPackage(paquetes(JAVA, MODELOS, CONTRATOS_SALIDA))
            .allowEmptyShould(true)
            .as("Los contratos de salida solo usan Java estándar, modelos y otros contratos de salida");

    @ArchTest
    static final ArchRule serviciosSoloPuedenUsarJavaDominioYPuertos = classes()
            .that().resideInAnyPackage(SERVICIOS)
            .should().onlyDependOnClassesThat().resideInAnyPackage(paquetes(JAVA, MODELOS, CASOS_DE_USO))
            .allowEmptyShould(true)
            .as("Los servicios coordinan modelos y contratos usando Java estándar");

    @ArchTest
    static final ArchRule aplicacionNoPuedeUsarTecnologiaNiInfraestructura = noClasses()
            .that().resideInAnyPackage(CASOS_DE_USO)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.servlet..",
                    "jakarta.transaction..",
                    "jakarta.xml..",
                    "javax.xml..",
                    "software.amazon..",
                    "io.awspring..",
                    "io.github.resilience4j..",
                    "com.github.benmanes..",
                    "io.micrometer..",
                    "io.opentelemetry..")
            .orShould().dependOnClassesThat().resideInAnyPackage(PAQUETES_TECNICOS)
            .allowEmptyShould(true)
            .as("Los servicios y contratos se mantienen independientes de frameworks y adaptadores");

    @ArchTest
    static final ArchRule adaptadoresEntradaNoPuedenDependerDeSalidaNiConfig = noClasses()
            .that().resideInAnyPackage(ADAPTADORES_ENTRADA)
            .should().dependOnClassesThat().resideInAnyPackage(paquetes(ADAPTADORES_SALIDA, CONFIGURACION))
            .allowEmptyShould(true)
            .as("Los adaptadores de entrada se mantienen separados de los adaptadores de salida y la configuración");

    @ArchTest
    static final ArchRule entradaSoloPuedeInvocarPuertosDeEntrada = noClasses()
            .that().resideInAnyPackage(ADAPTADORES_ENTRADA)
            .should().dependOnClassesThat().resideInAnyPackage(paquetes(SERVICIOS, CONTRATOS_SALIDA))
            .allowEmptyShould(true)
            .as("Los adaptadores de entrada usan los contratos de entrada para ejecutar casos de uso");

    @ArchTest
    static final ArchRule adaptadoresSalidaNoPuedenDependerDeEntradaNiConfig = noClasses()
            .that().resideInAnyPackage(ADAPTADORES_SALIDA)
            .should().dependOnClassesThat().resideInAnyPackage(paquetes(ADAPTADORES_ENTRADA, CONFIGURACION))
            .allowEmptyShould(true)
            .as("Los adaptadores de salida se mantienen separados de los adaptadores de entrada y la configuración");

    @ArchTest
    static final ArchRule salidaNoPuedeInvocarPuertosEntradaNiServicios = noClasses()
            .that().resideInAnyPackage(ADAPTADORES_SALIDA)
            .should().dependOnClassesThat().resideInAnyPackage(paquetes(CONTRATOS_ENTRADA, SERVICIOS))
            .allowEmptyShould(true)
            .as("Los adaptadores de salida implementan sus contratos sin invocar casos de uso ni servicios");

    @ArchTest
    static final ArchRule configuracionNoPuedeDependerDeEntrada = noClasses()
            .that().resideInAnyPackage(CONFIGURACION)
            .should().dependOnClassesThat().resideInAnyPackage(ADAPTADORES_ENTRADA)
            .allowEmptyShould(true)
            .as("La configuración no depende de los adaptadores de entrada");

    @ArchTest
    static final ArchRule direccionDependenciasPorResponsabilidad = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .optionalLayer("Dominio").definedBy(MODELOS)
            .optionalLayer("PuertosEntrada").definedBy(CONTRATOS_ENTRADA)
            .optionalLayer("PuertosSalida").definedBy(CONTRATOS_SALIDA)
            .optionalLayer("Servicios").definedBy(SERVICIOS)
            .optionalLayer("Entrada").definedBy(ADAPTADORES_ENTRADA)
            .optionalLayer("Salida").definedBy(ADAPTADORES_SALIDA)
            .optionalLayer("Config").definedBy(CONFIGURACION)
            .whereLayer("Dominio").mayOnlyBeAccessedByLayers(
                    "PuertosEntrada", "PuertosSalida", "Servicios", "Entrada", "Salida", "Config")
            .whereLayer("PuertosEntrada").mayOnlyBeAccessedByLayers("Servicios", "Entrada", "Config")
            .whereLayer("PuertosSalida").mayOnlyBeAccessedByLayers("Servicios", "Salida", "Config")
            .whereLayer("Servicios").mayOnlyBeAccessedByLayers("Config")
            .whereLayer("Entrada").mayNotBeAccessedByAnyLayer()
            .whereLayer("Salida").mayOnlyBeAccessedByLayers("Config")
            .whereLayer("Config").mayNotBeAccessedByAnyLayer()
            .allowEmptyShould(true)
            .as("Dirección de las dependencias por responsabilidad dentro de cada contexto");

    // =========================================================================
    // 3. GUARDRAILS ESPECÍFICOS DEL TALLER (DÓNDE SÍ Y DÓNDE NO VA CADA STACK)
    // =========================================================================

    @ArchTest
    static final ArchRule soapLegadoSoloPuedeUsarseEnLegadoInfraestructura = noClasses()
            .that().resideOutsideOfPackages("..legado.acl.soap..", "..legado.configuracion..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.ws..",
                    "jakarta.xml.ws..",
                    "jakarta.xml.bind..",
                    "jakarta.xml.soap..",
                    "javax.xml.soap..")
            .allowEmptyShould(true)
            .as("SOAP se aísla en el adaptador ACL y la configuración de Legado");

    @ArchTest
    static final ArchRule aclOidcSoloPuedeUsarseEnIdentidadInfraestructura = noClasses()
            .that().resideOutsideOfPackages("..identidad.oidc..", "..identidad.seguridad..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.security.oauth2..")
            .allowEmptyShould(true)
            .as("OAuth2 se aísla en seguridad y OIDC de Identidad");

    @ArchTest
    static final ArchRule resilienciaYCacheSoloPuedenUsarseEnInfraestructura = noClasses()
            .that().resideOutsideOfPackages(PAQUETES_TECNICOS)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "io.github.resilience4j..",
                    "com.github.benmanes.caffeine..",
                    "org.springframework.cache..",
                    "org.springframework.data.redis..")
            .allowEmptyShould(true)
            .as("Resilience4j, Caffeine y Redis se usan en los adaptadores y la configuración");

    @ArchTest
    static final ArchRule awsSqsS3KmsYStreamSoloPuedenUsarseEnInfraestructura = noClasses()
            .that().resideOutsideOfPackages(PAQUETES_TECNICOS)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "software.amazon.awssdk..",
                    "io.awspring.cloud..",
                    "org.springframework.cloud.stream..",
                    "org.springframework.integration..",
                    "org.springframework.messaging..")
            .allowEmptyShould(true)
            .as("AWS y las bibliotecas de mensajería se usan en los adaptadores y la configuración");

    @ArchTest
    static final ArchRule entidadesJpaSoloEnInfraestructuraSalida = classes()
            .that().areAnnotatedWith(Entity.class)
            .should().resideInAPackage(PERSISTENCIA_JPA)
            .andShould().haveSimpleNameEndingWith("JpaEntity")
            .allowEmptyShould(true)
            .as("Las entidades JPA pertenecen a persistencia.jpa y terminan en JpaEntity");

    @ArchTest
    static final ArchRule repositoriosSpringDataSoloEnInfraestructuraSalida = classes()
            .that().areAssignableTo(Repository.class)
            .or().areAnnotatedWith(org.springframework.stereotype.Repository.class)
            .should().resideInAPackage(PERSISTENCIA_JPA)
            .allowEmptyShould(true)
            .as("Los repositorios Spring Data pertenecen a persistencia.jpa");

    @ArchTest
    static final ArchRule adaptadoresJpaYMemoriaAislados = noClasses()
            .that().resideInAPackage(PERSISTENCIA_JPA)
            .should().dependOnClassesThat().resideInAPackage(PERSISTENCIA_MEMORIA)
            .allowEmptyShould(true)
            .as("Los adaptadores JPA son independientes de las implementaciones en memoria");

    @ArchTest
    static final ArchRule controladoresRestSoloEnEntradaYConNombreController = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().resideInAPackage(ENTRADA_HTTP)
            .andShould().haveSimpleNameEndingWith("Controller")
            .allowEmptyShould(true)
            .as("Los controladores REST pertenecen a entrada y terminan en Controller");

    @ArchTest
    static final ArchRule controladoresSinJpaNiSeguridadDirecta = noClasses()
            .that().resideInAPackage(ENTRADA_HTTP)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "jakarta.persistence..",
                    "jakarta.annotation.security..",
                    "org.springframework.data..",
                    "org.springframework.jdbc..",
                    "org.springframework.security..")
            .allowEmptyShould(true)
            .as("Bloque 4.1: los controladores no acceden a BD/JPA ni evalúan seguridad en la frontera HTTP");

    @ArchTest
    static final ArchRule observabilidadSoloEnInfraestructura = noClasses()
            .that().resideOutsideOfPackages(PAQUETES_TECNICOS)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "io.micrometer..",
                    "io.opentelemetry..")
            .allowEmptyShould(true)
            .as("Micrometer y OpenTelemetry se instrumentan en los adaptadores y la configuración");

    @ArchTest
    static final ArchRule sinInyeccionPorCampos = GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule sinSalidasEstandar = GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule sinJavaUtilLogging = GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule sinExcepcionesGenericas = GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule sinJodaTime = GeneralCodingRules.NO_CLASSES_SHOULD_USE_JODATIME
            .allowEmptyShould(true);

    // =========================================================================
    // HELPERS
    // =========================================================================

    private static String[] paquetes(String[]... grupos) {
        return Arrays.stream(grupos).flatMap(Arrays::stream).toArray(String[]::new);
    }

    private static DescribedPredicate<JavaField> esRelacionJpa() {
        return new DescribedPredicate<>("anotado con @ManyToOne, @OneToMany, @OneToOne o @ManyToMany") {
            @Override
            public boolean test(JavaField field) {
                return field.isAnnotatedWith(ManyToOne.class)
                        || field.isAnnotatedWith(OneToMany.class)
                        || field.isAnnotatedWith(OneToOne.class)
                        || field.isAnnotatedWith(ManyToMany.class);
            }
        };
    }

    private static DescribedPredicate<JavaAnnotation<?>> enPaquete(String prefijo) {
        return new DescribedPredicate<>("anotación en el paquete " + prefijo) {
            @Override
            public boolean test(JavaAnnotation<?> annotation) {
                return annotation.getRawType().getPackageName().startsWith(prefijo);
            }
        };
    }

    private static ArchCondition<JavaField> noApuntarAOtroContexto() {
        return new ArchCondition<>("no referenciar entidades JPA de otro contexto delimitado") {
            @Override
            public void check(JavaField field, ConditionEvents events) {
                Optional<String> moduloOrigen = extraerModulo(field.getOwner().getPackageName());
                Optional<String> moduloDestino = extraerModulo(field.getRawType().getPackageName());
                if (moduloOrigen.isPresent()
                        && moduloDestino.isPresent()
                        && !moduloOrigen.get().equals(moduloDestino.get())) {
                    events.add(SimpleConditionEvent.violated(
                            field,
                            "Relación JPA prohibida entre módulos: " + moduloOrigen.get()
                                    + " -> " + moduloDestino.get() + " en " + field.getFullName()));
                }
            }
        };
    }

    private static Optional<String> extraerModulo(String packageName) {
        String prefijo = BASE_PACKAGE + ".";
        if (!packageName.startsWith(prefijo)) {
            return Optional.empty();
        }
        String resto = packageName.substring(prefijo.length());
        int punto = resto.indexOf('.');
        return Optional.of(punto > 0 ? resto.substring(0, punto) : resto);
    }
}
