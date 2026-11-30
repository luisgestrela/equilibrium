package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;

public class OperacoesPaciente {

    private ConectaPostgres banco;

    public OperacoesPaciente(ConectaPostgres banco) {
        this.banco = banco;
    }

    private int escolherConvenio(String titulo) {
        String lista = Util.listaOpcoes(banco,
                "SELECT cod_convenio, nome_convenio FROM convenio WHERE status_convenio = 'ATIVO' ORDER BY nome_convenio");
        return Util.lerInteiro("Convenios ativos:\n" + lista + "\nDigite o codigo do convenio (0 = particular):", titulo);
    }

    public void cadastrar() {
        String titulo = "CADASTRAR PACIENTE";
        String nome = Util.ler("Nome do paciente:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Cadastro cancelado.");
            return;
        }
        String cpf = Util.ler("CPF (somente os 11 numeros):", titulo);
        if (!Util.cpfValido(cpf)) {
            Util.aviso("O CPF deve ter 11 numeros. Cadastro cancelado.");
            return;
        }
        String nascimento = Util.ler("Data de nascimento (dd/mm/aaaa):", titulo);
        if (nascimento.equals("")) {
            Util.aviso("A data de nascimento e obrigatoria. Cadastro cancelado.");
            return;
        }
        String telefone = Util.ler("Telefone (pode deixar em branco):", titulo);
        String email = Util.ler("E-mail (pode deixar em branco):", titulo);
        int convenio = escolherConvenio(titulo);
        if (convenio < 0) {
            Util.aviso("Codigo de convenio invalido. Cadastro cancelado.");
            return;
        }
        String fkConvenio = "NULL";
        if (convenio > 0) {
            fkConvenio = "" + convenio;
        }
        try {
            banco.stmt.executeUpdate("INSERT INTO paciente (nome_paciente, cpf, data_nascimento, "
                    + "telefone_paciente, email_paciente, fk_convenio_cod_convenio) VALUES ('"
                    + Util.aspas(nome) + "', '" + cpf + "', '" + Util.aspas(Util.dataBanco(nascimento)) + "', '"
                    + Util.aspas(telefone) + "', '" + Util.aspas(email) + "', " + fkConvenio + ")");
            Util.aviso("Paciente cadastrado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public boolean consultar(int codigo) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT p.nome_paciente, p.cpf, p.data_nascimento, "
                    + "p.telefone_paciente, p.email_paciente, c.nome_convenio "
                    + "FROM paciente p LEFT JOIN convenio c ON c.cod_convenio = p.fk_convenio_cod_convenio "
                    + "WHERE p.cod_paciente = " + codigo);
            if (banco.rs.next()) {
                Util.aviso("PACIENTE " + codigo
                        + "\nNome: " + banco.rs.getString("nome_paciente")
                        + "\nCPF: " + banco.rs.getString("cpf")
                        + "\nNascimento: " + Util.dataTela(banco.rs.getString("data_nascimento"))
                        + "\nTelefone: " + Util.texto(banco.rs.getString("telefone_paciente"), "-")
                        + "\nE-mail: " + Util.texto(banco.rs.getString("email_paciente"), "-")
                        + "\nConvenio: " + Util.texto(banco.rs.getString("nome_convenio"), "Particular"));
                return true;
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
        return false;
    }

    public void alterar(int codigo) {
        String titulo = "ALTERAR PACIENTE";
        String nome = Util.ler("Novo nome:", titulo);
        if (nome.equals("")) {
            Util.aviso("O nome e obrigatorio. Alteracao cancelada.");
            return;
        }
        String nascimento = Util.ler("Nova data de nascimento (dd/mm/aaaa):", titulo);
        if (nascimento.equals("")) {
            Util.aviso("A data de nascimento e obrigatoria. Alteracao cancelada.");
            return;
        }
        String telefone = Util.ler("Novo telefone:", titulo);
        String email = Util.ler("Novo e-mail:", titulo);
        int convenio = escolherConvenio(titulo);
        if (convenio < 0) {
            Util.aviso("Codigo de convenio invalido. Alteracao cancelada.");
            return;
        }
        String fkConvenio = "NULL";
        if (convenio > 0) {
            fkConvenio = "" + convenio;
        }
        try {
            banco.stmt.executeUpdate("UPDATE paciente SET nome_paciente = '" + Util.aspas(nome)
                    + "', data_nascimento = '" + Util.aspas(Util.dataBanco(nascimento))
                    + "', telefone_paciente = '" + Util.aspas(telefone)
                    + "', email_paciente = '" + Util.aspas(email)
                    + "', fk_convenio_cod_convenio = " + fkConvenio
                    + " WHERE cod_paciente = " + codigo);
            Util.aviso("Paciente alterado com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void excluir(int codigo) {
        String aviso = Util.avisoSessoes(banco, "fk_paciente_cod_paciente = " + codigo);
        if (!Util.confirmar(aviso + "Deseja realmente excluir este paciente?")) {
            return;
        }
        try {
            banco.stmt.executeUpdate("DELETE FROM paciente WHERE cod_paciente = " + codigo);
            Util.aviso("Paciente excluido com sucesso!");
        } catch (SQLException e) {
            Util.erroBanco(e);
        }
    }

    public void listar() {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery("SELECT p.cod_paciente, p.nome_paciente, p.cpf, "
                    + "p.data_nascimento, c.nome_convenio "
                    + "FROM paciente p LEFT JOIN convenio c ON c.cod_convenio = p.fk_convenio_cod_convenio "
                    + "ORDER BY p.nome_paciente");
            while (banco.rs.next()) {
                texto.append(banco.rs.getString("cod_paciente") + " | "
                        + banco.rs.getString("nome_paciente") + " | CPF "
                        + banco.rs.getString("cpf") + " | "
                        + Util.dataTela(banco.rs.getString("data_nascimento")) + " | "
                        + Util.texto(banco.rs.getString("nome_convenio"), "Particular") + "\n");
            }
        } catch (SQLException e) {
            Util.erroBanco(e);
            return;
        }
        Util.mostrarLista("PACIENTES", texto);
    }
}
