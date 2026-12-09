package com.prova.controleEstoque.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.prova.controleEstoque.model.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);
}