package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesPsicologo {

    private ConectaPostgres banco;

    public OperacoesPsicologo(ConectaPostgres banco) {
        this.banco = banco;
    }


    private String especialidadesDoPsicologo(int codigo) {
        return Util.listaOpcoes(banco, "SELECT e.cod_especialidade, e.nome_especialidade "
                + "FROM especialidade e INNER JOIN psicologo_especialidade pe "
                + "ON pe.fk_especialidade_cod_especialidade = e.cod_especialidade "
                + "WHERE pe.fk_psicologo_cod_psicologo = " + codigo + " ORDER BY e.nome_especialidade");
    }

    public void cadastrar() {
        String titulo = "CADASTRAR PSICOLOGO";
        String nome = Util.ler("Nome do psicologo:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Cadastro cancelado.");
            return;
        }
        String crp = Util.ler("CRP (registro profissional):", titulo);
        if (crp.equals("")) {
            Util.aviso("O CRP e obrigatorio. Cadastro cancelado.");
            return;
        }
        double valor = Util.lerDecimal("Valor da sessao (maior que zero):", titulo);
        if (valor <= 0) {
            Util.aviso("O valor da sessao deve ser maior que zero. Cadastro cancelado.");
            return;
        }
        String telefone = Util.ler("Telefone (pode deixar em branco):", titulo);
        String email = Util.ler("E-mail (pode deixar em branco):", titulo);

        String lista = Util.listaOpcoes(banco,
                "SELECT cod_especialidade, nome_especialidade FROM especialidade ORDER BY nome_especialidade");
        int especialidade = Util.lerInteiro("Especialidades:\n" + lista + "\nCodigo da primeira especialidade:", titulo);
        if (!Util.existe(banco, "especialidade", "cod_especialidade = " + especialidade)) {
            Util.aviso("Especialidade nao encontrada. Cadastro cancelado.");
            return;
        }
        try {
            banco.rs = banco.stmt.executeQuery("INSERT INTO psicologo (nome_psicologo, crp, valor_sessao, "
                    + "telefone_psicologo, email_psicologo) VALUES ('" + Util.aspas(nome) + "', '"
                    + Util.aspas(crp) + "', " + valor + ", '" + Util.aspas(telefone) + "', '"
                    + Util.aspas(email) + "') RETURNING cod_psicologo");
            banco.rs.next();
            int novoCodigo = banco.rs.getInt(1);
            banco.stmt.executeUpdate("INSERT INTO psicologo_especialidade "
                    + "(fk_psicologo_cod_psicologo, fk_especialidade_cod_especialidade) VALUES ("
                    + novoCodigo + ", " + especialidade + ")");
            Util.aviso("Psicologo cadastrado com sucesso! Codigo: " + novoCodigo);
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        String texto = "";
        boolean achou = false;
        try {
            banco.rs = banco.stmt.executeQuery("SELECT nome_psicologo, crp, valor_sessao, "
                    + "telefone_psicologo, email_psicologo "
                    + "FROM psicologo WHERE cod_psicologo = " + codigo);
            if (banco.rs.next()) {
                texto = "PSICOLOGO " + codigo
                        + "\nNome: " + banco.rs.getString("nome_psicologo")
                        + "\nCRP: " + banco.rs.getString("crp")
                        + "\nValor da sessao: R$ " + banco.rs.getString("valor_sessao")
                        + "\nTelefone: " + Util.texto(banco.rs.getString("telefone_psicologo"), "-")
                        + "\nE-mail: " + Util.texto(banco.rs.getString("email_psicologo"), "-");
                achou = true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        if (achou) {
            Util.aviso(texto + "\nEspecialidades:\n" + especialidadesDoPsicologo(codigo));
        }
        return achou;
    }


    public void alterar(int codigo) {
        String titulo = "ALTERAR PSICOLOGO";
        String nome = Util.ler("Novo nome:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Alteracao cancelada.");
            return;
        }
        String crp = Util.ler("Novo CRP:", titulo);
        if (crp.equals("")) {
            Util.aviso("O CRP e obrigatorio. Alteracao cancelada.");
            return;
        }
        double valor = Util.lerDecimal("Novo valor da sessao (maior que zero):", titulo);
        if (valor <= 0) {
            Util.aviso("O valor da sessao deve ser maior que zero. Alteracao cancelada.");
            return;
        }
        String telefone = Util.ler("Novo telefone:", titulo);
        String email = Util.ler("Novo e-mail:", titulo);
        try {
            banco.stmt.executeUpdate("UPDATE psicologo SET nome_psicologo = '" + Util.aspas(nome)
                    + "', crp = '" + Util.aspas(crp) + "', valor_sessao = " + valor
                    + ", telefone_psicologo = '" + Util.aspas(telefone)
                    + "', email_psicologo = '" + Util.aspas(email)
                    + "' WHERE cod_psicologo = " + codigo);
            Util.aviso("Psicologo alterado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {
        String aviso = Util.avisoSessoes(banco, "fk_psicologo_cod_psicologo = " + codigo);
        if (!Util.confirmar(aviso + "Deseja realmente excluir este psicologo?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM psicologo WHERE cod_psicologo = " + codigo);
            Util.aviso("Psicologo excluido com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {

            banco.rs = banco.stmt.executeQuery("SELECT ps.cod_psicologo, ps.nome_psicologo, ps.crp, ps.valor_sessao, "
                    + "e.nome_especialidade "
                    + "FROM psicologo ps "
                    + "LEFT JOIN psicologo_especialidade pe ON pe.fk_psicologo_cod_psicologo = ps.cod_psicologo "
                    + "LEFT JOIN especialidade e ON e.cod_especialidade = pe.fk_especialidade_cod_especialidade "
                    + "ORDER BY ps.nome_psicologo, ps.cod_psicologo, e.nome_especialidade");
            String codigoAnterior = "";
            while (banco.rs.next()) {
                String codigo = banco.rs.getString("cod_psicologo");
                String especialidade = Util.texto(banco.rs.getString("nome_especialidade"), "-");
                if (codigo.equals(codigoAnterior)) {
                    texto.append(", " + especialidade);
                } else {
                    if (texto.length() > 0) {
                        texto.append("\n");
                    }
                    texto.append(codigo + " | "
                            + banco.rs.getString("nome_psicologo") + " | CRP "
                            + banco.rs.getString("crp") + " | R$ "
                            + banco.rs.getString("valor_sessao") + " | "
                            + especialidade);
                    codigoAnterior = codigo;
                }
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("PSICOLOGOS", texto);
    }

    public void vincularEspecialidade(int codigo) {
        String titulo = "VINCULAR ESPECIALIDADE";
        String lista = Util.listaOpcoes(banco,
                "SELECT cod_especialidade, nome_especialidade FROM especialidade ORDER BY nome_especialidade");
        int especialidade = Util.lerInteiro("Especialidades:\n" + lista + "\nCodigo da especialidade a vincular:", titulo);
        if (!Util.existe(banco, "especialidade", "cod_especialidade = " + especialidade)) {
            Util.aviso("Especialidade nao encontrada.");
            return;
        }
        try {
            banco.stmt.executeUpdate("INSERT INTO psicologo_especialidade "
                    + "(fk_psicologo_cod_psicologo, fk_especialidade_cod_especialidade) VALUES ("
                    + codigo + ", " + especialidade + ")");
            Util.aviso("Especialidade vinculada com sucesso!");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                Util.aviso("Este psicologo ja possui essa especialidade.");
            } else {
                Util.erroBanco(e);
            }
        }
    }

    public void desvincularEspecialidade(int codigo) {
        String titulo = "DESVINCULAR ESPECIALIDADE";
        int total = 0;
        try {
            banco.rs = banco.stmt.executeQuery("SELECT COUNT(*) FROM psicologo_especialidade "
                    + "WHERE fk_psicologo_cod_psicologo = " + codigo);
            banco.rs.next();
            total = banco.rs.getInt(1);
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        if (total <= 1) {
            Util.aviso("O psicologo precisa ter pelo menos uma especialidade. Para trocar, vincule a nova primeiro.");
            return;
        }
        int especialidade = Util.lerInteiro("Especialidades do psicologo:\n"
                + especialidadesDoPsicologo(codigo) + "\nCodigo da especialidade a desvincular:", titulo);
        try {
            int linhas = banco.stmt.executeUpdate("DELETE FROM psicologo_especialidade "
                    + "WHERE fk_psicologo_cod_psicologo = " + codigo
                    + " AND fk_especialidade_cod_especialidade = " + especialidade);
            if (linhas == 0) {
                Util.aviso("O psicologo nao possui essa especialidade.");
            } else {
                Util.aviso("Especialidade desvinculada com sucesso!");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }
}
