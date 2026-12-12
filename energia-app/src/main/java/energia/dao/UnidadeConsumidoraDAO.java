package energia.dao;

import energia.model.UnidadeConsumidora;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UnidadeConsumidoraDAO {

    public List<UnidadeConsumidora> listar() throws SQLException {
        String sql = "SELECT u.id_unidade, u.id_cliente, u.id_classe, u.logradouro, u.cidade, u.uf, "
                + "u.saldo_excedente_kwh, u.status, cl.nome AS nome_cliente, cc.nome AS nome_classe "
                + "FROM unidade_consumidora u "
                + "JOIN cliente cl ON cl.id_cliente = u.id_cliente "
                + "JOIN classe_consumo cc ON cc.id_classe = u.id_classe "
                + "ORDER BY u.id_unidade";
        List<UnidadeConsumidora> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UnidadeConsumidora x = new UnidadeConsumidora();
                x.setId(rs.getInt("id_unidade"));
                x.setIdCliente(rs.getInt("id_cliente"));
                x.setIdClasse(rs.getInt("id_classe"));
                x.setLogradouro(rs.getString("logradouro"));
                x.setCidade(rs.getString("cidade"));
                x.setUf(rs.getString("uf"));
                x.setSaldoExcedenteKwh(rs.getBigDecimal("saldo_excedente_kwh"));
                x.setStatus(rs.getString("status"));
                x.setNomeCliente(rs.getString("nome_cliente"));
                x.setNomeClasse(rs.getString("nome_classe"));
                lista.add(x);
            }
        }
        return lista;
    }

    /** O saldo excedente nao e editado aqui: ele e atualizado pelas faturas. */
    public void inserir(UnidadeConsumidora x) throws SQLException {
        String sql = "INSERT INTO unidade_consumidora (id_cliente, id_classe, logradouro, cidade, uf, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.executeUpdate();
        }
    }

    public void atualizar(UnidadeConsumidora x) throws SQLException {
        String sql = "UPDATE unidade_consumidora SET id_cliente = ?, id_classe = ?, logradouro = ?, cidade = ?, "
                + "uf = ?, status = ? WHERE id_unidade = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.setInt(7, x.getId());
            ps.executeUpdate();
        }
    }

    public void inativar(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE unidade_consumidora SET status = 'INATIVA' WHERE id_unidade = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, UnidadeConsumidora x) throws SQLException {
        ps.setInt(1, x.getIdCliente());
        ps.setInt(2, x.getIdClasse());
        ps.setString(3, x.getLogradouro());
        ps.setString(4, x.getCidade());
        ps.setString(5, x.getUf());
        ps.setString(6, x.getStatus());
    }
}
