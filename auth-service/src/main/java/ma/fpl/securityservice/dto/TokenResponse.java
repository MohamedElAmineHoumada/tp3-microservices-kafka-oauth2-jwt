package ma.fpl.securityservice.dto;

public record TokenResponse(String tokenType, String accessToken,
                            String refreshToken, long expiresIn) { }