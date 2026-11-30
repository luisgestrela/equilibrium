package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesSala {

    private ConectaPostgres banco;

    public OperacoesSala(ConectaPostgres banco) {
        this.banco = banco;
    }

    public void cadastrar() {
        String nome = Util.ler("Nome da sala:", "CADASTRAR SALA");
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Cadastro cancelado.");
            return;
        }
        try {
            banco.stmt.executeUpdate("INSERT INTO sala (nome_sala) VALUES ('" + Util.aspas(nome) + "')");
            Util.aviso("Sala cadastrada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT nome_sala, status_sala FROM sala WHERE cod_sala = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("SALA " + codigo
                        + "\nNome: " + banco.rs.getString("nome_sala")
                        + "\nStatus: " + banco.rs.getString("status_sala"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }

    public void alterar(int codigo) {
        String titulo = "ALTERAR SALA";
        String nome = Util.ler("Novo nome:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Alteracao cancelada.");
            return;
        }
        int opcaoStatus = Util.lerInteiro("Status:\n1-DISPONIVEL\n2-INDISPONIVEL", titulo);
        if (opcaoStatus != 1 && opcaoStatus != 2) {
            Util.aviso("Status invalido. Alteracao cancelada.");
            return;
        }
        String status = "DISPONIVEL";
        if (opcaoStatus == 2) {
            status = "INDISPONIVEL";
        }
        try {
            banco.stmt.executeUpdate("UPDATE sala SET nome_sala = '" + Util.aspas(nome)
                    + "', status_sala = '" + status + "' WHERE cod_sala = " + codigo);
            Util.aviso("Sala alterada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {
        String aviso = Util.avisoSessoes(banco, "fk_sala_cod_sala = " + codigo);
        if (!Util.confirmar(aviso + "Deseja realmente excluir esta sala?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM sala WHERE cod_sala = " + codigo);
            Util.aviso("Sala excluida com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT cod_sala, nome_sala, status_sala FROM sala ORDER BY nome_sala");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_sala") + " | "
                        + banco.rs.getString("nome_sala") + " | "
                        + banco.rs.getString("status_sala") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("SALAS", texto);
    }
}
