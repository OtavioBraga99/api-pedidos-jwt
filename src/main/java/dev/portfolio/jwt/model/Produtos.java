package dev.portfolio.jwt.model;

import dev.portfolio.jwt.dto.produtos.ProdutosRequestDTO;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
public class Produtos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private BigDecimal preco;

    private Integer quantidade;

    private String imagemUrl;

    public Produtos() {
    }

    public Produtos(ProdutosRequestDTO dto) {
        this.nome = dto.nome();
        this.preco = dto.preco();
        this.quantidade = dto.quantidade();
        this.imagemUrl = dto.imagemUrl();
    }

    public void abaixarEstoque(Integer quantidadePedido) {
        if (quantidadePedido > this.quantidade) {
            throw new IllegalArgumentException("Estoque insuficiente para: " + this.nome);
        }
        this.quantidade -= quantidadePedido;
    }

    public void reporEstoque(Integer quantidadePedido) {
        this.quantidade += quantidadePedido;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade){
        this.quantidade = quantidade;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }
}
