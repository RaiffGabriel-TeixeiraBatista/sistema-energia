package energia.util;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Conversoes e mensagens usadas pelas telas e controllers. */
public class Formato {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formato() {
    }

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    /** Converte dd/mm/aaaa; texto vazio retorna null. */
    public static LocalDate parseData(String s, String campo) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(campo + " invalida. Use o formato dd/mm/aaaa.");
        }
    }

    public static LocalDate parseDataObrigatoria(String s, String campo) {
        LocalDate d = parseData(s, campo);
        if (d == null) {
            throw new IllegalArgumentException("Informe " + campo + ".");
        }
        return d;
    }

    public static BigDecimal parseDecimal(String s, String campo) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe " + campo + ".");
        }
        try {
            return new BigDecimal(s.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " invalido(a).");
        }
    }

    public static String decimal(BigDecimal b) {
        return b == null ? "" : b.toPlainString();
    }

    public static String digitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    public static String vazioParaNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    /** Traduz erros comuns do PostgreSQL para mensagens amigaveis. */
    public static String mensagemSql(SQLException e) {
        String estado = e.getSQLState();
        if ("23505".equals(estado)) {
            return "Ja existe um registro com esse valor (campo unico repetido, ex.: CPF/CNPJ, numero de serie).";
        }
        if ("23503".equals(estado)) {
            return "Este registro esta ligado a outros dados e nao pode ser alterado assim.";
        }
        if ("23514".equals(estado)) {
            return "Algum valor viola uma regra do banco (ex.: numero negativo ou zero).";
        }
        return "Erro de banco de dados. Verifique o db.properties e se o PostgreSQL esta ligado.\n" + e.getMessage();
    }
}
