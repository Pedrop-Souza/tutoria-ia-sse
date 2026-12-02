package br.uff.tutoria.gateway.auth.filter;

import br.uff.tutoria.gateway.auth.service.JwtService;
import br.uff.tutoria.gateway.auth.util.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@AllArgsConstructor
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    // Executado em toda requisição: lê o token do header Authorization e, se for válido, autentica o usuário.
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
        throws ServletException, IOException {

        var authHeader = request.getHeader("Authorization");

        // Sem token, segue sem autenticação. A regra de acesso é aplicada depois, em SecurityConfig.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        var token = authHeader.replace("Bearer ", "");
        if (!jwtService.validateToken(token)) {
            // Token inválido: não autentica. O Spring Security responde 401 se a rota exigir login.
            filterChain.doFilter(request, response);
            return;
        }

        long id_usuario = jwtService.getUserIdFromToken(token);
        Role role = jwtService.getRoleFromToken(token);

        var authenticationToken = new UsernamePasswordAuthenticationToken(
            id_usuario,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_" + role)));

        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // Os controllers recebem o id com @AuthenticationPrincipal Long idUsuario.
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);
    }
}
