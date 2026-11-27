package br.uff.tutoria.gateway.service;

import br.uff.tutoria.gateway.model.Usuario;
import br.uff.tutoria.gateway.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// O Spring Security usa este service no login para buscar o usuário no banco
@RequiredArgsConstructor
@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Usuário " + username + " não encontrado."));
        return User.withUsername(usuario.getUsername())
            .password(usuario.getSenha())
            .roles("ALUNO")
            .build();
    }
}
