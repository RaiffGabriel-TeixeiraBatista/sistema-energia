package energia.view;

import energia.controller.ContratoController;
import energia.controller.UnidadeConsumidoraController;
import energia.model.Contrato;
import energia.model.UnidadeConsumidora;
import energia.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Frame;
import java.sql.SQLException;
import java.time.LocalDate;

public class ContratoView extends CadastroView<Contrato> {

    private final JComboBox<UnidadeConsumidora> cmbUnidade = new JComboBox<>();
    private final JTextField txtLote = new JTextField(10);
    private final JTextField txtDesconto = new JTextField(6);
    private final JTextField txtInicio = new JTextField(10);
    private final JTextField txtFim = new JTextField(10);
    private final JTextField txtStatus = new JTextField(10);
    private final JComboBox<String> cmbFiltro = new JComboBox<>(new String[]{"Ativos", "Inativos", "Todos"});

    public ContratoView(Frame owner) {
        super(owner, "Contratos de lote", new ContratoController(),
                new String[]{"ID", "Cliente", "Unidade consumidora", "Lote (kWh)", "Desconto (%)", "Inicio", "Fim", "Status"});
        btnInativar.setText("Encerrar contrato");
        txtStatus.setEditable(false);

        adicionarNoTopo(new JLabel("Mostrar:"));
        adicionarNoTopo(cmbFiltro);

        addCampo("Unidade consumidora:", cmbUnidade);
        addCampo("Lote contratado (kWh):", txtLote);
        addCampo("Desconto sobre a tarifa (%):", txtDesconto);
        addCampo("Inicio (dd/mm/aaaa):", txtInicio);
        addCampo("Fim previsto (opcional):", txtFim);
        addCampo("Status:", txtStatus);
        iniciar();

        // o filtro so passa a valer depois que a tela abriu
        cmbFiltro.addActionListener(e -> {
            String f = ContratoController.ATIVOS;
            if (cmbFiltro.getSelectedIndex() == 1) {
                f = ContratoController.INATIVOS;
            } else if (cmbFiltro.getSelectedIndex() == 2) {
                f = ContratoController.TODOS;
            }
            ((ContratoController) controller).setFiltro(f);
            recarregar();
        });
    }

    @Override
    protected void carregarCombos() throws SQLException {
        cmbUnidade.removeAllItems();
        for (UnidadeConsumidora u : new UnidadeConsumidoraController().listar()) {
            cmbUnidade.addItem(u);
        }
    }

    @Override
    protected Object[] linha(Contrato x) {
        return new Object[]{x.getId(), x.getNomeCliente(), x.getDescricaoUnidade(), Formato.decimal(x.getQtdKwhLote()),
                Formato.decimal(x.getPercentualDesconto()), Formato.data(x.getDataInicio()), Formato.data(x.getDataFim()),
                x.getStatus()};
    }

    @Override
    protected void preencherForm(Contrato x) {
        selecionarItem(cmbUnidade, u -> u.getId() == x.getIdUnidade());
        txtLote.setText(Formato.decimal(x.getQtdKwhLote()));
        txtDesconto.setText(Formato.decimal(x.getPercentualDesconto()));
        txtInicio.setText(Formato.data(x.getDataInicio()));
        txtFim.setText(Formato.data(x.getDataFim()));
        txtStatus.setText(x.getStatus());
    }

    @Override
    protected void limparForm() {
        cmbUnidade.setSelectedIndex(-1);
        txtLote.setText("");
        txtDesconto.setText("");
        txtInicio.setText(Formato.data(LocalDate.now()));
        txtFim.setText("");
        txtStatus.setText("ATIVO");
    }

    @Override
    protected Contrato lerForm() {
        Contrato x = new Contrato();
        if (selecionado() != null) {
            x.setId(selecionado().getId());
        }
        UnidadeConsumidora u = (UnidadeConsumidora) cmbUnidade.getSelectedItem();
        x.setIdUnidade(u == null ? 0 : u.getId());
        x.setQtdKwhLote(Formato.parseDecimal(txtLote.getText(), "o lote em kWh"));
        x.setPercentualDesconto(Formato.parseDecimal(txtDesconto.getText(), "o desconto"));
        x.setDataInicio(Formato.parseDataObrigatoria(txtInicio.getText(), "a data de inicio"));
        x.setDataFim(Formato.parseData(txtFim.getText(), "A data de fim"));
        return x;
    }
}
