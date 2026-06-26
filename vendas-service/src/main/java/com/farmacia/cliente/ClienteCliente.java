package com.farmacia.cliente;

import com.farmacia.dto.ClienteDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteCliente {

    private final WebClient.Builder webClientBuilder;

    @Value("${servicos.cliente-service.url:http://localhost:8082}")
    private String urlClienteService;

    public ClienteDTO buscarCliente(Long idCliente) {
        return webClientBuilder.build()
                .get()
                .uri(urlClienteService + "/api/clientes/" + idCliente)
                .retrieve()
                .bodyToMono(ClienteDTO.class)
                .block();
    }

    public BigDecimal calcularDesconto(Long idCliente, BigDecimal valor, String idFarmacia) {
        log.info("[V1] Calculando desconto para cliente {} via cliente-service", idCliente);
        return webClientBuilder.build()
                .get()
                .uri(urlClienteService + "/api/clientes/" + idCliente
                        + "/desconto?valor=" + valor + "&idFarmacia=" + idFarmacia)
                .retrieve()
                .bodyToMono(BigDecimal.class)
                .block();
    }

    public void registrarCompra(Long idCliente, BigDecimal valor) {
        webClientBuilder.build()
                .post()
                .uri(urlClienteService + "/api/clientes/" + idCliente + "/registrar-compra?valor=" + valor)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
