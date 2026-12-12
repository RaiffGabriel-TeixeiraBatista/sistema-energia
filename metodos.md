# Métodos propostos (Java Swing + PostgreSQL, só admin)

## Acesso
- `login(cpf, senha)`: compara a senha com o hash e confere se o admin está ativo.
- `cadastrarAdmin`, `desativarAdmin`, `trocarSenha`.

## Cadastros
Cada um com `inserir`, `atualizar`, `buscarPorId`, `listar`, `inativar`:
- Cliente (busca por CPF/CNPJ)
- Unidade consumidora
- Medidor (trocar medidor)
- Classe de consumo
- Tarifa (nova vigência)
- Unidade geradora

## Contratos
- `criarContrato(unidade, qtdKwhLote, descontoPercentual, inicio)`: recusa se a unidade já tem contrato ativo.
- `encerrarContrato(contrato)`
- `listarContratosAtivos()`
- `listarContratosInativos()`: contratos com status ENCERRADO ou CANCELADO.

## Leituras e faturas
- `lancarLeitura(medidor, data, leituraKwh)`: recusa leitura menor que a anterior.
- `gerarFatura(unidade, mes, numeroBoleto)`: o admin digita o `numeroBoleto` (recusa se já existir); consumo = leitura atual − anterior; aplica a regra do lote com abatimento do saldo; grava fatura, movimentos de excedente e atualiza o saldo da UC, tudo numa transação.
- `registrarPagamento(fatura, valor, forma)`: marca a fatura como PAGA quando a soma dos pagamentos cobre o total.
- `consultarSaldoExcedente(unidade)`
- `listarFaturas(filtros)`
- `buscarFaturaPorBoleto(numeroBoleto)`

## Geração e sobra
- `lancarGeracao(usina, mes, kwh)`
- `fecharSobraMensal(mes)`: soma a geração, soma os lotes dos contratos ativos e grava a sobra.
- `consultarProduzidoVsVendido(mes)`

## Ordem de implementação
1. Projeto Maven + conexão com o banco + login
2. Cadastros
3. Contratos
4. Leituras e faturas
5. Geração e sobra mensal
