package com.farmacia.repositorio;

import com.farmacia.modelo.EntradaRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RelatorioRepositorio extends JpaRepository<EntradaRelatorio, Long> {

    List<EntradaRelatorio> findByDataVendaBetweenAndIdFarmacia(
            LocalDateTime inicio, LocalDateTime fim, String idFarmacia);

    @Query("""
            SELECT r.nomeProduto, r.tipoProduto, SUM(r.quantidade) as totalQtd, SUM(r.precoTotal) as totalReceita
            FROM EntradaRelatorio r
            WHERE r.dataVenda BETWEEN :inicio AND :fim
            AND r.idFarmacia = :idFarmacia
            GROUP BY r.idProduto, r.nomeProduto, r.tipoProduto
            ORDER BY totalQtd DESC
            """)
    List<Object[]> buscarProdutosMaisVendidos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("idFarmacia") String idFarmacia);

    @Query("""
            SELECT r.canalVenda, COUNT(DISTINCT r.idVenda) as totalVendas, SUM(r.precoTotal) as totalReceita
            FROM EntradaRelatorio r
            WHERE r.dataVenda BETWEEN :inicio AND :fim
            GROUP BY r.canalVenda
            """)
    List<Object[]> buscarVendasPorCanal(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            SELECT r.idVendedor, SUM(r.precoTotal) as totalVendas, COUNT(DISTINCT r.idVenda) as totalPedidos
            FROM EntradaRelatorio r
            WHERE r.dataVenda BETWEEN :inicio AND :fim
            AND r.idVendedor IS NOT NULL
            GROUP BY r.idVendedor
            ORDER BY totalVendas DESC
            """)
    List<Object[]> buscarDesempenhoVendedores(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            SELECT r FROM EntradaRelatorio r
            WHERE r.controlado = true
            AND r.dataVenda BETWEEN :inicio AND :fim
            ORDER BY r.dataVenda DESC
            """)
    List<EntradaRelatorio> buscarVendasControlados(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("""
            SELECT SUM(r.precoTotal) FROM EntradaRelatorio r
            WHERE r.dataVenda BETWEEN :inicio AND :fim
            AND r.idFarmacia = :idFarmacia
            """)
    BigDecimal somarFaturamentoPorPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("idFarmacia") String idFarmacia);
}
