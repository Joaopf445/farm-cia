package com.farmacia.repositorio;

import com.farmacia.enums.TipoProduto;
import com.farmacia.modelo.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepositorio extends JpaRepository<Produto, Long> {

    List<Produto> findByTipoProduto(TipoProduto tipoProduto);

    List<Produto> findByControladoTrue();

    List<Produto> findByQuantidadeEstoqueLessThan(Integer limite);

    @Query("SELECT p FROM Produto p WHERE p.nome LIKE %:termo% OR p.principioAtivo LIKE %:termo%")
    List<Produto> buscarPorNomeOuPrincipioAtivo(@Param("termo") String termo);

    @Query("SELECT p FROM Produto p WHERE p.quantidadeEstoque > 0")
    List<Produto> buscarProdutosDisponiveis();
}
