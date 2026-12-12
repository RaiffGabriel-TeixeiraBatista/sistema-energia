package energia.controller;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato dos controllers de cadastro.
 * salvar(): insere se o id for 0, senao atualiza. Lanca IllegalArgumentException com a mensagem de validacao.
 */
public interface CrudController<T> {

    List<T> listar() throws SQLException;

    void salvar(T obj) throws SQLException;

    void inativar(T obj) throws SQLException;
}
