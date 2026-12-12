package energia.controller;

import energia.dao.ClienteDAO;
import energia.model.Cliente;
import energia.util.Formato;

import java.sql.SQLException;
import java.util.List;

public class ClienteController implements CrudController<Cliente> {

    private final ClienteDAO dao = new ClienteDAO();

    @Override
    public List<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    @Override
    public void salvar(Cliente x) throws SQLException {
        if (x.getNome() == null || x.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do cliente.");
        }
        if (!"F".equals(x.getTipoPessoa()) && !"J".equals(x.getTipoPessoa())) {
            throw new IllegalArgumentException("Selecione o tipo de pessoa.");
        }
        String doc = Formato.digitos(x.getCpfCnpj());
        if ("F".equals(x.getTipoPessoa()) && doc.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 digitos.");
        }
        if ("J".equals(x.getTipoPessoa()) && doc.length() != 14) {
            throw new IllegalArgumentException("O CNPJ deve ter 14 digitos.");
        }
        String email = Formato.vazioParaNull(x.getEmail());
        if (email != null && !email.contains("@")) {
            throw new IllegalArgumentException("E-mail invalido.");
        }
        x.setNome(x.getNome().trim());
        x.setCpfCnpj(doc);
        x.setEmail(email);
        x.setTelefone(Formato.vazioParaNull(x.getTelefone()));
        if (x.getId() == 0) {
            dao.inserir(x);
        } else {
            dao.atualizar(x);
        }
    }

    @Override
    public void inativar(Cliente x) throws SQLException {
        dao.inativar(x.getId());
    }
}
