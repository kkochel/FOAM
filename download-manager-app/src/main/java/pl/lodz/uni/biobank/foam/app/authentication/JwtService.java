package pl.lodz.uni.biobank.foam.app.authentication;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private static final String TOKEN_USE_CLAIM = "token_use";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    @Value("${application.jwt.secret-key}")
    private String applicationKey;
    @Value("${application.jwt.expiration}")
    private long jwtExpiration;
    @Value("${application.jwt.refresh-token.expiration}")
    private long refreshExpiration;

    private final String refreshTokenName = "refreshToken";
    private final String tokenName = "token";


    public AuthenticationResponse generateTokens(Authentication authenticate) {
        UserDetailsImpl user = (UserDetailsImpl) authenticate.getPrincipal();
        return new AuthenticationResponse(
                generateCookie(user.getUsername(), jwtExpiration, tokenName, ACCESS_TOKEN),
                generateCookie(user.getUsername(), refreshExpiration, refreshTokenName, REFRESH_TOKEN));
    }

    public AuthenticationResponse refreshToken(String refreshToken) {
        validateRefreshToken(refreshToken);
        String username = getUsername(refreshToken);
        return new AuthenticationResponse(
                generateCookie(username, jwtExpiration, tokenName, ACCESS_TOKEN),
                generateCookie(username, refreshExpiration, refreshTokenName, REFRESH_TOKEN));
    }

    /** Builds expired token/refreshToken cookies so the browser removes them on sign-out. */
    public AuthenticationResponse expireTokens() {
        return new AuthenticationResponse(expireCookie(tokenName), expireCookie(refreshTokenName));
    }

    public void validate(String token) {
        if (token == null) {
            throw new SecurityException();
        }

        try {
            Jwts.parser().verifyWith(key()).build().parse(token);
        } catch (JwtException e) {
            throw new RuntimeException(e);
        }
    }

    /** Validates signature/expiry and that the token is an access token (not a refresh token). */
    public void validateAccessToken(String token) {
        validate(token);
        requireTokenUse(token, ACCESS_TOKEN);
    }

    /** Validates signature/expiry and that the token is a refresh token (not an access token). */
    public void validateRefreshToken(String token) {
        validate(token);
        requireTokenUse(token, REFRESH_TOKEN);
    }

    public String getUsername(String token) {
        return Jwts.parser()
                .verifyWith(key()).build().parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    private void requireTokenUse(String token, String expectedUse) {
        String tokenUse = Jwts.parser()
                .verifyWith(key()).build().parseSignedClaims(token)
                .getPayload()
                .get(TOKEN_USE_CLAIM, String.class);
        if (!expectedUse.equals(tokenUse)) {
            throw new SecurityException("Unexpected token use: " + tokenUse);
        }
    }

    private Cookie generateCookie(String userName, long jwtExpiration, String name, String tokenUse) {
        Cookie cookie = new Cookie(name, generateToken(userName, jwtExpiration, tokenUse));
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        cookie.setMaxAge((int) (jwtExpiration / 1000));
        cookie.setPath("/");
        return cookie;
    }

    private Cookie expireCookie(String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        return cookie;
    }

    private String generateToken(String username, long jwtExpiration, String tokenUse) {
        return Jwts.builder()
                .subject(username)
                .claim(TOKEN_USE_CLAIM, tokenUse)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(key())
                .compact();
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(applicationKey));
    }

}
