package org.example.easydriver.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.easydriver.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    public String generateAccessToken(User user) {
        Map<String, Object> extraClaims = Map.of(
                "userId", user.getId(),
                "role", user.getRole().name()
        );
        return buildToken(extraClaims, user.getEmail(), jwtExpiration);
    }

    private String buildToken(Map<String, Object> extraClaims, String subject, long expiration) {
        long nowMillis = System.currentTimeMillis();
//        return jwt token Header.Payload.Signature
        return Jwts.builder()
//                Payload
//                {
//                "userId": 15,
//                "role": "DRIVER",
//                "sub": "younes@gmail.com",
//                "iat": 1796800000,
//                "exp": 1796803600
//                }
                .claims(extraClaims)
                .subject(subject)
//                1970 Unix Epoch
                .issuedAt(new Date(nowMillis)) // iat: current time create token standard NumericDate
                .expiration(new Date(nowMillis + expiration))
//                 Header
                .signWith(getSignInKey(), Jwts.SIG.HS256)
                .compact(); // create jwt token
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

//     return any claim from payload
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser() // JwtParserBuilder : temporary object
                .verifyWith(getSignInKey()) // verifier token with SecretKey
                .build()
                .parseSignedClaims(token)   // ExpiredJwtException, SignatureException
                .getPayload();              // return JSON :  Payload (sub, iat, exp)
    }

    private SecretKey getSignInKey() {
//        [] 256 bits in 32 character but byte = 8 bits
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes); // if keyBytes < 32 byte (256 bits) throw WeakKeyException
    }
}
