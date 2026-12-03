package com.prova.controleEstoque.service;

import com.prova.controleEstoque.model.Usuario;
import com.prova.controleEstoque.repository.UsuarioRepositorio;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        Optional<Usuario> existente = usuarioRepositorio.findByLogin(usuario.getLogin());

        if (existente.isPresent() && !existente.get().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este login.");
        }

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return usuarioRepositorio.save(usuario);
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