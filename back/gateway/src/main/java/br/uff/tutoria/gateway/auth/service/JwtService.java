package br.uff.tutoria.gateway.auth.service;

import br.uff.tutoria.gateway.auth.model.Usuario;
import br.uff.tutoria.gateway.auth.util.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    // A chave vem de CHAVE_SECRETA (back/gateway/.env, fora do git). Precisa ter pelo menos 32 caracteres.
    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${jwt.security.accessTokenExpiration}")
    private String accessTokenExpiration;

    // Gera um token de acesso para o usuário, com validade em segundos definida em application.properties.
    public String generateAccessToken(Usuario usuario) {
        final long tokenExpiration = Long.parseLong(accessTokenExpiration);
        return generateToken(usuario, tokenExpiration);
    }

    // Monta e assina o JWT com id (subject), nome e role do usuário.
    private String generateToken(Usuario usuario, long tokenExpiration) {
        return Jwts.builder()
            .subject(usuario.getId().toString())
            .claim("name", usuario.getNome())
            // Claims extras aumentam o tamanho do token, que vai em toda requisição.
            .claim("role", usuario.getRole())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + tokenExpiration * 1000))
            .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
            .compact();
    }

    // Retorna true se a assinatura for válida e o token não estiver expirado.
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaims(token);
            boolean valido = claims.getExpiration().after(new Date());
            return valido;
        }
        catch(JwtException e) {
            return false;
        }
    }

    // Verifica a assinatura e devolve o payload do token. Lança JwtException se o token for inválido.
    public Claims getClaims(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
            .build()
            .parseSignedClaims(token)
            .getPayload();
        return claims;
    }

    // Lê o id do usuário, que fica no subject do token.
    public Long getUserIdFromToken(String token) {
        return Long.valueOf(getClaims(token).getSubject());
    }

    // Lê o role do usuário a partir do claim "role" do token.
    public Role getRoleFromToken(String token) {
        return Role.valueOf(getClaims(token).get("role", String.class));
    }
}
