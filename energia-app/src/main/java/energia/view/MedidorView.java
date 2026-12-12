package energia.view;

import energia.controller.MedidorController;
import energia.controller.UnidadeConsumidoraController;
import energia.model.Medidor;
import energia.model.UnidadeConsumidora;
import energia.util.Formato;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Frame;
import java.sql.SQLException;

public class MedidorView extends CadastroView<Medidor> {

    private final JComboBox<UnidadeConsumidora> cmbUnidade = new JComboBox<>();
    private final JTextField txtSerie = new JTextField(25);
    private final JTextField txtData = new JTextField(10);
    private final JCheckBox chkAtivo = new JCheckBox("Ativo (ao ativar, o medidor anterior da unidade e desativado)", true);

    public MedidorView(Frame owner) {
        super(owner, "Medidores", new MedidorController(),
                new String[]{"ID", "Unidade consumidora", "N. de serie", "Instalacao", "Ativo"});
        addCampo("Unidade consumidora:", cmbUnidade);
        addCampo("N. de serie:", txtSerie);
        addCampo("Instalacao (dd/mm/aaaa):", txtData);
        addCampo("", chkAtivo);
        iniciar();
    }

    @Override
    protected void carregarCombos() throws SQLException {
        cmbUnidade.removeAllItems();
        for (UnidadeConsumidora u : new UnidadeConsumidoraController().listar()) {
            cmbUnidade.addItem(u);
        }
    }

    @Override
    protected Object[] linha(Medidor x) {
        return new Object[]{x.getId(), x.getDescricaoUnidade(), x.getNumeroSerie(), Formato.data(x.getDataInstalacao()),
                x.isAtivo() ? "Sim" : "Nao"};
    }

    @Override
    protected void preencherForm(Medidor x) {
        selecionarItem(cmbUnidade, u -> u.getId() == x.getIdUnidade());
        txtSerie.setText(x.getNumeroSerie());
        txtData.setText(Formato.data(x.getDataInstalacao()));
        chkAtivo.setSelected(x.isAtivo());
    }

    @Override
    protected void limparForm() {
        cmbUnidade.setSelectedIndex(-1);
        txtSerie.setText("");
        txtData.setText("");
        chkAtivo.setSelected(true);
    }

    @Override
    protected Medidor lerForm() {
        Medidor x = new Medidor();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        UnidadeConsumidora u = (UnidadeConsumidora) cmbUnidade.getSelectedItem();
        x.setIdUnidade(u == null ? 0 : u.getId());
        x.setNumeroSerie(txtSerie.getText());
        x.setDataInstalacao(Formato.parseDataObrigatoria(txtData.getText(), "a data de instalacao"));
        x.setAtivo(chkAtivo.isSelected());
        return x;
    }
}
