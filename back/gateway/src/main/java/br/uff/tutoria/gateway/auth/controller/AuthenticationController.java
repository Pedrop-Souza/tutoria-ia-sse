package br.uff.tutoria.gateway.auth.controller;

import br.uff.tutoria.gateway.auth.model.Usuario;
import br.uff.tutoria.gateway.auth.repository.UsuarioRepository;
import br.uff.tutoria.gateway.auth.service.JwtService;
import br.uff.tutoria.gateway.auth.util.TokenResponse;
import br.uff.tutoria.gateway.auth.util.UsuarioLogin;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("autenticacao")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    // POST /autenticacao/login: valida email e senha e devolve o token JWT com os dados do usuário.
    @PostMapping("login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody UsuarioLogin usuarioLogin,
                                               HttpServletResponse response) {

        // Lança AuthenticationException se a senha estiver errada, o que resulta em 401.
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(usuarioLogin.getEmail(), usuarioLogin.getSenha()));

        Usuario usuario = usuarioRepository.findByEmail(usuarioLogin.getEmail()).orElseThrow();

        String accessToken = jwtService.generateAccessToken(usuario);

        return new ResponseEntity<>(new TokenResponse(
            accessToken, usuario.getId(), usuario.getNome(), usuario.getRole().name()), HttpStatus.OK);
    }
}
