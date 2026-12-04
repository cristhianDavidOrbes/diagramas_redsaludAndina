package co.edu.ucc.redsalud.legado.cache.dosniveles;

import co.edu.ucc.redsalud.legado.cache.ReadModelCachePort;
import co.edu.ucc.redsalud.legado.historial.HistorialCanonico;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;

public class CacheTwoLevelAdapter implements ReadModelCachePort {

    private final Cache<String, HistorialCanonico> l1;
    private final RedisHistorialCache redisL2;
    private final ReadModelCachePort respaldo;

    public CacheTwoLevelAdapter(StringRedisTemplate redisL2) {
        this(redisL2, null);
    }

    public CacheTwoLevelAdapter(StringRedisTemplate redisL2, ReadModelCachePort respaldo) {
        this.redisL2 = new RedisHistorialCache(redisL2);
        this.respaldo = respaldo;
        this.l1 = Caffeine.newBuilder().maximumSize(1_000).recordStats().build();
    }

    @Override
    public Optional<HistorialCanonico> buscar(String pacienteId) {
        HistorialCanonico hitL1 = l1.getIfPresent(pacienteId);
        if (hitL1 != null) {
            return Optional.of(hitL1);
        }
        Optional<HistorialCanonico> historial = redisL2.buscar(pacienteId);
        if (respaldo != null) {
            historial = historial.or(() -> respaldo.buscar(pacienteId));
        }
        historial.ifPresent(dato -> l1.put(pacienteId, dato));
        return historial;
    }

    @Override
    public void guardar(HistorialCanonico h) {
        if (respaldo != null) {
            respaldo.guardar(h);
        }
        l1.put(h.pacienteId(), h);
        redisL2.guardar(h);
    }
}
