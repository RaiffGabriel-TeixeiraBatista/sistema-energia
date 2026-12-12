package energia.model;

import java.time.LocalDate;

/** Model: medidor instalado em uma unidade consumidora. */
public class Medidor {

    private int id;
    private int idUnidade;
    private String numeroSerie;
    private LocalDate dataInstalacao;
    private boolean ativo = true;

    // preenchido apenas na listagem (JOIN)
    private String descricaoUnidade;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUnidade() { return idUnidade; }
    public void setIdUnidade(int idUnidade) { this.idUnidade = idUnidade; }
    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }
    public LocalDate getDataInstalacao() { return dataInstalacao; }
    public void setDataInstalacao(LocalDate dataInstalacao) { this.dataInstalacao = dataInstalacao; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public String getDescricaoUnidade() { return descricaoUnidade; }
    public void setDescricaoUnidade(String descricaoUnidade) { this.descricaoUnidade = descricaoUnidade; }
}
