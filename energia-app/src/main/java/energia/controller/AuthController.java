package energia.controller;

import energia.dao.AdminDAO;
import energia.model.Admin;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

/** Controller: regras de login e gestao de administradores. */
public class AuthController {

    private final AdminDAO dao = new AdminDAO();

    /** Admin logado na sessao atual (null se ninguem logou). */
    private static Admin adminLogado;

    public static Admin getAdminLogado() {
        return adminLogado;
    }

    public static void logout() {
        adminLogado = null;
    }

    /** Remove tudo que nao for digito do CPF. */
    public static String somenteDigitos(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    /** Retorna o admin se CPF e senha conferem e ele esta ativo; lanca excecao com a mensagem do erro caso contrario. */
    public Admin login(String cpf, char[] senha) throws SQLException {
        String c = somenteDigitos(cpf);
        if (c.length() != 11 || senha == null || senha.length == 0) {
            throw new IllegalArgumentException("Informe o CPF (11 digitos) e a senha.");
        }
        Admin a = dao.buscarPorCpf(c);
        // mesma mensagem para CPF inexistente e senha errada (nao revela qual deles falhou)
        if (a == null || !BCrypt.checkpw(new String(senha), a.getSenhaHash())) {
            throw new IllegalArgumentException("CPF ou senha invalidos.");
        }
        if (!a.isAtivo()) {
            throw new IllegalArgumentException("Este administrador esta desativado.");
        }
        adminLogado = a;
        return a;
    }

    public boolean existeAlgumAdmin() throws SQLException {
        return dao.existeAlgumAdmin();
    }

    public void cadastrarAdmin(String nome, String cpf, char[] senha, char[] confirmacao) throws SQLException {
        String c = somenteDigitos(cpf);
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome.");
        }
        if (c.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 digitos.");
        }
        if (senha == null || senha.length < 6) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
        }
        if (!new String(senha).equals(new String(confirmacao))) {
            throw new IllegalArgumentException("A confirmacao da senha nao confere.");
        }
        if (dao.buscarPorCpf(c) != null) {
            throw new IllegalArgumentException("Ja existe um administrador com este CPF.");
        }
        Admin a = new Admin();
        a.setNome(nome.trim());
        a.setCpf(c);
        a.setSenhaHash(BCrypt.hashpw(new String(senha), BCrypt.gensalt()));
        dao.inserir(a);
    }

    public void trocarSenha(Admin admin, char[] senhaAtual, char[] novaSenha) throws SQLException {
        if (!BCrypt.checkpw(new String(senhaAtual), admin.getSenhaHash())) {
            throw new IllegalArgumentException("Senha atual incorreta.");
        }
        if (novaSenha == null || novaSenha.length < 6) {
            throw new IllegalArgumentException("A nova senha deve ter pelo menos 6 caracteres.");
        }
        String hash = BCrypt.hashpw(new String(novaSenha), BCrypt.gensalt());
        dao.atualizarSenha(admin.getId(), hash);
        admin.setSenhaHash(hash);
    }

    public void desativarAdmin(int idAdmin) throws SQLException {
        if (adminLogado != null && adminLogado.getId() == idAdmin) {
            throw new IllegalArgumentException("Voce nao pode desativar o proprio usuario.");
        }
        dao.alterarAtivo(idAdmin, false);
    }
}
