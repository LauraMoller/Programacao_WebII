package com.petshop;

import com.petshop.DAO.UsuarioDAO;
import com.petshop.Model.Papel;
import com.petshop.Model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PetshopRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetshopRestApplication.class, args);
    }

    @Bean
    CommandLineRunner criarAdmin(UsuarioDAO usuarioDAO, PasswordEncoder encoder,
                                 @Value("${app.admin.login}") String login,
                                 @Value("${app.admin.senha}") String senha) {
        return args -> {
            if (usuarioDAO.buscarPorLogin(login).isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador");
                admin.setLogin(login);
                admin.setSenha(encoder.encode(senha));
                admin.setPapel(Papel.ADMIN);
                usuarioDAO.inserir(admin);
                System.out.println("Usuário administrador criado: login '" + login + "'");
            }
        };
    }
}
