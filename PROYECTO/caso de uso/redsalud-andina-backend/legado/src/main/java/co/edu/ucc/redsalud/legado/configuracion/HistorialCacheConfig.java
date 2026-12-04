package co.edu.ucc.redsalud.legado.configuracion;

import co.edu.ucc.redsalud.legado.cache.ReadModelCachePort;
import co.edu.ucc.redsalud.legado.cache.dosniveles.CacheTwoLevelAdapter;
import co.edu.ucc.redsalud.legado.persistencia.jpa.HistorialReadModelJpaAdapter;
import co.edu.ucc.redsalud.legado.persistencia.jpa.HistorialReadModelJpaRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class HistorialCacheConfig {

    @Bean
    @Profile("!postgres")
    public ReadModelCachePort readModelCachePort(ObjectProvider<StringRedisTemplate> redis) {
        return new CacheTwoLevelAdapter(redis.getIfAvailable());
    }

    @Bean
    @Profile("postgres")
    public ReadModelCachePort readModelPostgres(HistorialReadModelJpaRepository historiales,
            ObjectProvider<StringRedisTemplate> redis,
            @Value("${redsalud.legado.cache-ttl-segundos}") long ttlSegundos,
            @Value("${redsalud.legado.soap-uri:}") String soapUri) {
        var respaldo = new HistorialReadModelJpaAdapter(historiales, ttlSegundos, !soapUri.isBlank());
        return new CacheTwoLevelAdapter(redis.getIfAvailable(), respaldo);
    }
}
