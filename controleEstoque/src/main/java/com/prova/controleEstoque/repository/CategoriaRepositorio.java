package com.prova.controleEstoque.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.prova.controleEstoque.model.Categoria;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    List<Categoria> findByNomeContainingIgnoreCase(String nome);
}