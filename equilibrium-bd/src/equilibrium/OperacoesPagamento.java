package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesPagamento {

    private ConectaPostgres banco;

    public OperacoesPagamento(ConectaPostgres banco) {
        this.banco = banco;
    }

    public void cadastrar() {
        String titulo = "GERAR PAGAMENTO";
        String podeGerar = "s.status = 'REALIZADA' "
                + "AND s.cod_sessao NOT IN (SELECT fk_sessao_cod_sessao FROM pagamento)";
        StringBuilder lista = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT s.cod_sessao, s.data, pa.nome_paciente "
                    + "FROM sessao s INNER JOIN paciente pa ON pa.cod_paciente = s.fk_paciente_cod_paciente "
                    + "WHERE " + podeGerar + " ORDER BY s.data");
            while (banco.rs.next()) {
                lista.append(banco.rs.getString("cod_sessao") + " - "
                        + Util.dataTela(banco.rs.getString("data")) + " - "
                        + banco.rs.getString("nome_paciente") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        if (lista.length() == 0) {
            Util.aviso("Nenhuma sessao realizada sem pagamento.");
            return;
        }
        int sessao = Util.lerInteiro("Sessoes realizadas sem pagamento:\n" + lista + "\nCodigo da sessao:", titulo);

        if (!Util.existe(banco, "sessao s", "s.cod_sessao = " + sessao + " AND " + podeGerar)) {
            Util.aviso("Escolha uma sessao REALIZADA que ainda nao tenha pagamento. Operacao cancelada.");
            return;
        }
        try {
            banco.stmt.execute("CALL proc_gerar_pagamento(" + sessao + ")");
            Util.aviso("Pagamento gerado com sucesso! Status: PENDENTE.");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT pa.nome_paciente, s.data, "
                    + "pg.valor_total, pg.valor_convenio, pg.valor_paciente, "
                    + "pg.tipo_pagamento, pg.data_pagamento, pg.status_pagamento "
                    + "FROM pagamento pg "
                    + "INNER JOIN sessao s ON s.cod_sessao = pg.fk_sessao_cod_sessao "
                    + "INNER JOIN paciente pa ON pa.cod_paciente = s.fk_paciente_cod_paciente "
                    + "WHERE pg.cod_pagamento = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("PAGAMENTO " + codigo
                        + "\nPaciente: " + banco.rs.getString("nome_paciente")
                        + "\nSessao do dia: " + Util.dataTela(banco.rs.getString("data"))
                        + "\nValor total: R$ " + banco.rs.getString("valor_total")
                        + "\nParte do convenio: R$ " + banco.rs.getString("valor_convenio")
                        + "\nParte do paciente: R$ " + banco.rs.getString("valor_paciente")
                        + "\nTipo: " + Util.texto(banco.rs.getString("tipo_pagamento"), "-")
                        + "\nData do pagamento: " + Util.dataTela(banco.rs.getString("data_pagamento"))
                        + "\nStatus: " + banco.rs.getString("status_pagamento"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }

    public void alterar(int codigo) {
        String titulo = "REGISTRAR PAGAMENTO";
        int opcaoStatus = Util.lerInteiro("Status:\n1-PENDENTE\n2-PAGO", titulo);
        if (opcaoStatus != 1 && opcaoStatus != 2) {
            Util.aviso("Status invalido. Alteracao cancelada.");
            return;
        }
        try {
            if (opcaoStatus == 2) {
                int opcaoTipo = Util.lerInteiro("Tipo de pagamento:\n1-DEBITO\n2-CREDITO\n3-PIX", titulo);
                if (opcaoTipo < 1 || opcaoTipo > 3) {
                    Util.aviso("Tipo invalido. Alteracao cancelada.");
                    return;
                }
                String[] tipos = {"DEBITO", "CREDITO", "PIX"};
                banco.stmt.execute("CALL proc_registrar_pagamento(" + codigo + ", '" + tipos[opcaoTipo - 1] + "')");
            } else {
                banco.stmt.executeUpdate("UPDATE pagamento SET status_pagamento = 'PENDENTE', "
                        + "tipo_pagamento = NULL, data_pagamento = NULL WHERE cod_pagamento = " + codigo);
            }
            Util.aviso("Pagamento atualizado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {
        if (!Util.confirmar("Deseja realmente excluir este pagamento?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM pagamento WHERE cod_pagamento = " + codigo);
            Util.aviso("Pagamento excluido com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT pg.cod_pagamento, pa.nome_paciente, "
                    + "s.data, pg.valor_total, pg.valor_convenio, "
                    + "pg.valor_paciente, pg.status_pagamento "
                    + "FROM pagamento pg "
                    + "INNER JOIN sessao s ON s.cod_sessao = pg.fk_sessao_cod_sessao "
                    + "INNER JOIN paciente pa ON pa.cod_paciente = s.fk_paciente_cod_paciente "
                    + "ORDER BY pg.cod_pagamento");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_pagamento") + " | "
                        + banco.rs.getString("nome_paciente") + " | "
                        + Util.dataTela(banco.rs.getString("data")) + " | total R$ "
                        + banco.rs.getString("valor_total") + " | convenio R$ "
                        + banco.rs.getString("valor_convenio") + " | paciente R$ "
                        + banco.rs.getString("valor_paciente") + " | "
                        + banco.rs.getString("status_pagamento") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("PAGAMENTOS", texto);
    }
}
