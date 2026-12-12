package energia.view;

import energia.controller.CrudController;
import energia.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tela base de cadastro: tabela + formulario + botoes Novo/Salvar/Inativar.
 * Cada cadastro estende esta classe, monta seus campos no construtor e chama iniciar() no final.
 */
public abstract class CadastroView<T> extends JDialog {

    protected final CrudController<T> controller;
    protected final JButton btnInativar = new JButton("Inativar");

    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JPanel form = new JPanel(new GridBagLayout());
    private final JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final List<T> itens = new ArrayList<>();
    private T selecionado;
    private int linhaForm = 0;

    protected CadastroView(Frame owner, String titulo, CrudController<T> controller, String[] colunas) {
        super(owner, titulo, true);
        this.controller = controller;

        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int i = tabela.getSelectedRow();
            if (i >= 0 && i < itens.size()) {
                selecionado = itens.get(i);
                preencherForm(selecionado);
            }
        });

        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        btnNovo.addActionListener(e -> novo());
        btnSalvar.addActionListener(e -> salvar());
        btnInativar.addActionListener(e -> inativar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnInativar);

        JPanel sul = new JPanel(new BorderLayout());
        sul.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sul.add(form, BorderLayout.CENTER);
        sul.add(botoes, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(900, 620));
    }

    // ---- o que cada cadastro precisa informar ----

    protected abstract Object[] linha(T t);

    protected abstract void preencherForm(T t);

    protected abstract void limparForm();

    /** Le o formulario e devolve o objeto (usar selecionado() para copiar o id ao editar). Lanca IllegalArgumentException se invalido. */
    protected abstract T lerForm();

    /** Carrega listas de combos (ex.: clientes, classes). */
    protected void carregarCombos() throws SQLException {
    }

    // ---- recursos para as subclasses ----

    protected T selecionado() {
        return selecionado;
    }

    /** Adiciona um componente (ex.: filtro) na faixa acima da tabela. */
    protected void adicionarNoTopo(JComponent c) {
        topo.add(c);
    }

    protected void addCampo(String rotulo, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = linhaForm++;
        g.insets = new Insets(3, 4, 3, 4);
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(rotulo), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(campo, g);
    }

    protected static <E> void selecionarItem(JComboBox<E> combo, Predicate<E> criterio) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (criterio.test(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    protected void iniciar() {
        try {
            carregarCombos();
        } catch (SQLException ex) {
            erro(ex);
        }
        recarregar();
        novo();
        pack();
        setLocationRelativeTo(getOwner());
    }

    // ---- acoes ----

    protected void recarregar() {
        try {
            itens.clear();
            itens.addAll(controller.listar());
            modelo.setRowCount(0);
            for (T t : itens) {
                modelo.addRow(linha(t));
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void novo() {
        tabela.clearSelection();
        selecionado = null;
        limparForm();
    }

    private void salvar() {
        try {
            controller.salvar(lerForm());
            recarregar();
            novo();
            JOptionPane.showMessageDialog(this, "Salvo com sucesso.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void inativar() {
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela.", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int op = JOptionPane.showConfirmDialog(this, "Confirma a acao \"" + btnInativar.getText() + "\" para o item selecionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.inativar(selecionado);
            recarregar();
            novo();
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, Formato.mensagemSql(ex), "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
