package energia.controller;

import energia.dao.ContratoDAO;
import energia.model.Contrato;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ContratoController implements CrudController<Contrato> {

    public static final String ATIVOS = "ATIVOS";
    public static final String INATIVOS = "INATIVOS";
    public static final String TODOS = "TODOS";

    private final ContratoDAO dao = new ContratoDAO();
    private String filtro = ATIVOS;

    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    @Override
    public List<Contrato> listar() throws SQLException {
        if (INATIVOS.equals(filtro)) {
            return listarContratosInativos();
        }
        if (TODOS.equals(filtro)) {
            return dao.listarTodos();
        }
        return listarContratosAtivos();
    }

    public List<Contrato> listarContratosAtivos() throws SQLException {
        return dao.listarAtivos();
    }

    public List<Contrato> listarContratosInativos() throws SQLException {
        return dao.listarInativos();
    }

    /** criarContrato: so cria contratos novos; um contrato existente nao e editado (encerre e crie outro). */
    @Override
    public void salvar(Contrato x) throws SQLException {
        if (x.getId() != 0) {
            throw new IllegalArgumentException(
                    "Contrato existente nao pode ser alterado. Encerre-o e crie um novo (botao Novo).");
        }
        if (x.getIdUnidade() == 0) {
            throw new IllegalArgumentException("Selecione a unidade consumidora.");
        }
        if (x.getQtdKwhLote() == null || x.getQtdKwhLote().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade do lote (kWh) deve ser maior que zero.");
        }
        BigDecimal d = x.getPercentualDesconto();
        if (d == null || d.compareTo(BigDecimal.ZERO) < 0 || d.compareTo(new BigDecimal("100")) >= 0) {
            throw new IllegalArgumentException("O desconto deve estar entre 0 e menos de 100%.");
        }
        if (x.getDataInicio() == null) {
            throw new IllegalArgumentException("Informe a data de inicio.");
        }
        if (x.getDataFim() != null && x.getDataFim().isBefore(x.getDataInicio())) {
            throw new IllegalArgumentException("A data de fim nao pode ser antes do inicio.");
        }
        if (!dao.unidadeEstaAtiva(x.getIdUnidade())) {
            throw new IllegalArgumentException("A unidade consumidora esta inativa.");
        }
        if (dao.unidadeTemContratoAtivo(x.getIdUnidade())) {
            throw new IllegalArgumentException("Esta unidade ja possui um contrato ativo. Encerre-o antes de criar outro.");
        }
        dao.inserir(x);
    }

    /** encerrarContrato. */
    @Override
    public void inativar(Contrato x) throws SQLException {
        if (!"ATIVO".equals(x.getStatus())) {
            throw new IllegalArgumentException("Este contrato ja esta " + x.getStatus().toLowerCase() + ".");
        }
        dao.encerrar(x.getId());
    }
}
