package co.edu.ucc.redsalud.receta.prescripcion;

import java.util.Objects;

public class RecetaMedica {

    private final String recetaId;
    private final String episodioId;
    private final String pacienteId;
    private final String especialistaId;
    private final String medicamentos;
    private final FirmaKms firma;
    private EstadoFarmacia estadoFarmacia;
    private final long version;

    public RecetaMedica(String recetaId, String episodioId, String pacienteId, String especialistaId,
                        String medicamentos, FirmaKms firma, boolean enviadaFarmacia, long version) {
        this(recetaId, episodioId, pacienteId, especialistaId, medicamentos, firma,
                enviadaFarmacia ? EstadoFarmacia.ENVIADA : EstadoFarmacia.PENDIENTE, version);
    }

    public RecetaMedica(String recetaId, String episodioId, String pacienteId, String especialistaId,
                        String medicamentos, FirmaKms firma, EstadoFarmacia estadoFarmacia, long version) {
        this.recetaId = Objects.requireNonNull(recetaId, "recetaId obligatorio");
        this.episodioId = Objects.requireNonNull(episodioId, "episodioId obligatorio");
        this.pacienteId = Objects.requireNonNull(pacienteId, "pacienteId obligatorio");
        this.especialistaId = Objects.requireNonNull(especialistaId, "especialistaId obligatorio");
        this.medicamentos = Objects.requireNonNull(medicamentos, "medicamentos obligatorios");
        this.firma = Objects.requireNonNull(firma, "Toda receta emitida debe llevar firma");
        this.estadoFarmacia = Objects.requireNonNull(estadoFarmacia, "estadoFarmacia obligatorio");
        this.version = version;
    }

    public void intentarModificar(String nuevosMedicamentos) {
        throw new RecetaException("Receta firmada es inmutable; anule y emita una nueva: " + recetaId);
    }

    public void registrarDespacho(EstadoFarmacia estado) {
        this.estadoFarmacia = Objects.requireNonNull(estado);
    }

    public static String contenidoParaFirmar(String recetaId, String episodioId, String pacienteId,
                                              String especialistaId, String medicamentos) {
        return ContenidoCanonicoReceta.serializar(recetaId, episodioId, pacienteId, especialistaId, medicamentos);
    }

    public String recetaId() { return recetaId; }
    public String episodioId() { return episodioId; }
    public String pacienteId() { return pacienteId; }
    public String especialistaId() { return especialistaId; }
    public String medicamentos() { return medicamentos; }
    public FirmaKms firma() { return firma; }
    public boolean enviadaFarmacia() { return estadoFarmacia == EstadoFarmacia.ENVIADA; }
    public EstadoFarmacia estadoFarmacia() { return estadoFarmacia; }
    public long version() { return version; }
}
