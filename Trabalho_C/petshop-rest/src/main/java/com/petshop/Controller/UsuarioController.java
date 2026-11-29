package com.petshop.Controller;

import com.petshop.DAO.UsuarioDAO;
import com.petshop.Model.Papel;
import com.petshop.Model.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Gerenciamento dos usuários do sistema (somente ADMIN)")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
@ApiResponse(responseCode = "403", description = "Usuário sem permissão (não é ADMIN)", content = @Content)
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioDAO usuarioDAO, PasswordEncoder encoder) {
        this.usuarioDAO = usuarioDAO;
        this.encoder = encoder;
    }

    @GetMapping
    @Operation(summary = "Listar todos os usuários", description = "Select all. A senha nunca é devolvida.")
    @ApiResponse(responseCode = "200", description = "Lista de usuários")
    public List<Usuario> listar() {
        return usuarioDAO.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por id", description = "Select by id.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    public Usuario buscar(@Parameter(description = "Id do usuário", example = "1") @PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inserir usuário", description = "Insert. A senha é salva como hash BCrypt. Papel: ADMIN ou CLIENTE.")
    @ApiResponse(responseCode = "201", description = "Usuário criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (campo vazio ou papel inexistente)", content = @Content)
    @ApiResponse(responseCode = "409", description = "Login já está em uso", content = @Content)
    public Usuario inserir(@Valid @RequestBody Usuario usuario) {
        validarLogin(usuario.getLogin(), null);
        usuario.setId(null);
        usuario.setSenha(encoder.encode(usuario.getSenha()));
        return usuarioDAO.inserir(usuario);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Update. Envie o objeto completo, incluindo a senha.")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Login já pertence a outro usuário", content = @Content)
    public Usuario atualizar(@Parameter(description = "Id do usuário", example = "2") @PathVariable("id") Long id,
                             @Valid @RequestBody Usuario dados) {
        Usuario usuario = buscarOu404(id);
        validarLogin(dados.getLogin(), id);
        usuario.setNome(dados.getNome());
        usuario.setLogin(dados.getLogin());
        usuario.setSenha(encoder.encode(dados.getSenha()));
        usuario.setPapel(dados.getPapel());
        return usuarioDAO.atualizar(usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover usuário", description = "Delete.")
    @ApiResponse(responseCode = "204", description = "Usuário removido (sem corpo)")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    public void remover(@Parameter(description = "Id do usuário", example = "2") @PathVariable("id") Long id) {
        buscarOu404(id);
        usuarioDAO.remover(id);
    }

    @GetMapping("/papel/{papel}")
    @Operation(summary = "Buscar usuários por papel", description = "Select extra 1.")
    @ApiResponse(responseCode = "200", description = "Usuários do papel")
    @ApiResponse(responseCode = "400", description = "Papel inexistente", content = @Content)
    public List<Usuario> buscarPorPapel(@Parameter(description = "Papel", example = "CLIENTE")
                                        @PathVariable("papel") Papel papel) {
        return usuarioDAO.buscarPorPapel(papel);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar usuários por nome", description = "Select extra 2. Procura por parte do nome.")
    @ApiResponse(responseCode = "200", description = "Usuários encontrados")
    @ApiResponse(responseCode = "400", description = "Parâmetro 'nome' ausente", content = @Content)
    public List<Usuario> buscarPorNome(@Parameter(description = "Parte do nome", example = "adm")
                                       @RequestParam("nome") String nome) {
        return usuarioDAO.buscarPorNome(nome);
    }

    private Usuario buscarOu404(Long id) {
        return usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário " + id + " não encontrado"));
    }

    private void validarLogin(String login, Long idAtual) {
        usuarioDAO.buscarPorLogin(login)
                .filter(u -> !u.getId().equals(idAtual))
                .ifPresent(u -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "O login " + login + " já está em uso");
                });
    }
}