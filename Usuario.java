package com.petshop.Model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado pelo banco", accessMode = Schema.AccessMode.READ_ONLY, example = "2")
    private Long id;

    @NotBlank(message = "o nome é obrigatório")
    @Schema(description = "Nome do usuário", example = "Maria Cliente")
    private String nome;

    @NotBlank(message = "o login é obrigatório")
    @Column(unique = true)
    @Schema(description = "Login (único)", example = "maria")
    private String login;

    @NotBlank(message = "a senha é obrigatória")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "Senha (só na entrada; salva como hash BCrypt e nunca devolvida)", accessMode = Schema.AccessMode.WRITE_ONLY, example = "123456")
    private String senha;

    @NotNull(message = "o papel é obrigatório (ADMIN ou CLIENTE)")
    @Schema(description = "Papel do usuário", example = "CLIENTE")
    @Enumerated(EnumType.STRING)
    private Papel papel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Papel getPapel() { return papel; }
    public void setPapel(Papel papel) { this.papel = papel; }
}
