package com.petshop.Controller;

import com.petshop.DAO.PetDAO;
import com.petshop.DAO.TutorDAO;
import com.petshop.Model.Especie;
import com.petshop.Model.Pet;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/pets")
@Tag(name = "Pets", description = "Cadastro de pets e vínculo com tutores (relação N-N)")
public class PetController {

    private final PetDAO petDAO;
    private final TutorDAO tutorDAO;

    public PetController(PetDAO petDAO, TutorDAO tutorDAO) {
        this.petDAO = petDAO;
        this.tutorDAO = tutorDAO;
    }

    @GetMapping
    @Operation(summary = "Listar todos os pets", description = "Select all. Rota pública.")
    @ApiResponse(responseCode = "200", description = "Lista de pets (pode ser vazia)")
    public List<Pet> listar() {
        return petDAO.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pet por id", description = "Select by id. Rota pública.")
    @ApiResponse(responseCode = "200", description = "Pet encontrado")
    @ApiResponse(responseCode = "400", description = "Id não numérico", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pet não encontrado", content = @Content)
    public Pet buscar(@Parameter(description = "Id do pet", example = "1") @PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Inserir pet", description = "Insert. Exige token de ADMIN. Nome, peso (> 0), idade (>= 0) e espécie são obrigatórios.")
    @ApiResponse(responseCode = "201", description = "Pet criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (campo vazio, peso/idade inválidos, espécie inexistente)", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão (não é ADMIN)", content = @Content)
    public Pet inserir(@Valid @RequestBody Pet pet) {
        pet.setId(null);
        return petDAO.inserir(pet);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Atualizar pet", description = "Update. Exige token de ADMIN. Envie o objeto completo; os vínculos com tutores são mantidos.")
    @ApiResponse(responseCode = "200", description = "Pet atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pet não encontrado", content = @Content)
    public Pet atualizar(@Parameter(description = "Id do pet", example = "1") @PathVariable("id") Long id,
                         @Valid @RequestBody Pet dados) {
        Pet pet = buscarOu404(id);
        pet.setNome(dados.getNome());
        pet.setPeso(dados.getPeso());
        pet.setIdade(dados.getIdade());
        pet.setEspecie(dados.getEspecie());
        return petDAO.atualizar(pet);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Remover pet", description = "Delete. Exige token de ADMIN. Os vínculos com tutores são apagados junto.")
    @ApiResponse(responseCode = "204", description = "Pet removido (sem corpo)")
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pet não encontrado", content = @Content)
    public void remover(@Parameter(description = "Id do pet", example = "1") @PathVariable("id") Long id) {
        buscarOu404(id);
        petDAO.remover(id);
    }

    @GetMapping("/especie/{especie}")
    @Operation(summary = "Buscar pets por espécie", description = "Select extra 1. Rota pública. Espécie em maiúsculas.")
    @ApiResponse(responseCode = "200", description = "Pets da espécie (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Espécie inexistente", content = @Content)
    public List<Pet> buscarPorEspecie(@Parameter(description = "Espécie", example = "CACHORRO")
                                      @PathVariable("especie") Especie especie) {
        return petDAO.buscarPorEspecie(especie);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar pets por nome", description = "Select extra 2. Rota pública. Procura por parte do nome, sem diferenciar maiúsculas.")
    @ApiResponse(responseCode = "200", description = "Pets encontrados (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Parâmetro 'nome' ausente", content = @Content)
    public List<Pet> buscarPorNome(@Parameter(description = "Parte do nome", example = "re")
                                   @RequestParam("nome") String nome) {
        return petDAO.buscarPorNome(nome);
    }

    @PostMapping("/{idPet}/tutores/{idTutor}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Vincular tutor ao pet", description = "Cria o vínculo N-N (linha na tabela pet_tutor). Exige token de ADMIN. Sem corpo.")
    @ApiResponse(responseCode = "200", description = "Vínculo criado; devolve o pet com os tutores")
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pet ou tutor não encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "O tutor já está vinculado a este pet", content = @Content)
    public Pet vincular(@Parameter(description = "Id do pet", example = "1") @PathVariable("idPet") Long idPet,
                        @Parameter(description = "Id do tutor", example = "1") @PathVariable("idTutor") Long idTutor) {
        Pet pet = buscarOu404(idPet);
        tutorDAO.buscarPorId(idTutor)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor " + idTutor + " não encontrado"));
        if (pet.getTutores().stream().anyMatch(t -> t.getId().equals(idTutor))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O tutor já está vinculado a este pet");
        }
        petDAO.vincular(idPet, idTutor);
        return buscarOu404(idPet);
    }

    @DeleteMapping("/{idPet}/tutores/{idTutor}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Desvincular tutor do pet", description = "Remove o vínculo N-N. Exige token de ADMIN.")
    @ApiResponse(responseCode = "200", description = "Vínculo removido; devolve o pet atualizado")
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pet não encontrado ou vínculo inexistente", content = @Content)
    public Pet desvincular(@Parameter(description = "Id do pet", example = "1") @PathVariable("idPet") Long idPet,
                           @Parameter(description = "Id do tutor", example = "1") @PathVariable("idTutor") Long idTutor) {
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