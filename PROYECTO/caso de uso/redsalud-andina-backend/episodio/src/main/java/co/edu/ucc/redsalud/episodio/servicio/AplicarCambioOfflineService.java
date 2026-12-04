package co.edu.ucc.redsalud.episodio.servicio;

import co.edu.ucc.redsalud.episodio.mensajeria.contrato.AccesoPacientePort;
import co.edu.ucc.redsalud.episodio.persistencia.CambioClinicoRepository;
import co.edu.ucc.redsalud.episodio.persistencia.CambioClinicoRepository.Campo;
import co.edu.ucc.redsalud.episodio.servicio.casos.AplicarCambioOfflineUseCase;
import java.time.temporal.ChronoUnit;

public class AplicarCambioOfflineService implements AplicarCambioOfflineUseCase {

    private final CambioClinicoRepository cambios;
    private final AccesoPacientePort acceso;

    public AplicarCambioOfflineService(CambioClinicoRepository cambios, AccesoPacientePort acceso) {
        this.cambios = cambios;
        this.acceso = acceso;
    }

    @Override
    public Respuesta aplicar(Solicitud solicitud) {
        Campo campo;
        try {
            campo = Campo.valueOf(solicitud.tipo());
        } catch (IllegalArgumentException ex) {
            return Respuesta.rechazada(409);
        }
        var actual = cambios.bloquearCampo(solicitud.episodioId(), campo).orElse(null);
        if (actual == null) {
            return Respuesta.rechazada(404);
        }
        if (!acceso.autorizado(solicitud.usuarioId(), actual.pacienteId(), solicitud.episodioId())) {
            return Respuesta.rechazada(403);
        }
        var sello = solicitud.sello().truncatedTo(ChronoUnit.MICROS);
        boolean vigente = !sello.isBefore(actual.sello());
        boolean distintos = !actual.valor().equals(solicitud.valor());
        if (vigente) {
            cambios.actualizarCampo(solicitud.episodioId(), campo, solicitud.valor(), sello);
        }
        String ganador = vigente ? solicitud.valor() : actual.valor();
        String desplazado = distintos ? (vigente ? actual.valor() : solicitud.valor()) : null;
        return Respuesta.aceptada(vigente, ganador, desplazado);
    }
}
