package energia.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Model: contrato de lote (kWh negociado com desconto sobre a tarifa original). */
public class Contrato {

    private int id;
    private int idUnidade;
    private BigDecimal qtdKwhLote;
    private BigDecimal percentualDesconto;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String status = "ATIVO"; // ATIVO, ENCERRADO ou CANCELADO

    // preenchidos apenas na listagem (JOIN)
    private String descricaoUnidade;
    private String nomeCliente;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUnidade() { return idUnidade; }
    public void setIdUnidade(int idUnidade) { this.idUnidade = idUnidade; }
    public BigDecimal getQtdKwhLote() { return qtdKwhLote; }
    public void setQtdKwhLote(BigDecimal qtdKwhLote) { this.qtdKwhLote = qtdKwhLote; }
    public BigDecimal getPercentualDesconto() { return percentualDesconto; }
    public void setPercentualDesconto(BigDecimal percentualDesconto) { this.percentualDesconto = percentualDesconto; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescricaoUnidade() { return descricaoUnidade; }
    public void setDescricaoUnidade(String descricaoUnidade) { this.descricaoUnidade = descricaoUnidade; }
    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }
}
