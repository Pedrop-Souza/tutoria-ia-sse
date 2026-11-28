package br.uff.tutoria.gateway;

import br.uff.tutoria.gateway.auth.model.Usuario;
import br.uff.tutoria.gateway.auth.repository.UsuarioRepository;
import br.uff.tutoria.gateway.auth.util.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class GatewayApplication implements CommandLineRunner {

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UsuarioRepository usuarioRepository;

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        Usuario aluno1 = new Usuario(
            "Aluno 1",
            "aluno1@mail.com",
            passwordEncoder.encode("123"),
            Role.USER);
        usuarioRepository.save(aluno1);

        Usuario aluno2 = new Usuario(
            "Aluno 2",
            "aluno2@mail.com",
            passwordEncoder.encode("123"),
            Role.USER);
        usuarioRepository.save(aluno2);
    }
}
