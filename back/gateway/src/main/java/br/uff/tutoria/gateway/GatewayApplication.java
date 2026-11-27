package br.uff.tutoria.gateway;

import br.uff.tutoria.gateway.model.Usuario;
import br.uff.tutoria.gateway.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GatewayApplication implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        Usuario usuario = new Usuario("aluno1", "123");
        usuarioRepository.save(usuario);

        usuario = new Usuario("aluno2", "123");
        usuarioRepository.save(usuario);

    }
}
