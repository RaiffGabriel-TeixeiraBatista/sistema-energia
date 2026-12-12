package energia.controller;

import energia.dao.UnidadeGeradoraDAO;
import energia.model.UnidadeGeradora;
import energia.util.Formato;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class UnidadeGeradoraController implements CrudController<UnidadeGeradora> {

    private final UnidadeGeradoraDAO dao = new UnidadeGeradoraDAO();

    @Override
    public List<UnidadeGeradora> listar() throws SQLException {
        return dao.listar();
    }

    @Override
    public void salvar(UnidadeGeradora x) throws SQLException {
        if (Formato.vazioParaNull(x.getNome()) == null) {
            throw new IllegalArgumentException("Informe o nome da usina.");
        }
        if (x.getTipoFonte() == null) {
            throw new IllegalArgumentException("Selecione o tipo de fonte.");
        }
        if (x.getPotenciaKw() == null || x.getPotenciaKw().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A potencia deve ser maior que zero.");
        }
        String uf = x.getUf() == null ? "" : x.getUf().trim().toUpperCase();
        if (!uf.isEmpty() && !uf.matches("[A-Z]{2}")) {
            throw new IllegalArgumentException("A UF deve ter 2 letras.");
        }
        x.setUf(uf.isEmpty() ? null : uf);
        x.setNome(x.getNome().trim());
        x.setCidade(Formato.vazioParaNull(x.getCidade()));
        if (x.getId() == 0) {
            dao.inserir(x);
        } else {
            dao.atualizar(x);
        }
    }

    @Override
    public void inativar(UnidadeGeradora x) throws SQLException {
        dao.inativar(x.getId());
    }
}
