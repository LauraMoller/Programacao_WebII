package com.petshop.Controller;

import com.petshop.DAO.UsuarioDAO;
import com.petshop.Model.Papel;
import com.petshop.Model.Usuario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioDAO usuarioDAO, PasswordEncoder encoder) {
        this.usuarioDAO = usuarioDAO;
        this.encoder = encoder;
    }

    /** select all */
    @GetMapping
    public List<Usuario> listar() {
        return usuarioDAO.listarTodos();
    }

    /** select by id */
    @GetMapping("/{id}")
    public Usuario buscar(@PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    /** insert */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario inserir(@Valid @RequestBody Usuario usuario) {
        validarLogin(usuario.getLogin(), null);
        usuario.setId(null);
        usuario.setSenha(encoder.encode(usuario.getSenha()));
        return usuarioDAO.inserir(usuario);
    }

    /** update */
    @PutMapping("/{id}")
    public Usuario atualizar(@PathVariable("id") Long id, @Valid @RequestBody Usuario dados) {
        Usuario usuario = buscarOu404(id);
        validarLogin(dados.getLogin(), id);
        usuario.setNome(dados.getNome());
        usuario.setLogin(dados.getLogin());
        usuario.setSenha(encoder.encode(dados.getSenha()));
        usuario.setPapel(dados.getPapel());
        return usuarioDAO.atualizar(usuario);
    }

    /** delete */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable("id") Long id) {
        buscarOu404(id);
        usuarioDAO.remover(id);
    }

    /** select extra 1: por papel (ex.: /usuarios/papel/CLIENTE) */
    @GetMapping("/papel/{papel}")
    public List<Usuario> buscarPorPapel(@PathVariable("papel") Papel papel) {
        return usuarioDAO.buscarPorPapel(papel);
    }

    /** select extra 2: por parte do nome (ex.: /usuarios/buscar?nome=adm) */
    @GetMapping("/buscar")
    public List<Usuario> buscarPorNome(@RequestParam("nome") String nome) {
        return usuarioDAO.buscarPorNome(nome);
    }

    private Usuario buscarOu404(Long id) {
        return usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário " + id + " não encontrado"));
    }

    /** O login é único: 409 se já pertencer a outro usuário. */
    private void validarLogin(String login, Long idAtual) {
        usuarioDAO.buscarPorLogin(login)
                .filter(u -> !u.getId().equals(idAtual))
                .ifPresent(u -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "O login " + login + " já está em uso");
                });
    }
}
