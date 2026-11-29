package com.petshop.Controller;

import com.petshop.DAO.TutorDAO;
import com.petshop.Model.Tutor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/tutores")
public class TutorController {

    private final TutorDAO tutorDAO;

    public TutorController(TutorDAO tutorDAO) {
        this.tutorDAO = tutorDAO;
    }

    /** select all */
    @GetMapping
    public List<Tutor> listar() {
        return tutorDAO.listarTodos();
    }

    /** select by id */
    @GetMapping("/{id}")
    public Tutor buscar(@PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    /** insert */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tutor inserir(@Valid @RequestBody Tutor tutor) {
        validarTelefone(tutor.getTelefone(), null);
        tutor.setId(null);
        return tutorDAO.inserir(tutor);
    }

    /** update */
    @PutMapping("/{id}")
    public Tutor atualizar(@PathVariable("id") Long id, @Valid @RequestBody Tutor dados) {
        Tutor tutor = buscarOu404(id);
        validarTelefone(dados.getTelefone(), id);
        tutor.setNome(dados.getNome());
        tutor.setTelefone(dados.getTelefone());
        tutor.setEndereco(dados.getEndereco());
        return tutorDAO.atualizar(tutor);
    }

    /** delete */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable("id") Long id) {
        buscarOu404(id);
        tutorDAO.remover(id);
    }

    /** select extra 1: por parte do nome (ex.: /tutores/buscar?nome=ana) */
    @GetMapping("/buscar")
    public List<Tutor> buscarPorNome(@RequestParam("nome") String nome) {
        return tutorDAO.buscarPorNome(nome);
    }

    /** select extra 2: por telefone (ex.: /tutores/telefone/47999991111) */
    @GetMapping("/telefone/{telefone}")
    public Tutor buscarPorTelefone(@PathVariable("telefone") String telefone) {
        return tutorDAO.buscarPorTelefone(telefone)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum tutor com o telefone " + telefone));
    }

    private Tutor buscarOu404(Long id) {
        return tutorDAO.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor " + id + " não encontrado"));
    }

    /** O telefone é único: 409 se já pertencer a outro tutor. */
    private void validarTelefone(String telefone, Long idAtual) {
        tutorDAO.buscarPorTelefone(telefone)
                .filter(t -> !t.getId().equals(idAtual))
                .ifPresent(t -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tutor com o telefone " + telefone);
                });
    }
}
