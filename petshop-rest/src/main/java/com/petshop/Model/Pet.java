package com.petshop.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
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
    private Long id;

    @NotBlank(message = "o nome é obrigatório")
    private String nome;

    @NotNull(message = "o peso é obrigatório")
    @Positive(message = "o peso precisa ser maior que zero")
    private Double peso;

    @NotNull(message = "a idade é obrigatória")
    @PositiveOrZero(message = "a idade não pode ser negativa")
    private Integer idade;

    @NotNull(message = "a espécie é obrigatória")
    @Enumerated(EnumType.STRING)
    private Especie especie;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "pet_tutor",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "tutor_id"))
    @JsonIgnoreProperties("pets")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) 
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
