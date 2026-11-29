package com.petshop.Controller;

import com.petshop.DAO.PetDAO;
import com.petshop.DAO.TutorDAO;
import com.petshop.Model.Especie;
import com.petshop.Model.Pet;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetDAO petDAO;
    private final TutorDAO tutorDAO;

    public PetController(PetDAO petDAO, TutorDAO tutorDAO) {
        this.petDAO = petDAO;
        this.tutorDAO = tutorDAO;
    }

    /** select all */
    @GetMapping
    public List<Pet> listar() {
        return petDAO.listarTodos();
    }

    /** select by id */
    @GetMapping("/{id}")
    public Pet buscar(@PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    /** insert */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pet inserir(@Valid @RequestBody Pet pet) {
        pet.setId(null);
        return petDAO.inserir(pet);
    }

    /** update */
    @PutMapping("/{id}")
    public Pet atualizar(@PathVariable("id") Long id, @Valid @RequestBody Pet dados) {
        Pet pet = buscarOu404(id);
        pet.setNome(dados.getNome());
        pet.setPeso(dados.getPeso());
        pet.setIdade(dados.getIdade());
        pet.setEspecie(dados.getEspecie());
        return petDAO.atualizar(pet);
    }

    /** delete */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable("id") Long id) {
        buscarOu404(id);
        petDAO.remover(id);
    }

    /** select extra 1: por espécie (ex.: /pets/especie/CACHORRO) */
    @GetMapping("/especie/{especie}")
    public List<Pet> buscarPorEspecie(@PathVariable("especie") Especie especie) {
        return petDAO.buscarPorEspecie(especie);
    }

    /** select extra 2: por parte do nome (ex.: /pets/buscar?nome=re) */
    @GetMapping("/buscar")
    public List<Pet> buscarPorNome(@RequestParam("nome") String nome) {
        return petDAO.buscarPorNome(nome);
    }

    /** Vincula um tutor ao pet (relação N-N). */
    @PostMapping("/{idPet}/tutores/{idTutor}")
    public Pet vincular(@PathVariable("idPet") Long idPet, @PathVariable("idTutor") Long idTutor) {
        Pet pet = buscarOu404(idPet);
        tutorDAO.buscarPorId(idTutor)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor " + idTutor + " não encontrado"));
        if (pet.getTutores().stream().anyMatch(t -> t.getId().equals(idTutor))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O tutor já está vinculado a este pet");
        }
        petDAO.vincular(idPet, idTutor);
        return buscarOu404(idPet);
    }

    /** Remove o vínculo entre o pet e o tutor. */
    @DeleteMapping("/{idPet}/tutores/{idTutor}")
    public Pet desvincular(@PathVariable("idPet") Long idPet, @PathVariable("idTutor") Long idTutor) {
        Pet pet = buscarOu404(idPet);
        if (pet.getTutores().stream().noneMatch(t -> t.getId().equals(idTutor))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "O tutor não está vinculado a este pet");
        }
        petDAO.desvincular(idPet, idTutor);
        return buscarOu404(idPet);
    }

    private Pet buscarOu404(Long id) {
        return petDAO.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet " + id + " não encontrado"));
    }
}
