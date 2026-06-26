package com.farmacia.cliente;

import com.farmacia.dto.ProdutoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProdutoCliente {

    private final WebClient.Builder webClientBuilder;

    @Value("${servicos.produto-service.url:http://localhost:8081}")
    private String urlProdutoService;

    public ProdutoDTO buscarProduto(Long idProduto) {
        log.info("[V1] Consultando produto-service para produto {}", idProduto);
        return webClientBuilder.build()
                .get()
                .uri(urlProdutoService + "/api/produtos/" + idProduto)
                .retrieve()
                .bodyToMono(ProdutoDTO.class)
                .block();
    }

    public void baixarEstoque(Long idProduto, Integer quantidade) {
        log.info("[V1] Baixando estoque via REST: produto {} - {}un", idProduto, quantidade);
        webClientBuilder.build()
                .patch()
                .uri(urlProdutoService + "/api/produtos/" + idProduto + "/baixar-estoque?quantidade=" + quantidade)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
