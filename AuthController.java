package com.petshop.Controller;

import com.petshop.DAO.UsuarioDAO;
import com.petshop.Model.Usuario;
import com.petshop.Security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Login e geração do token JWT")
public class AuthController {

    public record LoginRequest(
            @Schema(example = "admin") String login,
            @Schema(example = "admin123") String senha) {}

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UsuarioDAO usuarioDAO, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarioDAO = usuarioDAO;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Fazer login",
            description = "Confere login e senha e devolve um token JWT válido por 5 horas. "
                    + "Envie o token nas rotas protegidas no cabeçalho Authorization: Bearer <token>.")
    @ApiResponse(responseCode = "200", description = "Login realizado",
            content = @Content(examples = @ExampleObject(value = "{\"token\": \"eyJhbGciOiJIUzUxMiJ9...\"}")))
    @ApiResponse(responseCode = "401", description = "Login ou senha inválidos", content = @Content)
    public Map<String, String> login(@RequestBody LoginRequest dados) {
        Usuario usuario = usuarioDAO.buscarPorLogin(dados.login())
                .filter(u -> dados.senha() != null && encoder.matches(dados.senha(), u.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos"));

        return Map.of("token", jwtService.gerarToken(usuario.getLogin()));
    }
}