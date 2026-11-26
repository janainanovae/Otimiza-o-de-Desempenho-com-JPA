package com.exemplo.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Consulta JPQL personalizada: produtos cujo nome contém o texto (sem diferenciar maiúsculas de minúsculas)
    @Query("SELECT p FROM Produto p WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Produto> buscarPorNome(@Param("nome") String nome);

    // Paginação + ordenação + filtro por nome. A página, o tamanho e a ordenação vêm no Pageable.
    // O @EntityGraph traz a categoria junto, em uma única consulta, para quem for exibir a categoria
    // de cada produto da página (evita as N+1 consultas que o LAZY causaria nesse caso).
    @EntityGraph(attributePaths = "categoria")
    @Query("SELECT p FROM Produto p WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    Page<Produto> buscarPorNomePaginado(@Param("nome") String nome, Pageable pageable);

    // Busca um produto já com a categoria carregada (JOIN FETCH), quando precisamos dela
    @Query("SELECT p FROM Produto p JOIN FETCH p.categoria WHERE p.id = :id")
    Optional<Produto> buscarPorIdComCategoria(@Param("id") Long id);
}
