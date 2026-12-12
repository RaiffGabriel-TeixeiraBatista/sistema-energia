package energia.controller;

import energia.dao.TarifaDAO;
import energia.model.Tarifa;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TarifaController implements CrudController<Tarifa> {

    private final TarifaDAO dao = new TarifaDAO();

    @Override
    public List<Tarifa> listar() throws SQLException {
        return dao.listar();
    }

    /** Nova tarifa encerra automaticamente a anterior da mesma classe que ainda estava vigente. */
    @Override
    public void salvar(Tarifa x) throws SQLException {
        if (x.getIdClasse() == 0) {
            throw new IllegalArgumentException("Selecione a classe de consumo.");
        }
        if (x.getValorKwh() == null || x.getValorKwh().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do kWh deve ser maior que zero.");
        }
        if (x.getVigenciaInicio() == null) {
            throw new IllegalArgumentException("Informe o inicio da vigencia.");
        }
        if (x.getVigenciaFim() != null && x.getVigenciaFim().isBefore(x.getVigenciaInicio())) {
            throw new IllegalArgumentException("O fim da vigencia nao pode ser antes do inicio.");
        }
        if (x.getId() == 0) {
            dao.inserir(x);
        } else {
            dao.atualizar(x);
        }
    }

    /** Aqui "inativar" significa encerrar a vigencia da tarifa. */
    @Override
    public void inativar(Tarifa x) throws SQLException {
        dao.encerrarVigencia(x.getId());
    }
}
