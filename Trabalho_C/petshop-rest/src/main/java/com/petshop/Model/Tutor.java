package com.petshop.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;


@Entity
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado pelo banco", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "o nome é obrigatório")
    @Schema(description = "Nome do tutor", example = "Ana Souza")
    private String nome;

    @NotBlank(message = "o telefone é obrigatório")
    @Column(unique = true)
    @Schema(description = "Telefone (único)", example = "47999991111")
    private String telefone;

    @NotBlank(message = "o endereço é obrigatório")
    @Schema(description = "Endereço", example = "Rua XV de Novembro, 100")
    private String endereco;

    @ManyToMany(mappedBy = "tutores", fetch = FetchType.EAGER)
    @JsonIgnoreProperties("tutores")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "Pets vinculados (relação N-N)", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<Pet> pets = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public Set<Pet> getPets() { return pets; }
    public void setPets(Set<Pet> pets) { this.pets = pets; }
}
