package com.petshop.Security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;


@Component
public class JwtService {

    private final SecretKey chave;
    private final long validadeMs;

    public JwtService(@Value("${jwt.secret}") String segredo,
                      @Value("${jwt.expiracao-horas}") long horas) {
        this.chave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(segredo));
        this.validadeMs = horas * 60 * 60 * 1000;
    }

    public String gerarToken(String login) {
        return Jwts.builder()
                .subject(login)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + validadeMs))
                .signWith(chave)
                .compact();
    }

    public String extrairLogin(String token) {
        return Jwts.parser().verifyWith(chave).build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
