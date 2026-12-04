package co.edu.ucc.redsalud.receta.servicio;

import co.edu.ucc.redsalud.receta.servicio.casos.EmitirRecetaUseCase;
import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.firma.FirmadorKmsPort;
import co.edu.ucc.redsalud.receta.persistencia.RecetaRepository;
import co.edu.ucc.redsalud.receta.mensajeria.contrato.VerificarEpisodioPort;
import co.edu.ucc.redsalud.receta.prescripcion.FirmaKms;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaException;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;

public class EmitirRecetaService implements EmitirRecetaUseCase {

    private final RecetaRepository repositorio;
    private final FirmadorKmsPort firmador;
    private final DespachoFarmaciaPort farmacia;

    private final VerificarEpisodioPort episodios;

    public EmitirRecetaService(RecetaRepository repositorio, FirmadorKmsPort firmador,
                               DespachoFarmaciaPort farmacia, VerificarEpisodioPort episodios) {
        this.repositorio = repositorio;
        this.firmador = firmador;
        this.farmacia = farmacia;
        this.episodios = episodios;
    }

    @Override
    public RecetaMedica emitir(String recetaId, String episodioId, String pacienteId,
                               String especialistaId, String medicamentos) {
        if (!episodios.correspondeAlPaciente(episodioId, pacienteId)) {
            throw new RecetaException("Se necesita un episodio registrado para este paciente");
        }
        String contenido = RecetaMedica.contenidoParaFirmar(
                recetaId, episodioId, pacienteId, especialistaId, medicamentos);
        FirmaKms firma = firmador.firmar(contenido);
        RecetaMedica receta = new RecetaMedica(
                recetaId, episodioId, pacienteId, especialistaId, medicamentos, firma, false, 0L);
        RecetaMedica guardada = repositorio.crear(receta);
        guardada.registrarDespacho(farmacia.publicarEnColaFarmacia(guardada));
        return repositorio.guardar(guardada);
    }
}
