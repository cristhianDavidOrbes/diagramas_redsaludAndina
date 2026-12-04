package co.edu.ucc.redsalud.episodio.mensajeria.contrato;

public interface AccesoPacientePort {

    boolean autorizado(String usuarioId, String pacienteId, String recursoId);
}
