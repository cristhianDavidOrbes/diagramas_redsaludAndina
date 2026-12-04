package co.edu.ucc.redsalud.receta.mensajeria.contrato;

public interface VerificarEpisodioPort {

    boolean correspondeAlPaciente(String episodioId, String pacienteId);
}
