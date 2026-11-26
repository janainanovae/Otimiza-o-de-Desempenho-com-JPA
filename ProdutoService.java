package com.exemplo.catalogo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    // Só estes campos podem ser usados na ordenação (evita ordenar por um nome de campo qualquer)
    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of("id", "nome", "preco");

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Produto save(Produto produto) {
        return repository.save(produto);
    }

    @Transactional
    public List<Produto> saveAll(List<Produto> produtos) {
        return repository.saveAll(produtos);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    // A categoria do produto devolvido é LAZY: ela não vem carregada
    @Transactional(readOnly = true)
    public Optional<Produto> findById(Long id) {
        return repository.findById(id);
    }

    // Versão que já devolve o produto com a categoria carregada
    @Transactional(readOnly = true)
    public Optional<Produto> findByIdComCategoria(Long id) {
        return repository.buscarPorIdComCategoria(id);
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorNome(String nome) {
        return repository.buscarPorNome(nome);
    }

    // Lista paginada, ordenada e filtrada por nome.
    // pagina começa em 0; direcao aceita "asc" ou "desc"; nome vazio traz todos os produtos.
    @Transactional(readOnly = true)
    public Page<Produto> listar(String nome, int pagina, int tamanho, String ordenarPor, String direcao) {
        String campo = CAMPOS_ORDENAVEIS.contains(ordenarPor) ? ordenarPor : "nome";
        Sort.Direction sentido = "desc".equalsIgnoreCase(direcao) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String filtro = (nome == null) ? "" : nome.trim();

        Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by(sentido, campo));
        return repository.buscarPorNomePaginado(filtro, pageable);
    }
}
