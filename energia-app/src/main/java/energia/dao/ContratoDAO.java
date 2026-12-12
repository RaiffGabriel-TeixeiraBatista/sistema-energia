package energia.dao;

import energia.model.Contrato;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ContratoDAO {

    private static final String SELECT = "SELECT k.id_contrato, k.id_unidade, k.qtd_kwh_lote, k.percentual_desconto, "
            + "k.data_inicio, k.data_fim, k.status, u.logradouro, u.cidade, cl.nome AS nome_cliente "
            + "FROM contrato k "
            + "JOIN unidade_consumidora u ON u.id_unidade = k.id_unidade "
            + "JOIN cliente cl ON cl.id_cliente = u.id_cliente ";

    public List<Contrato> listarAtivos() throws SQLException {
        return consultar("WHERE k.status = 'ATIVO' ORDER BY k.id_contrato");
    }

    /** Contratos ENCERRADO ou CANCELADO. */
    public List<Contrato> listarInativos() throws SQLException {
        return consultar("WHERE k.status IN ('ENCERRADO', 'CANCELADO') ORDER BY k.id_contrato DESC");
    }

    public List<Contrato> listarTodos() throws SQLException {
        return consultar("ORDER BY k.id_contrato DESC");
    }

    private List<Contrato> consultar(String complemento) throws SQLException {
        List<Contrato> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(SELECT + complemento);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Contrato x = new Contrato();
                x.setId(rs.getInt("id_contrato"));
                x.setIdUnidade(rs.getInt("id_unidade"));
                x.setQtdKwhLote(rs.getBigDecimal("qtd_kwh_lote"));
                x.setPercentualDesconto(rs.getBigDecimal("percentual_desconto"));
                x.setDataInicio(rs.getDate("data_inicio").toLocalDate());
                Date fim = rs.getDate("data_fim");
                x.setDataFim(fim == null ? null : fim.toLocalDate());
                x.setStatus(rs.getString("status"));
                x.setDescricaoUnidade("UC " + x.getIdUnidade() + " - " + rs.getString("logradouro") + ", " + rs.getString("cidade"));
                x.setNomeCliente(rs.getString("nome_cliente"));
                lista.add(x);
            }
        }
        return lista;
    }

    public boolean unidadeTemContratoAtivo(int idUnidade) throws SQLException {
        String sql = "SELECT 1 FROM contrato WHERE id_unidade = ? AND status = 'ATIVO'";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUnidade);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean unidadeEstaAtiva(int idUnidade) throws SQLException {
        String sql = "SELECT 1 FROM unidade_consumidora WHERE id_unidade = ? AND status = 'ATIVA'";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUnidade);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void inserir(Contrato x) throws SQLException {
        String sql = "INSERT INTO contrato (id_unidade, qtd_kwh_lote, percentual_desconto, data_inicio, data_fim, status) "
                + "VALUES (?, ?, ?, ?, ?, 'ATIVO')";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, x.getIdUnidade());
            ps.setBigDecimal(2, x.getQtdKwhLote());
            ps.setBigDecimal(3, x.getPercentualDesconto());
            ps.setDate(4, Date.valueOf(x.getDataInicio()));
            if (x.getDataFim() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(x.getDataFim()));
            }
            ps.executeUpdate();
        }
    }

    /** Encerra o contrato: status ENCERRADO e data_fim = hoje (ou a data de inicio, se ainda nao comecou). */
    public void encerrar(int idContrato) throws SQLException {
        String sql = "UPDATE contrato SET status = 'ENCERRADO', data_fim = GREATEST(data_inicio, CURRENT_DATE) "
                + "WHERE id_contrato = ? AND status = 'ATIVO'";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idContrato);
            ps.executeUpdate();
        }
    }
}
