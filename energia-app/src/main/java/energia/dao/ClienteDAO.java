package energia.dao;

import energia.model.Cliente;
import energia.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT id_cliente, nome, cpf_cnpj, tipo_pessoa, email, telefone, ativo FROM cliente ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente x = new Cliente();
                x.setId(rs.getInt("id_cliente"));
                x.setNome(rs.getString("nome"));
                x.setCpfCnpj(rs.getString("cpf_cnpj"));
                x.setTipoPessoa(rs.getString("tipo_pessoa"));
                x.setEmail(rs.getString("email"));
                x.setTelefone(rs.getString("telefone"));
                x.setAtivo(rs.getBoolean("ativo"));
                lista.add(x);
            }
        }
        return lista;
    }

    public Cliente buscarPorCpfCnpj(String cpfCnpj) throws SQLException {
        for (Cliente x : listar()) {
            if (x.getCpfCnpj().equals(cpfCnpj)) {
                return x;
            }
        }
        return null;
    }

    public void inserir(Cliente x) throws SQLException {
        String sql = "INSERT INTO cliente (nome, cpf_cnpj, tipo_pessoa, email, telefone, ativo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.executeUpdate();
        }
    }

    public void atualizar(Cliente x) throws SQLException {
        String sql = "UPDATE cliente SET nome = ?, cpf_cnpj = ?, tipo_pessoa = ?, email = ?, telefone = ?, ativo = ? WHERE id_cliente = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, x);
            ps.setInt(7, x.getId());
            ps.executeUpdate();
        }
    }

    public void inativar(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("UPDATE cliente SET ativo = false WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Cliente x) throws SQLException {
        ps.setString(1, x.getNome());
        ps.setString(2, x.getCpfCnpj());
        ps.setString(3, x.getTipoPessoa());
        ps.setString(4, x.getEmail());
        ps.setString(5, x.getTelefone());
        ps.setBoolean(6, x.isAtivo());
    }
}
