package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesEspecialidade {

    private ConectaPostgres banco;

    public OperacoesEspecialidade(ConectaPostgres banco) {
        this.banco = banco;
    }

    public void cadastrar() {
        String nome = Util.ler("Nome da especialidade:", "CADASTRAR ESPECIALIDADE");
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Cadastro cancelado.");
            return;
        }
        try {
            banco.stmt.executeUpdate("INSERT INTO especialidade (nome_especialidade) VALUES ('"
                    + Util.aspas(nome) + "')");
            Util.aviso("Especialidade cadastrada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT nome_especialidade FROM especialidade "
                    + "WHERE cod_especialidade = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("ESPECIALIDADE " + codigo + "\nNome: " + banco.rs.getString("nome_especialidade"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }

    public void alterar(int codigo) {
        String nome = Util.ler("Novo nome:", "ALTERAR ESPECIALIDADE");
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Alteracao cancelada.");
            return;
        }
        try {
            banco.stmt.executeUpdate("UPDATE especialidade SET nome_especialidade = '" + Util.aspas(nome)
                    + "' WHERE cod_especialidade = " + codigo);
            Util.aviso("Especialidade alterada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {
        int psicologos = Util.contar(banco, "SELECT COUNT(*) FROM psicologo_especialidade "
                + "WHERE fk_especialidade_cod_especialidade = " + codigo);
        String aviso = "";
        if (psicologos > 0) {
            aviso = psicologos + " psicologo(s) perderao esta especialidade.\n";
        }
        if (!Util.confirmar(aviso + "Deseja realmente excluir esta especialidade?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM especialidade WHERE cod_especialidade = " + codigo);
            Util.aviso("Especialidade excluida com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT cod_especialidade, nome_especialidade "
                    + "FROM especialidade ORDER BY nome_especialidade");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_especialidade") + " | "
                        + banco.rs.getString("nome_especialidade") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("ESPECIALIDADES", texto);
    }
}
