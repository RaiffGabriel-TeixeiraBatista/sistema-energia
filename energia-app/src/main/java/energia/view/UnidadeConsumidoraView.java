package energia.view;

import energia.controller.ClasseConsumoController;
import energia.controller.ClienteController;
import energia.controller.UnidadeConsumidoraController;
import energia.model.ClasseConsumo;
import energia.model.Cliente;
import energia.model.UnidadeConsumidora;
import energia.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Frame;
import java.sql.SQLException;

public class UnidadeConsumidoraView extends CadastroView<UnidadeConsumidora> {

    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<ClasseConsumo> cmbClasse = new JComboBox<>();
    private final JTextField txtLogradouro = new JTextField(25);
    private final JTextField txtCidade = new JTextField(25);
    private final JTextField txtUf = new JTextField(3);
    private final JTextField txtSaldo = new JTextField(10);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"ATIVA", "INATIVA"});

    public UnidadeConsumidoraView(Frame owner) {
        super(owner, "Unidades consumidoras", new UnidadeConsumidoraController(),
                new String[]{"ID", "Cliente", "Classe", "Logradouro", "Cidade", "UF", "Saldo excedente (kWh)", "Status"});
        txtSaldo.setEditable(false);
        addCampo("Cliente:", cmbCliente);
        addCampo("Classe:", cmbClasse);
        addCampo("Logradouro:", txtLogradouro);
        addCampo("Cidade:", txtCidade);
        addCampo("UF:", txtUf);
        addCampo("Saldo excedente (kWh):", txtSaldo);
        addCampo("Status:", cmbStatus);
        iniciar();
    }

    @Override
    protected void carregarCombos() throws SQLException {
        cmbCliente.removeAllItems();
        for (Cliente c : new ClienteController().listar()) {
            cmbCliente.addItem(c);
        }
        cmbClasse.removeAllItems();
        for (ClasseConsumo c : new ClasseConsumoController().listar()) {
            cmbClasse.addItem(c);
        }
    }

    @Override
    protected Object[] linha(UnidadeConsumidora x) {
        return new Object[]{x.getId(), x.getNomeCliente(), x.getNomeClasse(), x.getLogradouro(), x.getCidade(),
                x.getUf(), Formato.decimal(x.getSaldoExcedenteKwh()), x.getStatus()};
    }

    @Override
    protected void preencherForm(UnidadeConsumidora x) {
        selecionarItem(cmbCliente, c -> c.getId() == x.getIdCliente());
        selecionarItem(cmbClasse, c -> c.getId() == x.getIdClasse());
        txtLogradouro.setText(x.getLogradouro());
        txtCidade.setText(x.getCidade());
        txtUf.setText(x.getUf());
        txtSaldo.setText(Formato.decimal(x.getSaldoExcedenteKwh()));
        cmbStatus.setSelectedItem(x.getStatus());
    }

    @Override
    protected void limparForm() {
        cmbCliente.setSelectedIndex(-1);
        cmbClasse.setSelectedIndex(-1);
        txtLogradouro.setText("");
        txtCidade.setText("");
        txtUf.setText("");
        txtSaldo.setText("0");
        cmbStatus.setSelectedIndex(0);
    }

    @Override
    protected UnidadeConsumidora lerForm() {
        UnidadeConsumidora x = new UnidadeConsumidora();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        Cliente cli = (Cliente) cmbCliente.getSelectedItem();
        ClasseConsumo cla = (ClasseConsumo) cmbClasse.getSelectedItem();
        x.setIdCliente(cli == null ? 0 : cli.getId());
        x.setIdClasse(cla == null ? 0 : cla.getId());
        x.setLogradouro(txtLogradouro.getText());
        x.setCidade(txtCidade.getText());
        x.setUf(txtUf.getText());
        x.setStatus(String.valueOf(cmbStatus.getSelectedItem()));
        return x;
    }
}
