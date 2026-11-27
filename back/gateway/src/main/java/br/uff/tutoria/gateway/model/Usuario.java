package br.uff.tutoria.gateway.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String senha;  // armazenada criptografada (BCrypt)

    public Usuario(String username, String senha) {
        this.username = username;
        this.senha = senha;
    }
}
