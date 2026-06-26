package com.farmacia.servico;

import com.farmacia.eventos.EventoVenda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class SefazServico {

    public String emitirNfe(EventoVenda eventoVenda) {
        log.info("Emitindo NF-e para venda {} - CPF: {}", eventoVenda.idVenda(), eventoVenda.cpfCliente());
        String chaveNfe = gerarChaveNfeMock(eventoVenda);
        log.info("NF-e emitida com sucesso. Chave: {}", chaveNfe);
        return chaveNfe;
    }

    private String gerarChaveNfeMock(EventoVenda evento) {
        String aamm = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM"));
        String cnpjMock = "12345678000195";
        String nNf = String.format("%09d", evento.idVenda());
        String codigoAleatorio = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "35" + aamm + cnpjMock + "65" + "001" + nNf + "1" + codigoAleatorio + "0";
    }
}
