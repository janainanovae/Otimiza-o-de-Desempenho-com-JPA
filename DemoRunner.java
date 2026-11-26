package com.exemplo.catalogo;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Executa automaticamente ao iniciar a aplicação e mostra no console o funcionamento de tudo
@Component
public class DemoRunner implements CommandLineRunner {

    private final CategoriaService categoriaService;
    private final ProdutoService produtoService;

    public DemoRunner(CategoriaService categoriaService, ProdutoService produtoService) {
        this.categoriaService = categoriaService;
        this.produtoService = produtoService;
    }

    @Override
    public void run(String... args) {
        // ---------- save e saveAll ----------
        Categoria eletronicos = categoriaService.save(new Categoria("Eletrônicos", "Computadores e acessórios"));
        List<Categoria> outras = categoriaService.saveAll(Arrays.asList(
                new Categoria("Livros", "Livros técnicos"),
                new Categoria("Casa", "Móveis e decoração")));
        Categoria livros = outras.get(0);
        Categoria casa = outras.get(1);

        produtoService.saveAll(Arrays.asList(
                produto("Notebook Gamer", "16 GB de RAM, SSD de 1 TB", "6500.00", eletronicos),
                produto("Notebook Office", "8 GB de RAM, SSD de 256 GB", "3200.00", eletronicos),
                produto("Mouse sem fio", "Sensor óptico, 1600 DPI", "89.90", eletronicos),
                produto("Teclado mecânico", "Switch azul, ABNT2", "299.90", eletronicos),
                produto("Monitor 24 polegadas", "Full HD, 75 Hz", "899.00", eletronicos),
                produto("Headset USB", "Com microfone", "159.90", eletronicos),
                produto("Livro de Java", "Fundamentos da linguagem", "119.90", livros),
                produto("Livro de SQL", "Consultas e modelagem", "89.00", livros),
                produto("Livro de Algoritmos", "Lógica de programação", "99.50", livros),
                produto("Cadeira de escritório", "Ergonômica", "750.00", casa),
                produto("Luminária de mesa", "LED", "69.90", casa),
                produto("Mesa de escritório", "120 x 60 cm", "1100.00", casa)));
        System.out.println("12 produtos e 3 categorias cadastrados.");

        // ---------- findById e a diferença entre LAZY e a busca com categoria ----------
        Long id = produtoService.buscarPorNome("Notebook Gamer").get(0).getId();

        System.out.println();
        System.out.println("===== findById e carregamento LAZY =====");
        Produto produto = produtoService.findById(id).orElseThrow();
        System.out.println("Produto encontrado: " + produto.getNome());
        System.out.println("Categoria já carregada? " + Hibernate.isInitialized(produto.getCategoria()));
        try {
            System.out.println(produto.getCategoria().getNome());
        } catch (LazyInitializationException e) {
            System.out.println("LAZY: acessar a categoria fora de uma transação gerou LazyInitializationException.");
        }

        Produto comCategoria = produtoService.findByIdComCategoria(id).orElseThrow();
        System.out.println("Com JOIN FETCH, a categoria vem junto: " + comCategoria.getCategoria().getNome());

        // ---------- consulta JPQL personalizada ----------
        System.out.println();
        System.out.println("===== JPQL: produtos com \"note\" no nome =====");
        for (Produto p : produtoService.buscarPorNome("note")) {
            System.out.println("  " + p.getNome() + " - R$ " + p.getPreco());
        }

        // ---------- paginação, ordenação e filtro ----------
        System.out.println();
        System.out.println("===== Paginação: 5 por página, por preço decrescente =====");
        for (int pagina = 0; pagina < 3; pagina++) {
            imprimirPagina("Página " + (pagina + 1), produtoService.listar("", pagina, 5, "preco", "desc"));
        }

        System.out.println();
        System.out.println("===== Filtro por nome (\"livro\"), ordenado por nome crescente =====");
        imprimirPagina("Resultado", produtoService.listar("livro", 0, 5, "nome", "asc"));

        // ---------- delete ----------
        System.out.println();
        System.out.println("===== delete =====");
        produtoService.delete(id);
        System.out.println("Produto " + id + " excluído. Ainda existe? " + produtoService.findById(id).isPresent());
    }

    private Produto produto(String nome, String descricao, String preco, Categoria categoria) {
        return new Produto(nome, descricao, new BigDecimal(preco), categoria);
    }

    private void imprimirPagina(String titulo, Page<Produto> pagina) {
        System.out.println(titulo + " (página " + (pagina.getNumber() + 1) + " de " + pagina.getTotalPages()
                + ", total de " + pagina.getTotalElements() + " produtos):");

        for (Produto p : pagina.getContent()) {
            // A categoria já veio carregada pelo @EntityGraph, então pode ser usada aqui
            System.out.println("  " + p.getNome() + " - R$ " + p.getPreco() + " [" + p.getCategoria().getNome() + "]");
        }
    }
}
