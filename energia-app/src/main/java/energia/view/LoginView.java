package energia.view;

import energia.controller.AuthController;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;

/** View: tela de login (CPF + senha). */
public class LoginView extends JFrame {

    private final AuthController controller = new AuthController();
    private final JTextField txtCpf = new JTextField(14);
    private final JPasswordField txtSenha = new JPasswordField(14);
    private final JButton btnEntrar = new JButton("Entrar");
    private final JButton btnPrimeiroAdmin = new JButton("Criar primeiro administrador");

    public LoginView() {
        super("Sistema de Energia - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("CPF:"), g);
        g.gridx = 1; p.add(txtCpf, g);
        g.gridx = 0; g.gridy = 1; p.add(new JLabel("Senha:"), g);
        g.gridx = 1; p.add(txtSenha, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        p.add(btnEntrar, g);
        g.gridy = 3; p.add(btnPrimeiroAdmin, g);

        setContentPane(p);
        getRootPane().setDefaultButton(btnEntrar);

        btnEntrar.addActionListener(e -> entrar());
        btnPrimeiroAdmin.addActionListener(e -> criarAdmin());
        atualizarBotaoPrimeiroAdmin();

        pack();
        setLocationRelativeTo(null);
    }

    /** O botao de criar admin so aparece enquanto nao existe nenhum administrador. */
    private void atualizarBotaoPrimeiroAdmin() {
        try {
            btnPrimeiroAdmin.setVisible(!controller.existeAlgumAdmin());
        } catch (SQLException ex) {
            btnPrimeiroAdmin.setVisible(false);
            erroBanco(ex);
        }
        pack();
    }

    private void entrar() {
        char[] senha = txtSenha.getPassword();
        try {
            controller.login(txtCpf.getText(), senha);
            new MenuPrincipalView().setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            erroBanco(ex);
        } finally {
            Arrays.fill(senha, '\0');
            txtSenha.setText("");
        }
    }

    private void criarAdmin() {
        JTextField nome = new JTextField(16);
        JTextField cpf = new JTextField(16);
        JPasswordField senha = new JPasswordField(16);
        JPasswordField conf = new JPasswordField(16);
        Object[] campos = {"Nome:", nome, "CPF:", cpf, "Senha (min. 6):", senha, "Confirmar senha:", conf};

        int op = JOptionPane.showConfirmDialog(this, campos, "Primeiro administrador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            controller.cadastrarAdmin(nome.getText(), cpf.getText(), senha.getPassword(), conf.getPassword());
            JOptionPane.showMessageDialog(this, "Administrador criado. Faca o login.");
            atualizarBotaoPrimeiroAdmin();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cadastro", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            erroBanco(ex);
        }
    }

    private void erroBanco(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro de banco de dados. Verifique o db.properties e se o PostgreSQL esta ligado.\n" + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
