package energia.controller;

import energia.dao.UnidadeConsumidoraDAO;
import energia.model.UnidadeConsumidora;
import energia.util.Formato;

import java.sql.SQLException;
import java.util.List;

public class UnidadeConsumidoraController implements CrudController<UnidadeConsumidora> {

    private final UnidadeConsumidoraDAO dao = new UnidadeConsumidoraDAO();

    @Override
    public List<UnidadeConsumidora> listar() throws SQLException {
        return dao.listar();
    }

    @Override
    public void salvar(UnidadeConsumidora x) throws SQLException {
        if (x.getIdCliente() == 0) {
            throw new IllegalArgumentException("Selecione o cliente.");
        }
        if (x.getIdClasse() == 0) {
            throw new IllegalArgumentException("Selecione a classe de consumo.");
        }
        if (Formato.vazioParaNull(x.getLogradouro()) == null) {
            throw new IllegalArgumentException("Informe o logradouro.");
        }
        if (Formato.vazioParaNull(x.getCidade()) == null) {
            throw new IllegalArgumentException("Informe a cidade.");
        }
        String uf = x.getUf() == null ? "" : x.getUf().trim().toUpperCase();
        if (!uf.matches("[A-Z]{2}")) {
            throw new IllegalArgumentException("A UF deve ter 2 letras.");
        }
        x.setUf(uf);
        x.setLogradouro(x.getLogradouro().trim());
        x.setCidade(x.getCidade().trim());
        if (x.getId() == 0) {
            dao.inserir(x);
        } else {
            dao.atualizar(x);
        }
    }

    @Override
    public void inativar(UnidadeConsumidora x) throws SQLException {
        dao.inativar(x.getId());
    }
}
