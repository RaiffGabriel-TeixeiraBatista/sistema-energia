package energia.view;

import energia.controller.UnidadeGeradoraController;
import energia.model.UnidadeGeradora;
import energia.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Frame;

public class UnidadeGeradoraView extends CadastroView<UnidadeGeradora> {

    private final JTextField txtNome = new JTextField(25);
    private final JComboBox<String> cmbFonte = new JComboBox<>(new String[]{"SOLAR", "EOLICA", "HIDRICA", "OUTRA"});
    private final JTextField txtPotencia = new JTextField(10);
    private final JTextField txtCidade = new JTextField(25);
    private final JTextField txtUf = new JTextField(3);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"ATIVA", "INATIVA"});

    public UnidadeGeradoraView(Frame owner) {
        super(owner, "Unidades geradoras (usinas)", new UnidadeGeradoraController(),
                new String[]{"ID", "Nome", "Fonte", "Potencia (kW)", "Cidade", "UF", "Status"});
        addCampo("Nome:", txtNome);
        addCampo("Fonte:", cmbFonte);
        addCampo("Potencia (kW):", txtPotencia);
        addCampo("Cidade:", txtCidade);
        addCampo("UF:", txtUf);
        addCampo("Status:", cmbStatus);
        iniciar();
    }

    @Override
    protected Object[] linha(UnidadeGeradora x) {
        return new Object[]{x.getId(), x.getNome(), x.getTipoFonte(), Formato.decimal(x.getPotenciaKw()), x.getCidade(),
                x.getUf(), x.getStatus()};
    }

    @Override
    protected void preencherForm(UnidadeGeradora x) {
        txtNome.setText(x.getNome());
        cmbFonte.setSelectedItem(x.getTipoFonte());
        txtPotencia.setText(Formato.decimal(x.getPotenciaKw()));
        txtCidade.setText(x.getCidade() == null ? "" : x.getCidade());
        txtUf.setText(x.getUf() == null ? "" : x.getUf());
        cmbStatus.setSelectedItem(x.getStatus());
    }

    @Override
    protected void limparForm() {
        txtNome.setText("");
        cmbFonte.setSelectedIndex(0);
        txtPotencia.setText("");
        txtCidade.setText("");
        txtUf.setText("");
        cmbStatus.setSelectedIndex(0);
    }

    @Override
    protected UnidadeGeradora lerForm() {
        UnidadeGeradora x = new UnidadeGeradora();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        x.setNome(txtNome.getText());
        x.setTipoFonte(String.valueOf(cmbFonte.getSelectedItem()));
        x.setPotenciaKw(Formato.parseDecimal(txtPotencia.getText(), "a potencia"));
        x.setCidade(txtCidade.getText());
        x.setUf(txtUf.getText());
        x.setStatus(String.valueOf(cmbStatus.getSelectedItem()));
        return x;
    }
}
