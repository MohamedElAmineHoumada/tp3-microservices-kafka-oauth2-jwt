package ma.fpl.securityservice.service;

import ma.fpl.securityservice.config.JwtKeyConfig;
import ma.fpl.securityservice.dto.TokenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TokenService {

    private static final Duration ACCESS_TTL = Duration.ofMinutes(15);
    private static final Duration REFRESH_TTL = Duration.ofDays(7);

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final UserDetailsService users;

    public TokenService(JwtEncoder encoder, JwtDecoder decoder, UserDetailsService users) {
        this.encoder = encoder;
        this.decoder = decoder;
        this.users = users;
    }

    public TokenResponse generate(UserDetails user) {
        String access = sign(user, "access", ACCESS_TTL);
        String refresh = sign(user, "refresh", REFRESH_TTL);
        return new TokenResponse("Bearer", access, refresh, ACCESS_TTL.toSeconds());
    }

    public TokenResponse refresh(String refreshToken) {
        Jwt jwt;
        try {
            jwt = decoder.decode(refreshToken);
        } catch (JwtException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Refresh token invalide ou expire", ex);
        }
        if (!"refresh".equals(jwt.getClaimAsString("type"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Un refresh token est requis");
        }
        try {
            return generate(users.loadUserByUsername(jwt.getSubject()));
        } catch (UsernameNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur inconnu", ex);
        }
    }

    private String sign(UserDetails user, String type, Duration validity) {
        Instant now = Instant.now();
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replaceFirst("^ROLE_", ""))
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtKeyConfig.ISSUER)
                .subject(user.getUsername())
                .audience(List.of("faculte-api"))
                .issuedAt(now)
                .expiresAt(now.plus(validity))
                .id(UUID.randomUUID().toString())
                .claim("roles", roles)
                .claim("type", type)
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .type("JWT")
                .keyId(JwtKeyConfig.KEY_ID)
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}