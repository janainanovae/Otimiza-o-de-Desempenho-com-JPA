# Catálogo de produtos e categorias (Spring Data JPA)

Projeto de estudo com JPA/Hibernate: mapeamento `@ManyToOne`, consulta JPQL, carregamento LAZY,
paginação, ordenação e filtro por nome. Usa banco H2 em memória.

## Como executar

Requisitos: Java 17+ e Maven (ou uma IDE que importe projetos Maven).

```
mvn spring-boot:run
```

Ao iniciar, a classe `DemoRunner` cadastra os dados e imprime no console cada funcionalidade.

## Decisões

**LAZY em vez de EAGER (Produto -> Categoria):** o padrão do `@ManyToOne` é EAGER, que carrega a
categoria junto com todo produto, mesmo quando ela não é usada. Em listagens isso pode gerar uma
consulta extra por produto (problema das N+1 consultas). Com LAZY a categoria só é buscada quando
é usada; quando ela é necessária, usa-se `JOIN FETCH` ou `@EntityGraph` para trazê-la em uma única consulta.

**Sem `cascade`:** vários produtos compartilham a mesma categoria. Com `CascadeType.ALL`, excluir um
produto tentaria excluir a categoria, e atualizações também seriam propagadas. Por isso a categoria é
salva por conta própria (`CategoriaService`) e o produto apenas a referencia.
