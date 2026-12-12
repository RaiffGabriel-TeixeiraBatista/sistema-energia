package energia.model;

import java.math.BigDecimal;

/** Model: unidade geradora (usina). */
public class UnidadeGeradora {

    private int id;
    private String nome;
    private String tipoFonte; // SOLAR, EOLICA, HIDRICA, OUTRA
    private BigDecimal potenciaKw;
    private String cidade;
    private String uf;
    private String status = "ATIVA"; // ATIVA ou INATIVA

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTipoFonte() { return tipoFonte; }
    public void setTipoFonte(String tipoFonte) { this.tipoFonte = tipoFonte; }
    public BigDecimal getPotenciaKw() { return potenciaKw; }
    public void setPotenciaKw(BigDecimal potenciaKw) { this.potenciaKw = potenciaKw; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return nome + ("ATIVA".equals(status) ? "" : " (inativa)");
    }
}
