package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesRelatorios {

    private ConectaPostgres banco;

    public OperacoesRelatorios(ConectaPostgres banco) {
        this.banco = banco;
    }

    public void agendaProximasSessoes() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT data, hora_inicio, nome_paciente, nome_convenio, "
                    + "nome_psicologo, nome_sala "
                    + "FROM vw_agenda_sessoes "
                    + "WHERE data >= CURRENT_DATE AND status = 'AGENDADA' "
                    + "ORDER BY data, hora_inicio");
            while (banco.rs.next()) {
                texto.append(Util.dataTela(banco.rs.getString("data")) + " "
                        + Util.hora(banco.rs.getString("hora_inicio")) + " | "
                        + banco.rs.getString("nome_paciente") + " ("
                        + Util.texto(banco.rs.getString("nome_convenio"), "Particular") + ") | "
                        + banco.rs.getString("nome_psicologo") + " | "
                        + banco.rs.getString("nome_sala") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("AGENDA - PROXIMAS SESSOES (view vw_agenda_sessoes)", texto);
    }

    public void faturamentoPorPsicologo() {
        int minimo = Util.lerInteiro("Mostrar psicologos com no minimo quantas sessoes pagas?", "FATURAMENTO");
        if (minimo < 0) {
            Util.aviso("Numero invalido.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT ps.nome_psicologo, "
                    + "COUNT(pg.cod_pagamento) AS sessoes, SUM(pg.valor_total) AS total, "
                    + "SUM(pg.valor_convenio) AS convenio, SUM(pg.valor_paciente) AS paciente "
                    + "FROM psicologo ps "
                    + "INNER JOIN sessao s ON s.fk_psicologo_cod_psicologo = ps.cod_psicologo "
                    + "INNER JOIN pagamento pg ON pg.fk_sessao_cod_sessao = s.cod_sessao "
                    + "WHERE pg.status_pagamento = 'PAGO' "
                    + "GROUP BY ps.nome_psicologo "
                    + "HAVING COUNT(pg.cod_pagamento) >= " + minimo + " "
                    + "ORDER BY total DESC");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("nome_psicologo") + " | "
                        + banco.rs.getString("sessoes") + " sessoes | total R$ "
                        + banco.rs.getString("total") + " | convenio R$ "
                        + banco.rs.getString("convenio") + " | paciente R$ "
                        + banco.rs.getString("paciente") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("FATURAMENTO POR PSICOLOGO", texto);
    }

    public void pacientesComFaltas() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT pa.nome_paciente, COUNT(s.cod_sessao) AS sessoes, "
                    + "func_qtd_faltas_paciente(pa.cod_paciente) AS faltas "
                    + "FROM paciente pa "
                    + "INNER JOIN sessao s ON s.fk_paciente_cod_paciente = pa.cod_paciente "
                    + "GROUP BY pa.cod_paciente, pa.nome_paciente "
                    + "HAVING func_qtd_faltas_paciente(pa.cod_paciente) >= 1 "
                    + "ORDER BY faltas DESC");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("nome_paciente") + " | "
                        + banco.rs.getString("faltas") + " falta(s) em "
                        + banco.rs.getString("sessoes") + " sessao(oes)\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("PACIENTES COM FALTAS", texto);
    }

    public void simularCobertura() {
        int sessao = Util.lerInteiro("Codigo da sessao:", "COBERTURA DO CONVENIO");
        try {
            banco.rs = banco.stmt.executeQuery("SELECT ps.valor_sessao, "
                    + "func_valor_cobertura(s.cod_sessao) AS convenio "
                    + "FROM sessao s INNER JOIN psicologo ps ON ps.cod_psicologo = s.fk_psicologo_cod_psicologo "
                    + "WHERE s.cod_sessao = " + sessao);
            if (banco.rs.next()) {
                double total = banco.rs.getDouble("valor_sessao");
                double convenio = banco.rs.getDouble("convenio");
                Util.aviso(String.format("Valor da sessao: R$ %.2f%nConvenio paga: R$ %.2f%nPaciente paga: R$ %.2f",
                        total, convenio, total - convenio));
            } else {
                Util.aviso("Sessao nao encontrada.");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }
}
