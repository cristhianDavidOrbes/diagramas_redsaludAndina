package co.edu.ucc.redsalud.identidad.oidc;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

public class TraductorJwtOidc {

    public String usuarioId(Jwt jwt) {
        return jwt.getSubject();
    }

    public String usuarioId(JwtDecoder decoder, String token) {
        try {
            return usuarioId(decoder.decode(token));
        } catch (JwtException ex) {
            return null;
        }
    }
}
