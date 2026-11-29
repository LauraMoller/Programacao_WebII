package com.petshop.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;


@Entity
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "o nome é obrigatório")
    private String nome;

    @NotBlank(message = "o telefone é obrigatório")
    @Column(unique = true)
    private String telefone;

    @NotBlank(message = "o endereço é obrigatório")
    private String endereco;

    @ManyToMany(mappedBy = "tutores", fetch = FetchType.EAGER)
    @JsonIgnoreProperties("tutores")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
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
