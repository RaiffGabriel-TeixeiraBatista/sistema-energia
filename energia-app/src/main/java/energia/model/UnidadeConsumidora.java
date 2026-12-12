package energia.model;

import java.math.BigDecimal;

/** Model: unidade consumidora (imovel atendido). */
public class UnidadeConsumidora {

    private int id;
    private int idCliente;
    private int idClasse;
    private String logradouro;
    private String cidade;
    private String uf;
    private BigDecimal saldoExcedenteKwh = BigDecimal.ZERO;
    private String status = "ATIVA"; // ATIVA ou INATIVA

    // preenchidos apenas na listagem (JOIN), para exibir na tabela
    private String nomeCliente;
    private String nomeClasse;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public BigDecimal getSaldoExcedenteKwh() { return saldoExcedenteKwh; }
    public void setSaldoExcedenteKwh(BigDecimal saldoExcedenteKwh) { this.saldoExcedenteKwh = saldoExcedenteKwh; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }
    public String getNomeClasse() { return nomeClasse; }
    public void setNomeClasse(String nomeClasse) { this.nomeClasse = nomeClasse; }

    @Override
    public String toString() {
        return "UC " + id + " - " + logradouro + ", " + cidade + "/" + uf + ("ATIVA".equals(status) ? "" : " (inativa)");
    }
}
