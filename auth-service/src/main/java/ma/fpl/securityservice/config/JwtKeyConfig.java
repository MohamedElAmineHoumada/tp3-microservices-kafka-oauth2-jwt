package ma.fpl.securityservice.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtKeyConfig {

    public static final String ISSUER = "http://localhost:9000";
    public static final String KEY_ID = "faculte-key-1";

    @Bean
    RSAKey rsaKey(@Value("${jwt.keys-dir:keys}") String keysDir) throws Exception {
        Path dir = Path.of(keysDir);
        if (!Files.exists(dir.resolve("private.pem"))) {
            throw new IllegalStateException("Cles RSA introuvables dans "
                    + dir.toAbsolutePath() + " : executer RsaKeyGenerator ou corriger le Working directory");
        }
        KeyFactory factory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) factory.generatePrivate(
                new PKCS8EncodedKeySpec(readPem(dir.resolve("private.pem"))));
        RSAPublicKey publicKey = (RSAPublicKey) factory.generatePublic(
                new X509EncodedKeySpec(readPem(dir.resolve("public.pem"))));
        return new RSAKey.Builder(publicKey).privateKey(privateKey).keyID(KEY_ID).build();
    }

    private static byte[] readPem(Path file) throws Exception {
        String base64 = Files.readString(file)
                .replaceAll("-----[^-]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }

    @Bean
    JwtEncoder jwtEncoder(RSAKey rsaKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    @Bean
    JwtDecoder jwtDecoder(RSAKey rsaKey) throws Exception {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(rsaKey.toRSAPublicKey()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
}