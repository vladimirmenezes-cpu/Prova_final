package com.prova.controleEstoque.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.prova.controleEstoque.model.Produto;
import jakarta.persistence.LockModeType;
public interface ProdutoRepositorio extends JpaRepository<Produto, Long> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByCategoriaIdCategoria(Long idCategoria);

    boolean existsByCategoriaIdCategoria(Long idCategoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.idProduto = :id")
    Optional<Produto> buscarParaAtualizar(@Param("id") Long id);
}