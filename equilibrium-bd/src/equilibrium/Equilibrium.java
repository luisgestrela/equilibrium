package equilibrium;

import conectaBD.ConectaPostgres;

public class Equilibrium {

    public static void main(String[] args) {
        ConectaPostgres banco = new ConectaPostgres();
        String url = "jdbc:postgresql://localhost:5432/equilibrium";
        String usuario = "postgres";
        String senha = "0802";

        banco.Conectar(url, usuario, senha);

        if (banco.stmt == null) {
            Util.aviso("Nao foi possivel conectar ao banco. Sistema encerrado.");
            return;
        }

        MenuConvenio menuConvenio = new MenuConvenio(banco);
        MenuPaciente menuPaciente = new MenuPaciente(banco);
        MenuPsicologo menuPsicologo = new MenuPsicologo(banco);
        MenuEspecialidade menuEspecialidade = new MenuEspecialidade(banco);
        MenuSala menuSala = new MenuSala(banco);
        MenuSessao menuSessao = new MenuSessao(banco);
        MenuPagamento menuPagamento = new MenuPagamento(banco);
        MenuRelatorios menuRelatorios = new MenuRelatorios(banco);

        int opcao = 0;
        do {
            opcao = Util.lerInteiro("1-CONVENIOS\n2-PACIENTES\n3-PSICOLOGOS\n4-ESPECIALIDADES\n5-SALAS\n6-SESSOES\n7-PAGAMENTOS\n8-RELATORIOS\n9-FINALIZAR", "EQUILIBRIUM");
            switch (opcao) {
                case 1: {
                    menuConvenio.executar();
                    break;
                }
                case 2: {
                    menuPaciente.executar();
                    break;
                }
                case 3: {
                    menuPsicologo.executar();
                    break;
                }
                case 4: {
                    menuEspecialidade.executar();
                    break;
                }
                case 5: {
                    menuSala.executar();
                    break;
                }
                case 6: {
                    menuSessao.executar();
                    break;
                }
                case 7: {
                    menuPagamento.executar();
                    break;
                }
                case 8: {
                    menuRelatorios.executar();
                    break;
                }
                case 9: {
                    break;
                }
                default: {
                    Util.aviso("Opcao invalida.");
                }
            }
        } while (opcao != 9);

        banco.Desconectar();
        Util.aviso("Sistema finalizado com sucesso!");
    }
}
