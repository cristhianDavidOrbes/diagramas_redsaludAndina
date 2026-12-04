package co.edu.ucc.redsalud.legado.cache.dosniveles;

import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;
import co.edu.ucc.redsalud.legado.historial.MarcaFrescura;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;

final class RedisHistorialCache {

    private final StringRedisTemplate redis;

    RedisHistorialCache(StringRedisTemplate redis) {
        this.redis = redis;
    }

    Optional<HistorialCanonico> buscar(String pacienteId) {
        if (redis == null) {
            return Optional.empty();
        }
        try {
            String raw = redis.opsForValue().get("historial:" + pacienteId);
            if (raw == null) {
                return Optional.empty();
            }
            String[] partes = raw.split("\\|", 2);
            if (partes.length != 2) {
                return Optional.empty();
            }
            return Optional.of(new HistorialCanonico(
                    pacienteId, partes[1], Instant.parse(partes[0]), MarcaFrescura.FRESH, false));
        } catch (DataAccessException | DateTimeParseException ex) {
            return Optional.empty();
        }
    }

    void guardar(HistorialCanonico historial) {
        if (redis == null) {
            return;
        }
        try {
            redis.opsForValue().set(
                    "historial:" + historial.pacienteId(),
                    historial.fechaSincronizacion() + "|" + historial.resumenAntecedentes(),
                    Duration.ofHours(24));
        } catch (DataAccessException ex) {
            // La copia en memoria y el respaldo persistente siguen disponibles.
        }
    }
}
