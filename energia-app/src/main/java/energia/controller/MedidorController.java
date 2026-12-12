package energia.controller;

import energia.dao.MedidorDAO;
import energia.model.Medidor;
import energia.util.Formato;

import java.sql.SQLException;
import java.util.List;

public class MedidorController implements CrudController<Medidor> {

    private final MedidorDAO dao = new MedidorDAO();

    @Override
    public List<Medidor> listar() throws SQLException {
        return dao.listar();
    }

    /** Ao salvar um medidor ativo, o medidor ativo anterior da mesma unidade e desativado (troca de medidor). */
    @Override
    public void salvar(Medidor x) throws SQLException {
        if (x.getIdUnidade() == 0) {
            throw new IllegalArgumentException("Selecione a unidade consumidora.");
        }
        if (Formato.vazioParaNull(x.getNumeroSerie()) == null) {
            throw new IllegalArgumentException("Informe o numero de serie.");
        }
        if (x.getDataInstalacao() == null) {
            throw new IllegalArgumentException("Informe a data de instalacao.");
        }
        x.setNumeroSerie(x.getNumeroSerie().trim());
        dao.salvar(x);
    }

    @Override
    public void inativar(Medidor x) throws SQLException {
        dao.inativar(x.getId());
    }
}
