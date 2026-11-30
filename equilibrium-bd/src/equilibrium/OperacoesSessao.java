package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesSessao {

    private ConectaPostgres banco;


    private String[] statusSessao = {"AGENDADA", "REALIZADA", "FALTA", "CANCELADA"};

    public OperacoesSessao(ConectaPostgres banco) {
        this.banco = banco;
    }

    private boolean temConflito(String data, String hora, int duracao, int sala, int psicologo,
            int codigoIgnorar) throws SQLException {
        int inicioNovo = Util.minutos(hora);
        int fimNovo = inicioNovo + duracao;
        banco.rs = banco.stmt.executeQuery("SELECT hora_inicio, duracao FROM sessao "
                + "WHERE data = '" + Util.aspas(Util.dataBanco(data)) + "' "
                + "AND status <> 'CANCELADA' "
                + "AND cod_sessao <> " + codigoIgnorar + " "
                + "AND (fk_sala_cod_sala = " + sala + " OR fk_psicologo_cod_psicologo = " + psicologo + ")");
        while (banco.rs.next()) {
            int inicioExistente = Util.minutos(Util.hora(banco.rs.getString("hora_inicio")));
            int fimExistente = inicioExistente + banco.rs.getInt("duracao");
            if (inicioNovo < fimExistente && fimNovo > inicioExistente) {
                return true;
            }
        }
        return false;
    }

    public void cadastrar() {
        String titulo = "CADASTRAR SESSAO";
        String listaPacientes = Util.listaOpcoes(banco,
                "SELECT cod_paciente, nome_paciente FROM paciente ORDER BY nome_paciente");
        int paciente = Util.lerInteiro("Pacientes:\n" + listaPacientes + "\nCodigo do paciente:", titulo);
        if (!Util.existe(banco, "paciente", "cod_paciente = " + paciente)) {
            Util.aviso("Paciente nao encontrado. Cadastro cancelado.");
            return;
        }
        String listaPsicologos = Util.listaOpcoes(banco,
                "SELECT cod_psicologo, nome_psicologo FROM psicologo ORDER BY nome_psicologo");
        int psicologo = Util.lerInteiro("Psicologos:\n" + listaPsicologos + "\nCodigo do psicologo:", titulo);
        if (!Util.existe(banco, "psicologo", "cod_psicologo = " + psicologo)) {
            Util.aviso("Psicologo nao encontrado. Cadastro cancelado.");
            return;
        }
        String listaSalas = Util.listaOpcoes(banco,
                "SELECT cod_sala, nome_sala FROM sala WHERE status_sala = 'DISPONIVEL' ORDER BY nome_sala");
        int sala = Util.lerInteiro("Salas disponiveis:\n" + listaSalas + "\nCodigo da sala:", titulo);
        if (!Util.existe(banco, "sala", "cod_sala = " + sala + " AND status_sala = 'DISPONIVEL'")) {
            Util.aviso("Sala nao encontrada ou indisponivel. Cadastro cancelado.");
            return;
        }
        String data = Util.ler("Data da sessao (dd/mm/aaaa):", titulo);
        String hora = Util.ler("Hora de inicio (hh:mm):", titulo);
        int duracao = Util.lerInteiro("Duracao em minutos:", titulo);
        if (data.equals("") || hora.equals("") || duracao <= 0) {
            Util.aviso("Data, hora e duracao (maior que zero) sao obrigatorias. Cadastro cancelado.");
            return;
        }
        if (Util.minutos(hora) < 0) {
            Util.aviso("Hora invalida. Use hh:mm. Cadastro cancelado.");
            return;
        }
        String obs = Util.ler("Observacoes (pode deixar em branco):", titulo);
        try {
            if (temConflito(data, hora, duracao, sala, psicologo, 0)) {
                Util.aviso("Conflito de horario: a sala ou o psicologo ja tem sessao neste horario.");
                return;
            }

            banco.stmt.executeUpdate("INSERT INTO sessao (data, hora_inicio, duracao, obs, "
                    + "fk_paciente_cod_paciente, fk_psicologo_cod_psicologo, fk_sala_cod_sala) VALUES "
                    + "('" + Util.aspas(Util.dataBanco(data)) + "', '" + Util.aspas(hora) + "', "
                    + duracao + ", '" + Util.aspas(obs) + "', " + paciente + ", " + psicologo + ", " + sala + ")");
            Util.aviso("Sessao agendada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT s.data, s.hora_inicio, s.duracao, s.status, "
                    + "s.obs, pa.nome_paciente, ps.nome_psicologo, sa.nome_sala "
                    + "FROM sessao s "
                    + "INNER JOIN paciente pa ON pa.cod_paciente = s.fk_paciente_cod_paciente "
                    + "INNER JOIN psicologo ps ON ps.cod_psicologo = s.fk_psicologo_cod_psicologo "
                    + "INNER JOIN sala sa ON sa.cod_sala = s.fk_sala_cod_sala "
                    + "WHERE s.cod_sessao = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("SESSAO " + codigo
                        + "\nData: " + Util.dataTela(banco.rs.getString("data"))
                        + " as " + Util.hora(banco.rs.getString("hora_inicio"))
                        + "\nDuracao: " + banco.rs.getString("duracao") + " min"
                        + "\nStatus: " + banco.rs.getString("status")
                        + "\nPaciente: " + banco.rs.getString("nome_paciente")
                        + "\nPsicologo: " + banco.rs.getString("nome_psicologo")
                        + "\nSala: " + banco.rs.getString("nome_sala")
                        + "\nObservacoes: " + Util.texto(banco.rs.getString("obs"), "-"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }


    public void alterar(int codigo) {
        String titulo = "ALTERAR SESSAO";
        String data = Util.ler("Nova data (dd/mm/aaaa):", titulo);
        String hora = Util.ler("Nova hora de inicio (hh:mm):", titulo);
        int duracao = Util.lerInteiro("Nova duracao em minutos:", titulo);
        int opcaoStatus = Util.lerInteiro("Status:\n1-AGENDADA\n2-REALIZADA\n3-FALTA\n4-CANCELADA", titulo);
        if (data.equals("") || hora.equals("") || duracao <= 0) {
            Util.aviso("Data, hora e duracao (maior que zero) sao obrigatorias. Alteracao cancelada.");
            return;
        }
        if (Util.minutos(hora) < 0) {
            Util.aviso("Hora invalida. Use hh:mm. Alteracao cancelada.");
            return;
        }
        if (opcaoStatus < 1 || opcaoStatus > 4) {
            Util.aviso("Status invalido. Alteracao cancelada.");
            return;
        }
        String obs = Util.ler("Observacoes:", titulo);
        try {
            banco.rs = banco.stmt.executeQuery("SELECT fk_sala_cod_sala, fk_psicologo_cod_psicologo "
                    + "FROM sessao WHERE cod_sessao = " + codigo);
            banco.rs.next();
            int sala = banco.rs.getInt(1);
            int psicologo = banco.rs.getInt(2);


            if (opcaoStatus != 4 && temConflito(data, hora, duracao, sala, psicologo, codigo)) {
                Util.aviso("Conflito de horario: a sala ou o psicologo ja tem sessao neste horario.");
                return;
            }
            banco.stmt.executeUpdate("UPDATE sessao SET data = '" + Util.aspas(Util.dataBanco(data))
                    + "', hora_inicio = '" + Util.aspas(hora) + "', duracao = " + duracao
                    + ", status = '" + statusSessao[opcaoStatus - 1] + "', obs = '" + Util.aspas(obs)
                    + "' WHERE cod_sessao = " + codigo);
            Util.aviso("Sessao alterada com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {

        String aviso = Util.avisoSessoes(banco, "cod_sessao = " + codigo);
        if (!Util.confirmar(aviso + "Deseja realmente excluir esta sessao?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM sessao WHERE cod_sessao = " + codigo);
            Util.aviso("Sessao excluida com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT s.cod_sessao, s.data, s.hora_inicio, s.status, "
                    + "pa.nome_paciente, ps.nome_psicologo, sa.nome_sala "
                    + "FROM sessao s "
                    + "INNER JOIN paciente pa ON pa.cod_paciente = s.fk_paciente_cod_paciente "
                    + "INNER JOIN psicologo ps ON ps.cod_psicologo = s.fk_psicologo_cod_psicologo "
                    + "INNER JOIN sala sa ON sa.cod_sala = s.fk_sala_cod_sala "
                    + "ORDER BY s.data, s.hora_inicio");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_sessao") + " | "
                        + Util.dataTela(banco.rs.getString("data")) + " "
                        + Util.hora(banco.rs.getString("hora_inicio")) + " | "
                        + banco.rs.getString("nome_paciente") + " | "
                        + banco.rs.getString("nome_psicologo") + " | "
                        + banco.rs.getString("nome_sala") + " | "
                        + banco.rs.getString("status") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("SESSOES", texto);
    }
}
