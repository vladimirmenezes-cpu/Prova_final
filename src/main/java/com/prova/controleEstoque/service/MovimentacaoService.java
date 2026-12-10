package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Movimentacao;
import com.prova.controleEstoque.model.Produto;
import com.prova.controleEstoque.model.TipoMovimentacao;
import com.prova.controleEstoque.repository.MovimentacaoRepositorio;
import com.prova.controleEstoque.repository.ProdutoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class MovimentacaoService {
    private final MovimentacaoRepositorio movimentacaoRepositorio;
    private final ProdutoRepositorio produtoRepositorio;
    private final UsuarioService usuarioService;

    public MovimentacaoService(MovimentacaoRepositorio movimentacaoRepositorio,
        ProdutoRepositorio produtoRepositorio,
        UsuarioService usuarioService) {
        this.movimentacaoRepositorio = movimentacaoRepositorio;
        this.produtoRepositorio = produtoRepositorio;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Movimentacao registrarMovimentacao(Movimentacao movimentacao) {
        if (movimentacao.getQuantidade() == null || movimentacao.getQuantidade() <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }

        if (movimentacao.getProduto() == null || movimentacao.getProduto().getIdProduto() == null) {
            throw new IllegalArgumentException("Produto inválido para movimentação.");
        }

        Produto produto = produtoRepositorio.buscarParaAtualizar(movimentacao.getProduto().getIdProduto())
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));

        int estoqueAtual = produto.getQuantidade() != null ? produto.getQuantidade() : 0;
        int qtdMovimentada = movimentacao.getQuantidade();

        if (movimentacao.getTipo() == TipoMovimentacao.ENTRADA) {
            produto.setQuantidade(estoqueAtual + qtdMovimentada);
        } else if (movimentacao.getTipo() == TipoMovimentacao.SAIDA) {
            if (qtdMovimentada > estoqueAtual) {
                throw new IllegalArgumentException("Estoque insuficiente para realizar a saída. Disponível: " + estoqueAtual);
            }
            produto.setQuantidade(estoqueAtual - qtdMovimentada);
        } else {
            throw new IllegalArgumentException("Tipo de movimentação inválido.");
        }

        movimentacao.setIdMovimentacao(null);
        movimentacao.setUsuario(usuarioService.usuarioLogado());
        movimentacao.setProduto(produto);
        movimentacao.setDataHora(LocalDateTime.now());

        produtoRepositorio.save(produto);
        return movimentacaoRepositorio.save(movimentacao);
    }

    public List<Movimentacao> listarHistorico() {
        return movimentacaoRepositorio.findAllByOrderByDataHoraDesc();
    }
}