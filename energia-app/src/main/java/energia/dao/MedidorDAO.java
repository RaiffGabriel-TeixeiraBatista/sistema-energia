package energia.dao;

import energia.model.Medidor;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedidorDAO {

    public List<Medidor> listar() throws SQLException {
        String sql = "SELECT m.id_medidor, m.id_unidade, m.numero_serie, m.data_instalacao, m.ativo, "
                + "u.logradouro, u.cidade "
                + "FROM medidor m JOIN unidade_consumidora u ON u.id_unidade = m.id_unidade "
                + "ORDER BY m.id_medidor";
        List<Medidor> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Medidor x = new Medidor();
                x.setId(rs.getInt("id_medidor"));
                x.setIdUnidade(rs.getInt("id_unidade"));
                x.setNumeroSerie(rs.getString("numero_serie"));
                x.setDataInstalacao(rs.getDate("data_instalacao").toLocalDate());
                x.setAtivo(rs.getBoolean("ativo"));
                x.setDescricaoUnidade("UC " + x.getIdUnidade() + " - " + rs.getString("logradouro") + ", " + rs.getString("cidade"));
                lista.add(x);
            }
        }
        return lista;
    }

    /**
     * Insere ou atualiza. Se o medidor for ativo, desativa antes os outros medidores da mesma unidade
     * (troca de medidor), tudo na mesma transacao.
     */
    public void salvar(Medidor m) throws SQLException {
        try (Connection c = Conexao.getConexao()) {
            c.setAutoCommit(false);
            try {
                if (m.isAtivo()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE medidor SET ativo = false WHERE id_unidade = ? AND id_medidor <> ?")) {
                        ps.setInt(1, m.getIdUnidade());
                        ps.setInt(2, m.getId());
                        ps.executeUpdate();
                    }
                }
                if (m.getId() == 0) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO medidor (id_unidade, numero_serie, data_instalacao, ativo) VALUES (?, ?, ?, ?)")) {
                        ps.setInt(1, m.getIdUnidade());
                        ps.setString(2, m.getNumeroSerie());
                        ps.setDate(3, Date.valueOf(m.getDataInstalacao()));
                        ps.setBoolean(4, m.isAtivo());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE medidor SET id_unidade = ?, numero_serie = ?, data_instalacao = ?, ativo = ? WHERE id_medidor = ?")) {
                        ps.setInt(1, m.getIdUnidade());
                        ps.setString(2, m.getNumeroSerie());
                        ps.setDate(3, Date.valueOf(m.getDataInstalacao()));
                        ps.setBoolean(4, m.isAtivo());
                        ps.setInt(5, m.getId());
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void inativar(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE medidor SET ativo = false WHERE id_medidor = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
