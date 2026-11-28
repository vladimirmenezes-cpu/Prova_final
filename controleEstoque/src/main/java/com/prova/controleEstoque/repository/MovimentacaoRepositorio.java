package com.prova.controleEstoque.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.prova.controleEstoque.model.Movimentacao;

public interface MovimentacaoRepositorio extends JpaRepository<Movimentacao, Long> {

    List<Movimentacao> findAllByOrderByDataHoraDesc();

    List<Movimentacao> findByProdutoIdProdutoOrderByDataHoraDesc(Long idProduto);

    boolean existsByProdutoIdProduto(Long idProduto);
}