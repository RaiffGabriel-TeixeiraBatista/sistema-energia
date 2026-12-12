package energia.dao;

import energia.model.UnidadeGeradora;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UnidadeGeradoraDAO {

    public List<UnidadeGeradora> listar() throws SQLException {
        String sql = "SELECT id_geradora, nome, tipo_fonte, potencia_kw, cidade, uf, status FROM unidade_geradora ORDER BY nome";
        List<UnidadeGeradora> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UnidadeGeradora x = new UnidadeGeradora();
                x.setId(rs.getInt("id_geradora"));
                x.setNome(rs.getString("nome"));
                x.setTipoFonte(rs.getString("tipo_fonte"));
                x.setPotenciaKw(rs.getBigDecimal("potencia_kw"));
                x.setCidade(rs.getString("cidade"));
                x.setUf(rs.getString("uf"));
                x.setStatus(rs.getString("status"));
                lista.add(x);
            }
        }
        return lista;
    }

    public void inserir(UnidadeGeradora x) throws SQLException {
        String sql = "INSERT INTO unidade_geradora (nome, tipo_fonte, potencia_kw, cidade, uf, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.executeUpdate();
        }
    }

    public void atualizar(UnidadeGeradora x) throws SQLException {
        String sql = "UPDATE unidade_geradora SET nome = ?, tipo_fonte = ?, potencia_kw = ?, cidade = ?, uf = ?, status = ? "
                + "WHERE id_geradora = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.setInt(7, x.getId());
            ps.executeUpdate();
        }
    }

    public void inativar(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE unidade_geradora SET status = 'INATIVA' WHERE id_geradora = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, UnidadeGeradora x) throws SQLException {
        ps.setString(1, x.getNome());
        ps.setString(2, x.getTipoFonte());
        ps.setBigDecimal(3, x.getPotenciaKw());
        ps.setString(4, x.getCidade());
        ps.setString(5, x.getUf());
        ps.setString(6, x.getStatus());
    }
}
