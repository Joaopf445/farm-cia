package com.farmacia.servico;

import com.farmacia.dto.ProdutoDTO;
import com.farmacia.enums.TipoProduto;
import com.farmacia.modelo.Produto;
import com.farmacia.repositorio.ProdutoRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProdutoServico {

    private final ProdutoRepositorio produtoRepositorio;

    @Transactional
    public ProdutoDTO cadastrar(ProdutoDTO dto) {
        log.info("Cadastrando novo produto: {}", dto.nome());
        return paraDTO(produtoRepositorio.save(paraEntidade(dto)));
    }

    @Transactional
    public ProdutoDTO atualizar(Long id, ProdutoDTO dto) {
        Produto existente = buscarOuLancar(id);
        existente.setNome(dto.nome());
        existente.setDescricao(dto.descricao());
        existente.setPreco(dto.preco());
        existente.setTipoProduto(TipoProduto.valueOf(dto.tipoProduto()));
        existente.setFabricante(dto.fabricante());
        existente.setPrincipioAtivo(dto.principioAtivo());
        existente.setControlado(dto.controlado());
        existente.setExigeReceita(dto.exigeReceita());
        return paraDTO(produtoRepositorio.save(existente));
    }

    public ProdutoDTO buscarPorId(Long id) {
        return paraDTO(buscarOuLancar(id));
    }

    public List<ProdutoDTO> listarTodos() {
        return produtoRepositorio.findAll().stream().map(this::paraDTO).collect(Collectors.toList());
    }

    public List<ProdutoDTO> listarControlados() {
        return produtoRepositorio.findByControladoTrue().stream()
                .map(this::paraDTO).collect(Collectors.toList());
    }

    public List<ProdutoDTO> buscar(String termo) {
        return produtoRepositorio.buscarPorNomeOuPrincipioAtivo(termo).stream()
                .map(this::paraDTO).collect(Collectors.toList());
    }

    @Transactional
    public void baixarEstoque(Long idProduto, Integer quantidade) {
        Produto produto = buscarOuLancar(idProduto);
        if (produto.getQuantidadeEstoque() < quantidade) {
            throw new IllegalStateException("Estoque insuficiente para o produto: " + produto.getNome());
        }
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
        produtoRepositorio.save(produto);
        log.info("Estoque do produto {} atualizado. Saldo atual: {}", idProduto, produto.getQuantidadeEstoque());
    }

    public List<ProdutoDTO> listarEstoqueBaixo(Integer limite) {
        return produtoRepositorio.findByQuantidadeEstoqueLessThan(limite).stream()
                .map(this::paraDTO).collect(Collectors.toList());
    }

    private Produto buscarOuLancar(Long id) {
        return produtoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
    }

    private ProdutoDTO paraDTO(Produto p) {
        return new ProdutoDTO(p.getId(), p.getNome(), p.getDescricao(),
                p.getTipoProduto().name(), p.getPreco(), p.getQuantidadeEstoque(),
                p.getPrincipioAtivo(), p.getFabricante(),
                p.getExigeReceita(), p.getControlado(), p.getCodigoAnvisa());
    }

    private Produto paraEntidade(ProdutoDTO dto) {
        return Produto.builder()
                .nome(dto.nome())
                .descricao(dto.descricao())
                .tipoProduto(TipoProduto.valueOf(dto.tipoProduto()))
                .preco(dto.preco())
                .quantidadeEstoque(dto.quantidadeEstoque())
                .principioAtivo(dto.principioAtivo())
                .fabricante(dto.fabricante())
                .exigeReceita(dto.exigeReceita())
                .controlado(dto.controlado())
                .codigoAnvisa(dto.codigoAnvisa())
                .build();
    }
}
