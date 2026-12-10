package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Usuario;
import com.prova.controleEstoque.repository.UsuarioRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
@Service
public class UsuarioService {
    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        Optional<Usuario> existente = usuarioRepositorio.findByLogin(usuario.getLogin());

        if (existente.isPresent() && !existente.get().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este login.");
        }

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        try {
            return usuarioRepositorio.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este login.");
        }
    }

    public Usuario usuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Nenhum usuário autenticado encontrado.");
        }
        return buscarPorLogin(auth.getName());
    }

    public List<Usuario> listarTodos() {
        return usuarioRepositorio.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    public Usuario buscarPorLogin(String login) {
        return usuarioRepositorio.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }
}