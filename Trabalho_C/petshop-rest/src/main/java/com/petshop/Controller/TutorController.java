package com.petshop.Controller;

import com.petshop.DAO.TutorDAO;
import com.petshop.Model.Tutor;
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
@RequestMapping("/tutores")
@Tag(name = "Tutores", description = "Cadastro de tutores (donos dos pets)")
public class TutorController {

    private final TutorDAO tutorDAO;

    public TutorController(TutorDAO tutorDAO) {
        this.tutorDAO = tutorDAO;
    }

    @GetMapping
    @Operation(summary = "Listar todos os tutores", description = "Select all. Rota pública.")
    @ApiResponse(responseCode = "200", description = "Lista de tutores (pode ser vazia)")
    public List<Tutor> listar() {
        return tutorDAO.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tutor por id", description = "Select by id. Rota pública.")
    @ApiResponse(responseCode = "200", description = "Tutor encontrado")
    @ApiResponse(responseCode = "400", description = "Id não numérico", content = @Content)
    @ApiResponse(responseCode = "404", description = "Tutor não encontrado", content = @Content)
    public Tutor buscar(@Parameter(description = "Id do tutor", example = "1") @PathVariable("id") Long id) {
        return buscarOu404(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Inserir tutor", description = "Insert. Exige token de ADMIN. Nome, telefone e endereço são obrigatórios; o telefone é único.")
    @ApiResponse(responseCode = "201", description = "Tutor criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (campo vazio)", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "409", description = "Já existe um tutor com esse telefone", content = @Content)
    public Tutor inserir(@Valid @RequestBody Tutor tutor) {
        validarTelefone(tutor.getTelefone(), null);
        tutor.setId(null);
        return tutorDAO.inserir(tutor);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Atualizar tutor", description = "Update. Exige token de ADMIN. Envie o objeto completo.")
    @ApiResponse(responseCode = "200", description = "Tutor atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Tutor não encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Telefone já pertence a outro tutor", content = @Content)
    public Tutor atualizar(@Parameter(description = "Id do tutor", example = "1") @PathVariable("id") Long id,
                           @Valid @RequestBody Tutor dados) {
        Tutor tutor = buscarOu404(id);
        validarTelefone(dados.getTelefone(), id);
        tutor.setNome(dados.getNome());
        tutor.setTelefone(dados.getTelefone());
        tutor.setEndereco(dados.getEndereco());
        return tutorDAO.atualizar(tutor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Remover tutor", description = "Delete. Exige token de ADMIN. Os vínculos com pets são desfeitos antes.")
    @ApiResponse(responseCode = "204", description = "Tutor removido (sem corpo)")
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content)
    @ApiResponse(responseCode = "404", description = "Tutor não encontrado", content = @Content)
    public void remover(@Parameter(description = "Id do tutor", example = "1") @PathVariable("id") Long id) {
        buscarOu404(id);
        tutorDAO.remover(id);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar tutores por nome", description = "Select extra 1. Rota pública. Procura por parte do nome.")
    @ApiResponse(responseCode = "200", description = "Tutores encontrados (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Parâmetro 'nome' ausente", content = @Content)
    public List<Tutor> buscarPorNome(@Parameter(description = "Parte do nome", example = "ana")
                                     @RequestParam("nome") String nome) {
        return tutorDAO.buscarPorNome(nome);
    }

    @GetMapping("/telefone/{telefone}")
    @Operation(summary = "Buscar tutor por telefone", description = "Select extra 2. Rota pública.")
    @ApiResponse(responseCode = "200", description = "Tutor encontrado")
    @ApiResponse(responseCode = "404", description = "Nenhum tutor com esse telefone", content = @Content)
    public Tutor buscarPorTelefone(@Parameter(description = "Telefone exato", example = "47999991111")
                                   @PathVariable("telefone") String telefone) {
        return tutorDAO.buscarPorTelefone(telefone)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum tutor com o telefone " + telefone));
    }

    private Tutor buscarOu404(Long id) {
        return tutorDAO.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor " + id + " não encontrado"));
    }

    private void validarTelefone(String telefone, Long idAtual) {
        tutorDAO.buscarPorTelefone(telefone)
                .filter(t -> !t.getId().equals(idAtual))
                .ifPresent(t -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tutor com o telefone " + telefone);
                });
    }
}