package cl.hikeshop.service;

import cl.hikeshop.dto.SesionResponse;
import cl.hikeshop.model.Usuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

// Genera y verifica los tokens JWT (firmados con HS256 y la clave JWT_SECRET)
@Service
public class TokenService {

    public static final String ACCESO = "acceso";
    public static final String REFRESH = "refresh";
    private static final String EMISOR = "hikeshop";
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    private final SecretKey clave;
    private final JwtEncoder encoder;
    private final JwtDecoder decoderRefresh;
    private final Duration duracionAcceso;
    private final Duration duracionRefresh;

    public TokenService(@Value("${jwt.secret}") String secreto,
                        @Value("${jwt.minutos-acceso}") long minutosAcceso,
                        @Value("${jwt.dias-refresh}") long diasRefresh) {
        this.clave = new SecretKeySpec(bytesDeClave(secreto), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        this.decoderRefresh = decoder(REFRESH);
        this.duracionAcceso = Duration.ofMinutes(minutosAcceso);
        this.duracionRefresh = Duration.ofDays(diasRefresh);
    }

    private static byte[] bytesDeClave(String secreto) {
        if (secreto == null || secreto.isBlank()) {
            log.warn("JWT_SECRET no esta definido: se usa una clave temporal y las sesiones se cierran al reiniciar.");
            byte[] aleatoria = new byte[32];
            new SecureRandom().nextBytes(aleatoria);
            return aleatoria;
        }
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres.");
        }
        return bytes;
    }

    public SesionResponse crearSesion(Usuario usuario) {
        return new SesionResponse(
                crear(usuario, ACCESO, duracionAcceso),
                crear(usuario, REFRESH, duracionRefresh),
                usuario);
    }

    private String crear(Usuario usuario, String tipo, Duration duracion) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))
                .claim("rol", usuario.getRol().name())
                .claim("tipo", tipo)
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }

    // Verifica firma, emisor y expiracion, y que el token sea del tipo esperado:
    // asi un refreshToken no sirve para llamar a la API y un accessToken no sirve para renovar
    public JwtDecoder decoder(String tipoEsperado) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> mismoTipo = jwt -> tipoEsperado.equals(jwt.getClaimAsString("tipo"))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Tipo de token incorrecto", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(EMISOR), mismoTipo));
        return decoder;
    }

    public Jwt leerRefresh(String token) {
        return decoderRefresh.decode(token);
    }
}
