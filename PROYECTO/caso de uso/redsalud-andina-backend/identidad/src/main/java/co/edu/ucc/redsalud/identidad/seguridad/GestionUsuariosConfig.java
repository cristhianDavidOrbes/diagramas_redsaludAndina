package co.edu.ucc.redsalud.identidad.seguridad;

import co.edu.ucc.redsalud.identidad.credenciales.RegistrarCredencialPort;
import co.edu.ucc.redsalud.identidad.persistencia.IdentidadRepository;
import co.edu.ucc.redsalud.identidad.servicio.CrearUsuarioService;
import co.edu.ucc.redsalud.identidad.servicio.casos.CrearUsuarioUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Profile("postgres")
class GestionUsuariosConfig {

    @Bean
    CrearUsuarioUseCase crearUsuarioUseCase(IdentidadRepository usuarios, RegistrarCredencialPort credenciales,
                                           PlatformTransactionManager gestor) {
        CrearUsuarioService servicio = new CrearUsuarioService(usuarios, credenciales);
        TransactionTemplate transaccion = new TransactionTemplate(gestor);
        return (solicitante, nuevo, contrasena) -> transaccion.execute(estado ->
                servicio.crear(solicitante, nuevo, contrasena));
    }
}
