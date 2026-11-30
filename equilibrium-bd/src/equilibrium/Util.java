package equilibrium;

import conectaBD.ConectaPostgres;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Util {

    public static String ler(String mensagem, String titulo) {
        String texto = JOptionPane.showInputDialog(null, mensagem, titulo, 1);
        if (texto == null) {
            return "";
        }
        return texto.trim();
    }

    public static int lerInteiro(String mensagem, String titulo) {
        String texto = ler(mensagem, titulo);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static double lerDecimal(String mensagem, String titulo) {
        String texto = ler(mensagem, titulo).replace(",", ".");
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void aviso(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Aviso", 1);
    }

    public static boolean confirmar(String mensagem) {
        int resposta = JOptionPane.showConfirmDialog(null, mensagem, "Confirmacao", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    public static String aspas(String texto) {
        return texto.replace("'", "''");
    }

    public static String dataBanco(String data) {
        String[] partes = data.split("/");
        if (partes.length != 3) {
            return data;
        }
        return partes[2] + "-" + partes[1] + "-" + partes[0];
    }

    public static String dataTela(String data) {
        if (data == null) {
            return "-";
        }
        String[] partes = data.split("-");
        return partes[2] + "/" + partes[1] + "/" + partes[0];
    }

    public static String hora(String hora) {
        return hora.substring(0, 5);
    }

    public static int minutos(String hora) {
        String[] partes = hora.split(":");
        try {
            int h = Integer.parseInt(partes[0]);
            int m = Integer.parseInt(partes[1]);
            if (h < 0 || h > 23 || m < 0 || m > 59) {
                return -1;
            }
            return h * 60 + m;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    public static String texto(String valor, String padrao) {
        if (valor == null || valor.equals("")) {
            return padrao;
        }
        return valor;
    }

    public static boolean cpfValido(String cpf) {
        if (cpf.length() != 11) {
            return false;
        }
        for (int i = 0; i < cpf.length(); i++) {
            if (!Character.isDigit(cpf.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean existe(ConectaPostgres banco, String tabela, String condicao) {
        try {
            banco.rs = banco.stmt.executeQuery("SELECT 1 FROM " + tabela + " WHERE " + condicao);
            return banco.rs.next();
        } catch (SQLException e) {
            erroBanco(e);
            return false;
        }
    }

    public static int contar(ConectaPostgres banco, String sql) {
        try {
            banco.rs = banco.stmt.executeQuery(sql);
            if (banco.rs.next()) {
                return banco.rs.getInt(1);
            }
        } catch (SQLException e) {
            erroBanco(e);
        }
        return 0;
    }

    public static String avisoSessoes(ConectaPostgres banco, String condicaoSessao) {
        int sessoes = contar(banco, "SELECT COUNT(*) FROM sessao WHERE " + condicaoSessao);
        int pagamentos = contar(banco, "SELECT COUNT(*) FROM pagamento WHERE fk_sessao_cod_sessao IN "
                + "(SELECT cod_sessao FROM sessao WHERE " + condicaoSessao + ")");
        if (condicaoSessao.startsWith("cod_sessao")) {
            return pagamentos > 0 ? "O pagamento desta sessao tambem sera excluido.\n" : "";
        }
        if (sessoes == 0) {
            return "";
        }
        return "Tambem serao excluidos: " + sessoes + " sessao(oes) e " + pagamentos + " pagamento(s).\n";
    }

    public static String listaOpcoes(ConectaPostgres banco, String sql) {
        StringBuilder texto = new StringBuilder();
        try {
            banco.rs = banco.stmt.executeQuery(sql);
            while (banco.rs.next()) {
                texto.append(banco.rs.getString(1) + " - " + banco.rs.getString(2) + "\n");
            }
        } catch (SQLException e) {
            erroBanco(e);
        }
        if (texto.length() == 0) {
            return "(nenhum cadastrado)\n";
        }
        return texto.toString();
    }

    public static void mostrarLista(String titulo, StringBuilder texto) {
        if (texto.length() == 0) {
            aviso("Nenhum registro cadastrado.");
        } else {
            JOptionPane.showMessageDialog(null, texto.toString(), titulo, 1);
        }
    }

    public static void erroBanco(SQLException e) {
        String estado = e.getSQLState();
        if ("23505".equals(estado)) {
            aviso("Ja existe um registro com este valor (nome, CPF, CRP ou outro campo que nao pode repetir).");
        } else if ("23503".equals(estado)) {
            aviso("Operacao nao permitida: o codigo informado nao existe\n"
                    + "ou este registro esta ligado a outros cadastros.");
        } else if ("23514".equals(estado)) {
            aviso("Valor nao aceito pelas regras do banco de dados. Confira os campos digitados.");
        } else if ("22007".equals(estado) || "22008".equals(estado) || "22P02".equals(estado)) {
            aviso("Data ou hora invalida. Use dd/mm/aaaa para datas e hh:mm para horas.");
        } else {
            aviso("Erro no banco de dados: " + e.getMessage());
        }
    }
}
