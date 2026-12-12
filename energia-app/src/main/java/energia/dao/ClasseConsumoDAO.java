package energia.dao;

import energia.model.ClasseConsumo;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClasseConsumoDAO {

    public List<ClasseConsumo> listar() throws SQLException {
        String sql = "SELECT id_classe, nome, ativo FROM classe_consumo ORDER BY nome";
        List<ClasseConsumo> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ClasseConsumo x = new ClasseConsumo();
                x.setId(rs.getInt("id_classe"));
                x.setNome(rs.getString("nome"));
                x.setAtivo(rs.getBoolean("ativo"));
                lista.add(x);
            }
        }
        return lista;
    }

    public void inserir(ClasseConsumo x) throws SQLException {
        String sql = "INSERT INTO classe_consumo (nome, ativo) VALUES (?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, x.getNome());
            ps.setBoolean(2, x.isAtivo());
            ps.executeUpdate();
        }
    }

    public void atualizar(ClasseConsumo x) throws SQLException {
        String sql = "UPDATE classe_consumo SET nome = ?, ativo = ? WHERE id_classe = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, x.getNome());
            ps.setBoolean(2, x.isAtivo());
            ps.setInt(3, x.getId());
            ps.executeUpdate();
        }
    }

    public void inativar(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE classe_consumo SET ativo = false WHERE id_classe = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
