package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Categoria;
import com.prova.controleEstoque.repository.CategoriaRepositorio;
import com.prova.controleEstoque.repository.ProdutoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepositorio categoriaRepositorio;
    private final ProdutoRepositorio produtoRepositorio;

    public CategoriaService(CategoriaRepositorio categoriaRepositorio,
                            ProdutoRepositorio produtoRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.produtoRepositorio = produtoRepositorio;
    }

    @Transactional
    public Categoria salvar(Categoria categoria) {
        return categoriaRepositorio.save(categoria);
    }

    public List<Categoria> listarTodas() {
        return categoriaRepositorio.findAll();
    }

    public List<Categoria> pesquisarPorNome(String nome) {
        return categoriaRepositorio.findByNomeContainingIgnoreCase(nome);
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);

        boolean possuiProdutos = produtoRepositorio.findAll().stream()
                .anyMatch(p -> p.getCategoria() != null
                        && categoria.getIdCategoria().equals(p.getCategoria().getIdCategoria()));

        if (possuiProdutos) {
            throw new IllegalStateException("Não é possível excluir a categoria pois existem produtos associados a ela.");
        }

        categoriaRepositorio.delete(categoria);
    }
}