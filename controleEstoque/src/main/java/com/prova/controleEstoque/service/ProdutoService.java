package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Produto;
import com.prova.controleEstoque.model.Usuario;
import com.prova.controleEstoque.repository.MovimentacaoRepositorio;
import com.prova.controleEstoque.repository.ProdutoRepositorio;
import com.prova.controleEstoque.repository.UsuarioRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepositorio produtoRepositorio;
    private final MovimentacaoRepositorio movimentacaoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ProdutoService(ProdutoRepositorio produtoRepositorio,
                          MovimentacaoRepositorio movimentacaoRepositorio,
                          UsuarioRepositorio usuarioRepositorio) {
        this.produtoRepositorio = produtoRepositorio;
        this.movimentacaoRepositorio = movimentacaoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Transactional
    public Produto salvar(Produto produto) {
        if (produto.getUsuario() == null) {
            produto.setUsuario(obterUsuarioAutenticado());
        }
        if (produto.getQuantidade() == null) {
            produto.setQuantidade(0);
        }
        return produtoRepositorio.save(produto);
    }

    public List<Produto> listarTodos() {
        return produtoRepositorio.findAll();
    }

    public List<Produto> pesquisarPorNome(String nome) {
        return produtoRepositorio.findByNomeContainingIgnoreCase(nome);
    }

    public Produto buscarPorId(Long id) {
        return produtoRepositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarPorId(id);

        boolean possuiMovimentacoes = movimentacaoRepositorio.findAll().stream()
                .anyMatch(m -> m.getProduto() != null
                        && produto.getIdProduto().equals(m.getProduto().getIdProduto()));

        if (possuiMovimentacoes) {
            throw new IllegalStateException("Não é possível excluir o produto pois existem movimentações vinculadas a ele.");
        }

        produtoRepositorio.delete(produto);
    }

    private Usuario obterUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Nenhum usuário autenticado encontrado.");
        }
        return usuarioRepositorio.findByLogin(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuário autenticado não encontrado no banco."));
    }
}