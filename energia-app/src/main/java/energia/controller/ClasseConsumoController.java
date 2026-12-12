package energia.controller;

import energia.dao.ClasseConsumoDAO;
import energia.model.ClasseConsumo;

import java.sql.SQLException;
import java.util.List;

public class ClasseConsumoController implements CrudController<ClasseConsumo> {

    private final ClasseConsumoDAO dao = new ClasseConsumoDAO();

    @Override
    public List<ClasseConsumo> listar() throws SQLException {
        return dao.listar();
    }

    @Override
    public void salvar(ClasseConsumo x) throws SQLException {
        if (x.getNome() == null || x.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome da classe.");
        }
        x.setNome(x.getNome().trim());
        if (x.getId() == 0) {
            dao.inserir(x);
        } else {
            dao.atualizar(x);
        }
    }

    @Override
    public void inativar(ClasseConsumo x) throws SQLException {
        dao.inativar(x.getId());
    }
}
