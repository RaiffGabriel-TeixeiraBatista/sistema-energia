package energia.dao;

import energia.model.Tarifa;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TarifaDAO {

    public List<Tarifa> listar() throws SQLException {
        String sql = "SELECT t.id_tarifa, t.id_classe, t.valor_kwh, t.vigencia_inicio, t.vigencia_fim, cc.nome AS nome_classe "
                + "FROM tarifa t JOIN classe_consumo cc ON cc.id_classe = t.id_classe "
                + "ORDER BY cc.nome, t.vigencia_inicio DESC";
        List<Tarifa> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tarifa x = new Tarifa();
                x.setId(rs.getInt("id_tarifa"));
                x.setIdClasse(rs.getInt("id_classe"));
                x.setValorKwh(rs.getBigDecimal("valor_kwh"));
                x.setVigenciaInicio(rs.getDate("vigencia_inicio").toLocalDate());
                Date fim = rs.getDate("vigencia_fim");
                x.setVigenciaFim(fim == null ? null : fim.toLocalDate());
                x.setNomeClasse(rs.getString("nome_classe"));
                lista.add(x);
            }
        }
        return lista;
    }

    /** Nova tarifa: encerra (um dia antes) a tarifa anterior ainda vigente da mesma classe, na mesma transacao. */
    public void inserir(Tarifa t) throws SQLException {
        try (Connection c = Conexao.getConexao()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE tarifa SET vigencia_fim = ? WHERE id_classe = ? AND vigencia_fim IS NULL AND vigencia_inicio < ?")) {
                    ps.setDate(1, Date.valueOf(t.getVigenciaInicio().minusDays(1)));
                    ps.setInt(2, t.getIdClasse());
                    ps.setDate(3, Date.valueOf(t.getVigenciaInicio()));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO tarifa (id_classe, valor_kwh, vigencia_inicio, vigencia_fim) VALUES (?, ?, ?, ?)")) {
                    preencher(ps, t);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void atualizar(Tarifa t) throws SQLException {
        String sql = "UPDATE tarifa SET id_classe = ?, valor_kwh = ?, vigencia_inicio = ?, vigencia_fim = ? WHERE id_tarifa = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, t);
            ps.setInt(5, t.getId());
            ps.executeUpdate();
        }
    }

    /** "Inativar" uma tarifa = encerrar a vigencia hoje (ou no inicio, se ela ainda nao comecou). */
    public void encerrarVigencia(int id) throws SQLException {
        String sql = "UPDATE tarifa SET vigencia_fim = GREATEST(vigencia_inicio, CURRENT_DATE) "
                + "WHERE id_tarifa = ? AND vigencia_fim IS NULL";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Tarifa t) throws SQLException {
        ps.setInt(1, t.getIdClasse());
        ps.setBigDecimal(2, t.getValorKwh());
        ps.setDate(3, Date.valueOf(t.getVigenciaInicio()));
        if (t.getVigenciaFim() == null) {
            ps.setNull(4, java.sql.Types.DATE);
        } else {
            ps.setDate(4, Date.valueOf(t.getVigenciaFim()));
        }
    }
}
