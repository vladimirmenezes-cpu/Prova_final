package com.prova.controleEstoque.controller;

import com.prova.controleEstoque.model.Movimentacao;
import com.prova.controleEstoque.service.MovimentacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {
    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @GetMapping
    public List<Movimentacao> listarHistorico() {
        return movimentacaoService.listarHistorico();
    }

    @PostMapping
    public ResponseEntity<?> registrar(@Valid @RequestBody Movimentacao movimentacao) {
        try {
            Movimentacao registrada = movimentacaoService.registrarMovimentacao(movimentacao);
            return ResponseEntity.status(HttpStatus.CREATED).body(registrada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}