package com.farmacia.servico;

import com.farmacia.dto.ClienteDTO;
import com.farmacia.modelo.Cliente;
import com.farmacia.repositorio.ClienteRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteServico {

    private final ClienteRepositorio clienteRepositorio;
    private final RegraDescontoServico regraDescontoServico;

    @Transactional
    public ClienteDTO cadastrar(ClienteDTO dto) {
        if (clienteRepositorio.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado: " + dto.cpf());
        }
        return paraDTO(clienteRepositorio.save(paraEntidade(dto)));
    }

    public ClienteDTO buscarPorId(Long id) {
        return paraDTO(buscarOuLancar(id));
    }

    public ClienteDTO buscarPorCpf(String cpf) {
        return clienteRepositorio.findByCpf(cpf)
                .map(this::paraDTO)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado para CPF: " + cpf));
    }

    public List<ClienteDTO> listarTodos() {
        return clienteRepositorio.findAll().stream().map(this::paraDTO).collect(Collectors.toList());
    }

    public BigDecimal calcularMelhorDesconto(Long idCliente, BigDecimal valorCompra, String idFarmacia) {
        Cliente cliente = buscarOuLancar(idCliente);

        BigDecimal descontoFidelidade = regraDescontoServico.calcularDescontoFidelidade(cliente, valorCompra, idFarmacia);
        BigDecimal descontoIdoso = BigDecimal.ZERO;

        if (cliente.isIdoso() && Boolean.TRUE.equals(cliente.getPossuiConvenio())) {
            descontoIdoso = regraDescontoServico.calcularDescontoIdosoConvenio(cliente, valorCompra);
        }

        BigDecimal melhorDesconto = descontoFidelidade.max(descontoIdoso);
        log.info("Cliente {}: fidelidade={}, idoso/convenio={}, aplicado={}",
                idCliente, descontoFidelidade, descontoIdoso, melhorDesconto);
        return melhorDesconto;
    }

    @Transactional
    public void registrarCompra(Long idCliente, BigDecimal valor) {
        Cliente cliente = buscarOuLancar(idCliente);
        cliente.setTotalCompras(cliente.getTotalCompras() + 1);
        cliente.setTotalGasto(cliente.getTotalGasto().add(valor));
        clienteRepositorio.save(cliente);
        log.info("Compra registrada para cliente {}. Total de compras: {}", idCliente, cliente.getTotalCompras());
    }

    private Cliente buscarOuLancar(Long id) {
        return clienteRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado: " + id));
    }

    private ClienteDTO paraDTO(Cliente c) {
        return new ClienteDTO(c.getId(), c.getNome(), c.getCpf(), c.getEmail(),
                c.getTelefone(), c.getDataNascimento(), c.isIdoso(),
                c.getPossuiConvenio(), c.getCodigoConvenio(),
                c.getTotalCompras(), c.getTotalGasto());
    }

    private Cliente paraEntidade(ClienteDTO dto) {
        return Cliente.builder()
                .nome(dto.nome())
                .cpf(dto.cpf())
                .email(dto.email())
                .telefone(dto.telefone())
                .dataNascimento(dto.dataNascimento())
                .possuiConvenio(dto.possuiConvenio())
                .codigoConvenio(dto.codigoConvenio())
                .build();
    }
}
