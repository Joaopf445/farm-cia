package com.farmacia.controlador;

import com.farmacia.dto.ClienteDTO;
import com.farmacia.servico.ClienteServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteControlador {

    private final ClienteServico clienteServico;

    @PostMapping
    public ResponseEntity<ClienteDTO> cadastrar(@Valid @RequestBody ClienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteServico.cadastrar(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteServico.buscarPorId(id));
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<ClienteDTO> buscarPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(clienteServico.buscarPorCpf(cpf));
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarTodos() {
        return ResponseEntity.ok(clienteServico.listarTodos());
    }

    @GetMapping("/{id}/desconto")
    public ResponseEntity<BigDecimal> calcularDesconto(
            @PathVariable Long id,
            @RequestParam BigDecimal valor,
            @RequestParam(defaultValue = "padrao") String idFarmacia) {
        return ResponseEntity.ok(clienteServico.calcularMelhorDesconto(id, valor, idFarmacia));
    }

    @PostMapping("/{id}/registrar-compra")
    public ResponseEntity<Void> registrarCompra(@PathVariable Long id, @RequestParam BigDecimal valor) {
        clienteServico.registrarCompra(id, valor);
        return ResponseEntity.noContent().build();
    }
}
