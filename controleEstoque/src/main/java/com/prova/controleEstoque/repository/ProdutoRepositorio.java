package com.prova.controleEstoque.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.prova.controleEstoque.model.Produto;

public interface ProdutoRepositorio extends JpaRepository<Produto, Long> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByCategoriaIdCategoria(Long idCategoria);

    boolean existsByCategoriaIdCategoria(Long idCategoria);
}