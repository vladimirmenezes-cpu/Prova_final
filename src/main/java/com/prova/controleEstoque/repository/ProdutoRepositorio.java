package com.prova.controleEstoque.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.prova.controleEstoque.model.Produto;

public interface ProdutoRepositorio extends JpaRepository<Produto, Long> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByCategoriaIdCategoria(Long idCategoria);

    boolean existsByCategoriaIdCategoria(Long idCategoria);

    @Query(value = "select * from produtos where id_produto = :id for update", nativeQuery = true)
    Optional<Produto> buscarParaAtualizar(@Param("id") Long id);
}
