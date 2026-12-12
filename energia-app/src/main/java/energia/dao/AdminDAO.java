package energia.dao;

import energia.model.Admin;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** DAO: acesso a tabela usuario_admin. */
public class AdminDAO {

    public Admin buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT id_admin, nome, cpf, senha_hash, ativo FROM usuario_admin WHERE cpf = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(rs.getInt("id_admin"), rs.getString("nome"), rs.getString("cpf"),
                            rs.getString("senha_hash"), rs.getBoolean("ativo"));
                }
                return null;
            }
        }
    }

    public boolean existeAlgumAdmin() throws SQLException {
        String sql = "SELECT 1 FROM usuario_admin LIMIT 1";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    public void inserir(Admin a) throws SQLException {
        String sql = "INSERT INTO usuario_admin (nome, cpf, senha_hash) VALUES (?, ?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNome());
            ps.setString(2, a.getCpf());
            ps.setString(3, a.getSenhaHash());
            ps.executeUpdate();
        }
    }

    public void atualizarSenha(int idAdmin, String novoHash) throws SQLException {
        String sql = "UPDATE usuario_admin SET senha_hash = ? WHERE id_admin = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, novoHash);
            ps.setInt(2, idAdmin);
            ps.executeUpdate();
        }
    }

    public void alterarAtivo(int idAdmin, boolean ativo) throws SQLException {
        String sql = "UPDATE usuario_admin SET ativo = ? WHERE id_admin = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, idAdmin);
            ps.executeUpdate();
        }
    }
}
