package energia.view;

import energia.controller.ClienteController;
import energia.model.Cliente;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Frame;

public class ClienteView extends CadastroView<Cliente> {

    private static final String FISICA = "F - Pessoa fisica";
    private static final String JURIDICA = "J - Pessoa juridica";

    private final JTextField txtNome = new JTextField(25);
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{FISICA, JURIDICA});
    private final JTextField txtCpfCnpj = new JTextField(25);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtTelefone = new JTextField(25);
    private final JCheckBox chkAtivo = new JCheckBox("Ativo", true);

    public ClienteView(Frame owner) {
        super(owner, "Clientes", new ClienteController(),
                new String[]{"ID", "Nome", "Tipo", "CPF/CNPJ", "E-mail", "Telefone", "Ativo"});
        addCampo("Nome:", txtNome);
        addCampo("Tipo:", cmbTipo);
        addCampo("CPF/CNPJ:", txtCpfCnpj);
        addCampo("E-mail:", txtEmail);
        addCampo("Telefone:", txtTelefone);
        addCampo("", chkAtivo);
        iniciar();
    }

    @Override
    protected Object[] linha(Cliente x) {
        return new Object[]{x.getId(), x.getNome(), x.getTipoPessoa(), x.getCpfCnpj(), x.getEmail(), x.getTelefone(),
                x.isAtivo() ? "Sim" : "Nao"};
    }

    @Override
    protected void preencherForm(Cliente x) {
        txtNome.setText(x.getNome());
        cmbTipo.setSelectedItem("J".equals(x.getTipoPessoa()) ? JURIDICA : FISICA);
        txtCpfCnpj.setText(x.getCpfCnpj());
        txtEmail.setText(x.getEmail() == null ? "" : x.getEmail());
        txtTelefone.setText(x.getTelefone() == null ? "" : x.getTelefone());
        chkAtivo.setSelected(x.isAtivo());
    }

    @Override
    protected void limparForm() {
        txtNome.setText("");
        cmbTipo.setSelectedIndex(0);
        txtCpfCnpj.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        chkAtivo.setSelected(true);
    }

    @Override
    protected Cliente lerForm() {
        Cliente x = new Cliente();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        x.setNome(txtNome.getText());
        x.setTipoPessoa(String.valueOf(cmbTipo.getSelectedItem()).substring(0, 1));
        x.setCpfCnpj(txtCpfCnpj.getText());
        x.setEmail(txtEmail.getText());
        x.setTelefone(txtTelefone.getText());
        x.setAtivo(chkAtivo.isSelected());
        return x;
    }
}
