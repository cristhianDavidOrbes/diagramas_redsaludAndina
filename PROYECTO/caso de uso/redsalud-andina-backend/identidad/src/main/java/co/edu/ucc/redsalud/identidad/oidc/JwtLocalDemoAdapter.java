package co.edu.ucc.redsalud.identidad.oidc;

import co.edu.ucc.redsalud.identidad.credenciales.EmisorTokenPort;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

@Component
public class JwtLocalDemoAdapter implements EmisorTokenPort {

    private static final String EMISOR = "https://auth.redsaludandina.local/realms/teleconsulta";

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public JwtLocalDemoAdapter() {
        KeyPair kp = ClaveJwtLocal.generar();
        RSAKey jwk = new RSAKey.Builder((RSAPublicKey) kp.getPublic())
                .privateKey((RSAPrivateKey) kp.getPrivate())
                .keyID("redsalud-demo-rs256")
                .build();
        this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) kp.getPublic()).build();
        jwtDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(EMISOR));
        this.decoder = jwtDecoder;
    }

    @Override
    public String firmarJwt(String usuarioId) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(usuarioId)
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(1800))
                .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public JwtDecoder decoder() { return decoder; }

}
