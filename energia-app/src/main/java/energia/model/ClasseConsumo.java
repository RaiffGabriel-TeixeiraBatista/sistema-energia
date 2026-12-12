package energia.model;

/** Model: classe de consumo (Residencial, Comercial...). */
public class ClasseConsumo {

    private int id;
    private String nome;
    private boolean ativo = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() {
        return nome + (ativo ? "" : " (inativa)");
    }
}
