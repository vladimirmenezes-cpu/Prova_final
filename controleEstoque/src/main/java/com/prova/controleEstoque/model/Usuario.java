package com.prova.controleEstoque.model;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @NotBlank(message = "O nome é obrigatório!")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "O login é obrigatório!")
    @Size(max = 50, message = "O login deve ter no máximo 50 caracteres!")
    @Column(name = "login", nullable = false, unique = true, length = 50)
    private String login;

    @NotBlank(message = "A senha é obrigatória!")
    @Size (min =6, message = "A senha deve ter no mínimo 6 caracteres! ")
    @Column(name = "senha", nullable = false, length = 100)
    private String senha;

    @JsonIgnore
    @OneToMany(mappedBy = "usuario")
    private List<Produto> produtos;

    @JsonIgnore
    @OneToMany(mappedBy = "usuario")
    private List<Movimentacao> movimentacoes;

    public Usuario() {}

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    public void setProdutos(List<Produto> produtos) {
        this.produtos = produtos;
    }

    public List<Movimentacao> getMovimentacoes() {
        return movimentacoes;
    }

    public void setMovimentacoes(List<Movimentacao> movimentacoes) {
        this.movimentacoes = movimentacoes;
    }
}