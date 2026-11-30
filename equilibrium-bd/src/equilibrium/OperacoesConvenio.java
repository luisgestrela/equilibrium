package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesConvenio {

    private ConectaPostgres banco;

    public OperacoesConvenio(ConectaPostgres banco) {
        this.banco = banco;
    }

    public void cadastrar() {
        String titulo = "CADASTRAR CONVENIO";
        String nome = Util.ler("Nome do convenio:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Cadastro cancelado.");
            return;
        }
        double cobertura = Util.lerDecimal("Percentual de cobertura (0 a 100):", titulo);
        if (cobertura < 0 || cobertura > 100) {
            Util.aviso("A cobertura deve estar entre 0 e 100. Cadastro cancelado.");
            return;
        }
        try {
            banco.stmt.executeUpdate("INSERT INTO convenio (nome_convenio, porcentagem_cobertura) VALUES ('"
                    + Util.aspas(nome) + "', " + cobertura + ")");
            Util.aviso("Convenio cadastrado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT nome_convenio, porcentagem_cobertura, status_convenio "
                    + "FROM convenio WHERE cod_convenio = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("CONVENIO " + codigo
                        + "\nNome: " + banco.rs.getString("nome_convenio")
                        + "\nCobertura: " + banco.rs.getString("porcentagem_cobertura") + "%"
                        + "\nStatus: " + banco.rs.getString("status_convenio"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }

    public void alterar(int codigo) {
        String titulo = "ALTERAR CONVENIO";
        String nome = Util.ler("Novo nome:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Alteracao cancelada.");
            return;
        }
        double cobertura = Util.lerDecimal("Nova cobertura (0 a 100):", titulo);
        if (cobertura < 0 || cobertura > 100) {
            Util.aviso("A cobertura deve estar entre 0 e 100. Alteracao cancelada.");
            return;
        }
        int opcaoStatus = Util.lerInteiro("Status:\n1-ATIVO\n2-INATIVO", titulo);
        if (opcaoStatus != 1 && opcaoStatus != 2) {
            Util.aviso("Status invalido. Alteracao cancelada.");
            return;
        }
        String status = "ATIVO";
        if (opcaoStatus == 2) {
            status = "INATIVO";
        }
        try {
            banco.stmt.executeUpdate("UPDATE convenio SET nome_convenio = '" + Util.aspas(nome)
                    + "', porcentagem_cobertura = " + cobertura
                    + ", status_convenio = '" + status + "' WHERE cod_convenio = " + codigo);
            Util.aviso("Convenio alterado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {

        int pacientes = Util.contar(banco, "SELECT COUNT(*) FROM paciente WHERE fk_convenio_cod_convenio = " + codigo);
        String aviso = "";
        if (pacientes > 0) {
            aviso = pacientes + " paciente(s) deste convenio passarao a ser particulares.\n";
        }
        if (!Util.confirmar(aviso + "Deseja realmente excluir este convenio?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM convenio WHERE cod_convenio = " + codigo);
            Util.aviso("Convenio excluido com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT cod_convenio, nome_convenio, porcentagem_cobertura, status_convenio "
                    + "FROM convenio ORDER BY nome_convenio");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_convenio") + " | "
                        + banco.rs.getString("nome_convenio") + " | "
                        + banco.rs.getString("porcentagem_cobertura") + "% | "
                        + banco.rs.getString("status_convenio") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("CONVENIOS", texto);
    }
}
