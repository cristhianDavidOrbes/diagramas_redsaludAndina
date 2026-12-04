package co.edu.ucc.redsalud.receta.persistencia.jpa;

import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import org.springframework.jdbc.core.JdbcTemplate;

public final class ColaFarmaciaPostgresAdapter implements DespachoFarmaciaPort {

    private final JdbcTemplate jdbc;

    public ColaFarmaciaPostgresAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public EstadoFarmacia publicarEnColaFarmacia(RecetaMedica receta) {
        jdbc.update("""
                INSERT INTO receta.pedidos_farmacia (receta_id)
                VALUES (?)
                ON CONFLICT (receta_id) DO NOTHING
                """, receta.recetaId());
        return EstadoFarmacia.ENCOLADA_LOCAL;
    }
}
