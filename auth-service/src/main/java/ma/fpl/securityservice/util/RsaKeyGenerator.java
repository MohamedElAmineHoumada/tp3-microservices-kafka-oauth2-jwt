package ma.fpl.securityservice.util;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class RsaKeyGenerator {

    public static void main(String[] args) throws Exception {
        Path keysDir = Paths.get("keys");
        Path privateKeyPath = keysDir.resolve("private.pem");
        Path publicKeyPath = keysDir.resolve("public.pem");

        if (Files.exists(privateKeyPath) && Files.exists(publicKeyPath)) {
            System.out.println("Les clés RSA existent déjà dans : " + keysDir.toAbsolutePath());
            return;
        }

        Files.createDirectories(keysDir);

        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        String privatePem = "-----BEGIN PRIVATE KEY-----\n"
                + wrapBase64(Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()))
                + "-----END PRIVATE KEY-----\n";

        String publicPem = "-----BEGIN PUBLIC KEY-----\n"
                + wrapBase64(Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()))
                + "-----END PUBLIC KEY-----\n";

        Files.writeString(privateKeyPath, privatePem, StandardCharsets.UTF_8);
        Files.writeString(publicKeyPath, publicPem, StandardCharsets.UTF_8);

        System.out.println("Clés RSA générées avec succès dans : " + keysDir.toAbsolutePath());
    }

    private static String wrapBase64(String base64) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < base64.length(); i += 64) {
            sb.append(base64, i, Math.min(i + 64, base64.length())).append("\n");
        }
        return sb.toString();
    }
}