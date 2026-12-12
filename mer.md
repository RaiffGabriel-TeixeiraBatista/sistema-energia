# MER – Sistema de Energia (Geradora com venda de lote)

Escopo: empresa geradora que negocia com cada cliente um lote de kWh (quantidade acordada) com desconto (ex.: 30%) sobre a tarifa original. Se o consumo passa do lote, o excedente de consumo é cobrado na tarifa original. Se não passa, cobra-se o lote inteiro e a sobra fica como saldo excedente na unidade consumidora.

## Diagrama (Mermaid)

```mermaid
erDiagram
    CLIENTE ||--o{ UNIDADE_CONSUMIDORA : possui
    CLASSE_CONSUMO ||--o{ UNIDADE_CONSUMIDORA : classifica
    CLASSE_CONSUMO ||--o{ TARIFA : tem
    UNIDADE_GERADORA ||--o{ GERACAO : produz
    UNIDADE_CONSUMIDORA ||--o{ CONTRATO : contrata
    UNIDADE_CONSUMIDORA ||--o{ MEDIDOR : tem
    MEDIDOR ||--o{ LEITURA : registra
    UNIDADE_CONSUMIDORA ||--o{ FATURA : gera
    CONTRATO ||--o{ FATURA : base_de
    TARIFA ||--o{ FATURA : aplicada_em
    FATURA ||--o{ PAGAMENTO : quitada_por
    UNIDADE_CONSUMIDORA ||--o{ MOVIMENTO_EXCEDENTE : possui
    FATURA ||--o{ MOVIMENTO_EXCEDENTE : origina

    USUARIO_ADMIN {
        int id_admin PK
        varchar nome
        char cpf UK "11 digitos, login"
        varchar senha_hash "hash, nunca texto puro"
        boolean ativo
        timestamp criado_em
    }
    SOBRA_MENSAL {
        int id_sobra PK
        date mes_referencia UK
        numeric kwh_gerado_total "soma de GERACAO no mes"
        numeric kwh_contratado_total "soma dos lotes dos contratos ativos"
        numeric kwh_sobra "gerado - contratado"
    }
    MOVIMENTO_EXCEDENTE {
        int id_movimento PK
        int id_unidade FK
        int id_fatura FK
        varchar tipo "CREDITO ou DEBITO"
        numeric kwh
        date data_movimento
    }
    CLIENTE {
        int id_cliente PK
        varchar nome
        varchar cpf_cnpj UK
        char tipo_pessoa
        varchar email
        varchar telefone
        boolean ativo
    }
    CLASSE_CONSUMO {
        int id_classe PK
        varchar nome
        boolean ativo
    }
    TARIFA {
        int id_tarifa PK
        int id_classe FK
        numeric valor_kwh "tarifa original"
        date vigencia_inicio
        date vigencia_fim
    }
    UNIDADE_GERADORA {
        int id_geradora PK
        varchar nome
        varchar tipo_fonte "SOLAR, EOLICA, HIDRICA"
        numeric potencia_kw
        varchar cidade
        char uf
        varchar status
    }
    GERACAO {
        int id_geracao PK
        int id_geradora FK
        date mes_referencia
        numeric kwh_gerado
    }
    UNIDADE_CONSUMIDORA {
        int id_unidade PK
        int id_cliente FK
        int id_classe FK
        varchar logradouro
        varchar cidade
        char uf
        numeric saldo_excedente_kwh
        varchar status
    }
    CONTRATO {
        int id_contrato PK
        int id_unidade FK
        numeric qtd_kwh_lote "negociado com o cliente"
        numeric percentual_desconto "ex.: 30"
        date data_inicio
        date data_fim
        varchar status
    }
    MEDIDOR {
        int id_medidor PK
        int id_unidade FK
        varchar numero_serie UK
        date data_instalacao
        boolean ativo
    }
    LEITURA {
        int id_leitura PK
        int id_medidor FK
        date data_leitura
        numeric leitura_kwh
    }
    FATURA {
        int id_fatura PK
        int id_unidade FK
        int id_contrato FK
        int id_tarifa FK
        date mes_referencia
        numeric consumo_kwh
        numeric kwh_lote_cobrado
        numeric kwh_acima_lote
        numeric kwh_abatido_saldo "usado do saldo"
        numeric kwh_excedente_gerado
        numeric valor_lote
        numeric valor_acima_lote
        numeric valor_total
        varchar numero_boleto UK
        date data_vencimento
        varchar status
    }
    PAGAMENTO {
        int id_pagamento PK
        int id_fatura FK
        date data_pagamento
        numeric valor_pago
        varchar forma_pagamento
    }
```

## Cardinalidades

| Relacionamento | Card. | Observação |
|---|---|---|
| Cliente – Unidade Consumidora | 1:N | Um cliente pode ter vários imóveis. |
| Classe – Unidade Consumidora | 1:N | Categoria (residencial, comercial...). |
| Classe – Tarifa | 1:N | Tarifa original por classe, com vigência. |
| Unidade Geradora – Geração | 1:N | Produção em kWh por mês. A usina não se liga à UC nem ao contrato; serve para comparar o total produzido com o total vendido (soma de `consumo_kwh`/lotes das faturas do mês). |
| Unidade Consumidora – Contrato | 1:N | Histórico de contratos/lotes da UC (um vigente). |
| Unidade Consumidora – Medidor | 1:N | Histórico de trocas; um ativo. |
| Medidor – Leitura | 1:N | Leituras acumuladas em kWh. |
| Unidade Consumidora – Fatura | 1:N | Uma por UC por mês. |
| Contrato – Fatura | 1:N | Contrato que baseou a cobrança. |
| Tarifa – Fatura | 1:N | Tarifa original usada no cálculo. |
| Fatura – Pagamento | 1:N | Pagamentos parciais permitidos. |

## Regras de cobrança

- Preço do lote = tarifa original × (1 − percentual_desconto / 100). Ex.: tarifa 1,00 com 30% → 0,70.
- Consumo = leitura atual − leitura anterior.
- **Consumo > lote:** `valor_lote = qtd_kwh_lote × preço do lote`; `kwh_acima_lote = consumo − qtd_kwh_lote`. Antes de cobrar, abate-se o saldo da UC: `kwh_abatido_saldo = min(kwh_acima_lote, saldo_excedente_kwh)`. O restante é cobrado na tarifa original: `valor_acima_lote = (kwh_acima_lote − kwh_abatido_saldo) × tarifa original`. O saldo é reduzido (movimento DEBITO).
- **Consumo ≤ lote:** cobra-se o lote inteiro (`valor_lote`); `kwh_excedente_gerado = qtd_kwh_lote − consumo` é somado ao saldo (movimento CREDITO); `valor_acima_lote = 0`.
- `saldo_excedente_kwh` da UC = soma dos CREDITOS − soma dos DEBITOS de MOVIMENTO_EXCEDENTE (o campo na UC é um atalho/cache, atualizado a cada fatura).
- `valor_total = valor_lote + valor_acima_lote`.
- A fatura guarda os valores calculados (histórico), mesmo que tarifa ou contrato mudem depois.
- **SOBRA_MENSAL** (fechamento mensal, sem FK; é um resumo gravado): `kwh_gerado_total` = soma de `kwh_gerado` em GERACAO no mês; `kwh_contratado_total` = soma de `qtd_kwh_lote` dos CONTRATOS com status ATIVO no mês; `kwh_sobra = kwh_gerado_total − kwh_contratado_total` (negativo = vendemos mais do que geramos). Um registro por mês (`mes_referencia` único).
- **USUARIO_ADMIN** (sem FK): login com `cpf` (11 dígitos) + senha. A senha é gravada só como `senha_hash` (BCrypt); o sistema compara o hash, nunca o texto.
- `cpf_cnpj` e `numero_serie` únicos; (id_unidade, mes_referencia) único em FATURA.
