package com.farmacia.controlador;

import com.farmacia.dto.ProdutoDTO;
import com.farmacia.servico.ProdutoServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
public class ProdutoControlador {

    private final ProdutoServico produtoServico;

    @PostMapping
    public ResponseEntity<ProdutoDTO> cadastrar(@Valid @RequestBody ProdutoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoServico.cadastrar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoDTO dto) {
        return ResponseEntity.ok(produtoServico.atualizar(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(produtoServico.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<ProdutoDTO>> listarTodos() {
        return ResponseEntity.ok(produtoServico.listarTodos());
    }

    @GetMapping("/controlados")
    public ResponseEntity<List<ProdutoDTO>> listarControlados() {
        return ResponseEntity.ok(produtoServico.listarControlados());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProdutoDTO>> buscar(@RequestParam String q) {
        return ResponseEntity.ok(produtoServico.buscar(q));
    }

    @GetMapping("/estoque-baixo")
    public ResponseEntity<List<ProdutoDTO>> estoqueBaixo(@RequestParam(defaultValue = "10") Integer limite) {
        return ResponseEntity.ok(produtoServico.listarEstoqueBaixo(limite));
    }

    @PatchMapping("/{id}/baixar-estoque")
    public ResponseEntity<Void> baixarEstoque(@PathVariable Long id, @RequestParam Integer quantidade) {
        produtoServico.baixarEstoque(id, quantidade);
        return ResponseEntity.noContent().build();
    }
}
