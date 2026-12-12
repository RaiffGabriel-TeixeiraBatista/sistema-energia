package energia.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Model: tarifa original (valor do kWh por classe, com vigencia). */
public class Tarifa {

    private int id;
    private int idClasse;
    private BigDecimal valorKwh;
    private LocalDate vigenciaInicio;
    private LocalDate vigenciaFim; // null = ainda vigente

    // preenchido apenas na listagem (JOIN)
    private String nomeClasse;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdClasse() { return idClasse; }
    public void setIdClasse(int idClasse) { this.idClasse = idClasse; }
    public BigDecimal getValorKwh() { return valorKwh; }
    public void setValorKwh(BigDecimal valorKwh) { this.valorKwh = valorKwh; }
    public LocalDate getVigenciaInicio() { return vigenciaInicio; }
    public void setVigenciaInicio(LocalDate vigenciaInicio) { this.vigenciaInicio = vigenciaInicio; }
    public LocalDate getVigenciaFim() { return vigenciaFim; }
    public void setVigenciaFim(LocalDate vigenciaFim) { this.vigenciaFim = vigenciaFim; }
    public String getNomeClasse() { return nomeClasse; }
    public void setNomeClasse(String nomeClasse) { this.nomeClasse = nomeClasse; }
}
