# Farmácia — Sistema de Microsserviços

Sistema corporativo para rede de farmácias desenvolvido em Spring Boot com arquitetura de microsserviços.

## Microsserviços

| Serviço              | Porta | Banco de Dados         | Responsabilidade                          |
|----------------------|-------|------------------------|-------------------------------------------|
| gateway              | 8080  | —                      | Ponto de entrada unificado (Spring Cloud) |
| produto-service      | 8081  | farmacia_produtos       | Catálogo de produtos e controle de estoque|
| cliente-service      | 8082  | farmacia_clientes       | Clientes, fidelidade e descontos          |
| vendas-service       | 8083  | farmacia_vendas         | Vendas, comissões e orquestração V1       |
| notificacao-service  | 8084  | —                       | Emissão NF-e (SEFAZ) e receitas (ANS)    |
| relatorio-service    | 8085  | farmacia_relatorios     | Relatórios gerenciais                     |

## Versão 1 — Comunicação REST síncrona

Os serviços se comunicam diretamente via HTTP usando `WebClient`. O `vendas-service` é o orquestrador:

```
[Gateway :8080]
      |
      v
[vendas-service :8083]
   |        |       |
   v        v       v
produto  cliente  notificacao
:8081    :8082    :8084
```

## Versão 2 — Mensageria com Kafka

Após concluir a venda, o `vendas-service` publica o evento `farmacia.venda.concluida`. Os serviços consumidores reagem de forma assíncrona:

```
[vendas-service] --> Kafka topic: farmacia.venda.concluida
                         |
            +------------+------------+
            v                         v
  [notificacao-service]        [relatorio-service]
   (NF-e + ANS)                  (persistência)
```

Para ativar a V2, descomente as configurações de Kafka nos `application.yml` de cada serviço.

## Pré-requisitos

- Java 17+
- Maven 3.8+
- MySQL 8+
- (V2) Kafka 3+

## Como executar (V1)

```bash
# Build do projeto inteiro
mvn clean install -DskipTests

# Subir cada serviço em terminais separados
cd gateway && mvn spring-boot:run
cd produto-service && mvn spring-boot:run
cd cliente-service && mvn spring-boot:run
cd vendas-service && mvn spring-boot:run
cd notificacao-service && mvn spring-boot:run
cd relatorio-service && mvn spring-boot:run
```

## Exemplos de chamadas via Gateway (porta 8080)

### Cadastrar produto
```http
POST http://localhost:8080/api/produtos
Content-Type: application/json

{
  "nome": "Dipirona 500mg",
  "tipoProduto": "MEDICAMENTO_LIVRE",
  "preco": 8.90,
  "quantidadeEstoque": 200,
  "fabricante": "EMS"
}
```

### Cadastrar cliente
```http
POST http://localhost:8080/api/clientes
Content-Type: application/json

{
  "nome": "João Silva",
  "cpf": "12345678901",
  "dataNascimento": "1958-03-15",
  "possuiConvenio": true,
  "codigoConvenio": "UNIMED-001"
}
```

### Realizar venda no balcão
```http
POST http://localhost:8080/api/vendas
Content-Type: application/json

{
  "idCliente": 1,
  "cpfCliente": "12345678901",
  "canalVenda": "BALCAO",
  "idVendedor": 10,
  "idFarmacia": "FAR-001",
  "itens": [
    { "idProduto": 1, "quantidade": 2 }
  ]
}
```

### Relatório de produtos mais vendidos
```http
GET http://localhost:8080/api/relatorios/produtos-mais-vendidos?inicio=2026-01-01T00:00:00&fim=2026-12-31T23:59:59&idFarmacia=FAR-001
```

## Estrutura do projeto

```
farmacia-ms/
├── pom.xml                     # POM pai
├── common-lib/                 # DTOs, enums e eventos compartilhados
├── gateway/                    # API Gateway
├── produto-service/            # Catálogo e estoque
├── cliente-service/            # Clientes e fidelidade
├── vendas-service/             # Orquestrador de vendas
├── notificacao-service/        # SEFAZ e ANS
└── relatorio-service/          # Relatórios gerenciais
```

## Regras de negócio implementadas

- Venda de medicamento controlado exige cliente cadastrado e número de receita
- NF com CPF pode ser emitida sem cadastrar o cliente
- Desconto progressivo por fidelidade: a cada 10 compras +2% (máx. 10%)
- Idoso com convênio recebe o maior entre: 15% (convênio) ou 10% (fabricante)
- Comissão de 3% aplicada apenas em vendas no balcão
- Canais suportados: Balcão, Internet e iFood
- Integração com SEFAZ (NF-e) e ANS (SNGPC — receitas de controlados)
