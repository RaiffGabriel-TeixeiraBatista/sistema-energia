package energia.view;

import energia.controller.AuthController;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

/** View: janela principal do admin (menus; as telas de cada modulo serao adicionadas nos proximos passos). */
public class MenuPrincipalView extends JFrame {

    public MenuPrincipalView() {
        super("Sistema de Energia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        String nome = AuthController.getAdminLogado().getNome();
        add(new JLabel("Bem-vindo, " + nome, SwingConstants.CENTER));

        JMenuBar barra = new JMenuBar();
        JMenu cadastros = new JMenu("Cadastros");
        cadastros.add(itemAbrir("Clientes", () -> new ClienteView(this).setVisible(true)));
        cadastros.add(itemAbrir("Unidades consumidoras", () -> new UnidadeConsumidoraView(this).setVisible(true)));
        cadastros.add(itemAbrir("Medidores", () -> new MedidorView(this).setVisible(true)));
        cadastros.add(itemAbrir("Classes de consumo", () -> new ClasseConsumoView(this).setVisible(true)));
        cadastros.add(itemAbrir("Tarifas", () -> new TarifaView(this).setVisible(true)));
        cadastros.add(itemAbrir("Unidades geradoras", () -> new UnidadeGeradoraView(this).setVisible(true)));
        barra.add(cadastros);
        JMenu contratos = new JMenu("Contratos");
        contratos.add(itemAbrir("Contratos de lote", () -> new ContratoView(this).setVisible(true)));
        barra.add(contratos);
        barra.add(menuEmBreve("Leituras e Faturas"));
        barra.add(menuEmBreve("Geracao e Sobra"));

        JMenu conta = new JMenu("Conta");
        JMenuItem sair = new JMenuItem("Sair");
        sair.addActionListener(e -> {
            AuthController.logout();
            new LoginView().setVisible(true);
            dispose();
        });
        conta.add(sair);
        barra.add(conta);

        setJMenuBar(barra);
    }

    private JMenuItem itemAbrir(String titulo, Runnable acao) {
        JMenuItem item = new JMenuItem(titulo);
        item.addActionListener(e -> acao.run());
        return item;
    }

    private JMenu menuEmBreve(String titulo) {
        JMenu m = new JMenu(titulo);
        JMenuItem item = new JMenuItem("Em breve");
        item.addActionListener(e -> JOptionPane.showMessageDialog(this, titulo + ": sera implementado no proximo passo."));
        m.add(item);
        return m;
    }
}
