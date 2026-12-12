package energia.view;

import energia.controller.ClasseConsumoController;
import energia.controller.TarifaController;
import energia.model.ClasseConsumo;
import energia.model.Tarifa;
import energia.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Frame;
import java.sql.SQLException;

public class TarifaView extends CadastroView<Tarifa> {

    private final JComboBox<ClasseConsumo> cmbClasse = new JComboBox<>();
    private final JTextField txtValor = new JTextField(10);
    private final JTextField txtInicio = new JTextField(10);
    private final JTextField txtFim = new JTextField(10);

    public TarifaView(Frame owner) {
        super(owner, "Tarifas (valor original do kWh)", new TarifaController(),
                new String[]{"ID", "Classe", "Valor do kWh", "Inicio", "Fim"});
        btnInativar.setText("Encerrar vigencia");
        addCampo("Classe:", cmbClasse);
        addCampo("Valor do kWh:", txtValor);
        addCampo("Inicio (dd/mm/aaaa):", txtInicio);
        addCampo("Fim (opcional):", txtFim);
        iniciar();
    }

    @Override
    protected void carregarCombos() throws SQLException {
        cmbClasse.removeAllItems();
        for (ClasseConsumo c : new ClasseConsumoController().listar()) {
            cmbClasse.addItem(c);
        }
    }

    @Override
    protected Object[] linha(Tarifa x) {
        return new Object[]{x.getId(), x.getNomeClasse(), Formato.decimal(x.getValorKwh()),
                Formato.data(x.getVigenciaInicio()), x.getVigenciaFim() == null ? "vigente" : Formato.data(x.getVigenciaFim())};
    }

    @Override
    protected void preencherForm(Tarifa x) {
        selecionarItem(cmbClasse, c -> c.getId() == x.getIdClasse());
        txtValor.setText(Formato.decimal(x.getValorKwh()));
        txtInicio.setText(Formato.data(x.getVigenciaInicio()));
        txtFim.setText(Formato.data(x.getVigenciaFim()));
    }

    @Override
    protected void limparForm() {
        cmbClasse.setSelectedIndex(-1);
        txtValor.setText("");
        txtInicio.setText("");
        txtFim.setText("");
    }

    @Override
    protected Tarifa lerForm() {
        Tarifa x = new Tarifa();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        ClasseConsumo c = (ClasseConsumo) cmbClasse.getSelectedItem();
        x.setIdClasse(c == null ? 0 : c.getId());
        x.setValorKwh(Formato.parseDecimal(txtValor.getText(), "o valor do kWh"));
        x.setVigenciaInicio(Formato.parseDataObrigatoria(txtInicio.getText(), "o inicio da vigencia"));
        x.setVigenciaFim(Formato.parseData(txtFim.getText(), "O fim da vigencia"));
        return x;
    }
}
