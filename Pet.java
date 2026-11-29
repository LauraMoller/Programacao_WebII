package com.petshop.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado pelo banco", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "o nome é obrigatório")
    @Schema(description = "Nome do pet", example = "Rex")
    private String nome;

    @NotNull(message = "o peso é obrigatório")
    @Positive(message = "o peso precisa ser maior que zero")
    @Schema(description = "Peso em kg", example = "12.5")
    private Double peso;

    @NotNull(message = "a idade é obrigatória")
    @PositiveOrZero(message = "a idade não pode ser negativa")
    @Schema(description = "Idade em anos", example = "3")
    private Integer idade;

    @NotNull(message = "a espécie é obrigatória")
    @Enumerated(EnumType.STRING)
    @Schema(description = "Espécie", example = "CACHORRO")
    private Especie especie;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "pet_tutor",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "tutor_id"))
    @JsonIgnoreProperties("pets")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) 
    @Schema(description = "Tutores vinculados (relação N-N)", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<Tutor> tutores = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }
    public Integer getIdade() { return idade; }
    public void setIdade(Integer idade) { this.idade = idade; }
    public Especie getEspecie() { return especie; }
    public void setEspecie(Especie especie) { this.especie = especie; }
    public Set<Tutor> getTutores() { return tutores; }
    public void setTutores(Set<Tutor> tutores) { this.tutores = tutores; }
}
