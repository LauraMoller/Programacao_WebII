package com.petshop.Controller;

import com.petshop.DAO.UsuarioDAO;
import com.petshop.Model.Usuario;
import com.petshop.Security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record LoginRequest(String login, String senha) {}

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UsuarioDAO usuarioDAO, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarioDAO = usuarioDAO;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest dados) {
        Usuario usuario = usuarioDAO.buscarPorLogin(dados.login())
                .filter(u -> dados.senha() != null && encoder.matches(dados.senha(), u.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos"));

        return Map.of("token", jwtService.gerarToken(usuario.getLogin()));
    }
}
