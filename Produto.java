package com.exemplo.catalogo;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    // BigDecimal é o tipo adequado para dinheiro (evita erros de arredondamento do double)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    // Muitos produtos pertencem a uma categoria.
    //
    // LAZY: a categoria só é buscada no banco quando alguém realmente usa produto.getCategoria().
    // (O padrão do @ManyToOne é EAGER, que busca a categoria junto com TODO produto carregado,
    // mesmo quando ela não é necessária, e pode gerar o problema das "N+1 consultas".)
    //
    // Sem cascade: vários produtos compartilham a mesma categoria, então apagar ou
    // alterar um produto não deve apagar nem alterar a categoria (cascade ALL faria isso).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Construtor vazio exigido pelo JPA
    protected Produto() {
    }

    public Produto(String nome, String descricao, BigDecimal preco, Categoria categoria) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
