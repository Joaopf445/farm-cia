package com.farmacia.repositorio;

import com.farmacia.modelo.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaRepositorio extends JpaRepository<Venda, Long> {

    List<Venda> findByIdCliente(Long idCliente);

    List<Venda> findByDataVendaBetween(LocalDateTime inicio, LocalDateTime fim);

    List<Venda> findByIdFarmacia(String idFarmacia);

    @Query("SELECT v FROM Venda v WHERE v.dataVenda BETWEEN :inicio AND :fim AND v.idFarmacia = :idFarmacia")
    List<Venda> buscarPorPeriodoEFarmacia(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("idFarmacia") String idFarmacia);

    @Query("SELECT v FROM Venda v WHERE v.possuiControlados = true AND v.dataVenda BETWEEN :inicio AND :fim")
    List<Venda> buscarVendasControladosPorPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
