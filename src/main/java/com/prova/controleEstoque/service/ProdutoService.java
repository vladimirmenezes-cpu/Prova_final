package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Categoria;
import com.prova.controleEstoque.model.Movimentacao;
import com.prova.controleEstoque.model.Produto;
import com.prova.controleEstoque.model.TipoMovimentacao;
import com.prova.controleEstoque.repository.CategoriaRepositorio;
import com.prova.controleEstoque.repository.MovimentacaoRepositorio;
import com.prova.controleEstoque.repository.ProdutoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class ProdutoService {
    private final ProdutoRepositorio produtoRepositorio;
    private final MovimentacaoRepositorio movimentacaoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final UsuarioService usuarioService;

    public ProdutoService(ProdutoRepositorio produtoRepositorio,
        MovimentacaoRepositorio movimentacaoRepositorio,
        CategoriaRepositorio categoriaRepositorio,
        UsuarioService usuarioService) {
        this.produtoRepositorio = produtoRepositorio;
        this.movimentacaoRepositorio = movimentacaoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Produto cadastrar(Produto produto) {
        int inicial = produto.getQuantidade() == null ? 0 : produto.getQuantidade();
        produto.setIdProduto(null);
        produto.setCategoria(buscarCategoria(produto.getCategoria()));
        produto.setUsuario(usuarioService.usuarioLogado());
        Produto salvo = produtoRepositorio.save(produto);

        if (inicial > 0) { // o estoque inicial entra no histórico como uma ENTRADA
            Movimentacao m = new Movimentacao();
            m.setProduto(salvo);
            m.setUsuario(salvo.getUsuario());
            m.setTipo(TipoMovimentacao.ENTRADA);
            m.setQuantidade(inicial);
            m.setDataHora(LocalDateTime.now());
            movimentacaoRepositorio.save(m);
        }
        return salvo;
    }

    @Transactional
    public Produto alterar(Long id, Produto dados) {
        Produto produto = buscarPorId(id);
        produto.setNome(dados.getNome());
        produto.setPreco(dados.getPreco());
        produto.setCategoria(buscarCategoria(dados.getCategoria()));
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

        if (movimentacaoRepositorio.existsByProdutoIdProduto(id)) {
            throw new IllegalStateException("Não é possível excluir o produto pois existem movimentações vinculadas a ele.");
        }

        produtoRepositorio.delete(produto);
    }

    private Categoria buscarCategoria(Categoria c) {
        if (c == null || c.getIdCategoria() == null) {
            throw new IllegalArgumentException("Categoria inválida.");
        }
        return categoriaRepositorio.findById(c.getIdCategoria())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));
    }
}