package energia.view;

import energia.controller.ClasseConsumoController;
import energia.model.ClasseConsumo;

import javax.swing.JCheckBox;
import javax.swing.JTextField;
import java.awt.Frame;

public class ClasseConsumoView extends CadastroView<ClasseConsumo> {

    private final JTextField txtNome = new JTextField(25);
    private final JCheckBox chkAtivo = new JCheckBox("Ativa", true);

    public ClasseConsumoView(Frame owner) {
        super(owner, "Classes de consumo", new ClasseConsumoController(), new String[]{"ID", "Nome", "Ativa"});
        addCampo("Nome:", txtNome);
        addCampo("", chkAtivo);
        iniciar();
    }

    @Override
    protected Object[] linha(ClasseConsumo x) {
        return new Object[]{x.getId(), x.getNome(), x.isAtivo() ? "Sim" : "Nao"};
    }

    @Override
    protected void preencherForm(ClasseConsumo x) {
        txtNome.setText(x.getNome());
        chkAtivo.setSelected(x.isAtivo());
    }

    @Override
    protected void limparForm() {
        txtNome.setText("");
        chkAtivo.setSelected(true);
    }

    @Override
    protected ClasseConsumo lerForm() {
        ClasseConsumo x = new ClasseConsumo();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        x.setNome(txtNome.getText());
        x.setAtivo(chkAtivo.isSelected());
        return x;
    }
}
