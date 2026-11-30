package equilibrium;

import conectaBD.ConectaPostgres;

public class MenuPaciente {

    private OperacoesPaciente op;

    public MenuPaciente(ConectaPostgres banco) {
        op = new OperacoesPaciente(banco);
    }

    public void executar() {
        int opcao = 0;
        int codigo = 0;
        do {
            opcao = Util.lerInteiro("1-CADASTRAR\n2-CONSULTAR\n3-ALTERAR\n4-EXCLUIR\n5-LISTAR\n6-VOLTAR", "PACIENTES");
            switch (opcao) {
                case 1: {
                    op.cadastrar();
                    break;
                }
                case 2: {
                    codigo = Util.lerInteiro("Digite o codigo do paciente que deseja consultar:", "CONSULTAR");
                    if (!op.consultar(codigo)) {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 3: {
                    codigo = Util.lerInteiro("Digite o codigo do paciente que deseja alterar:", "ALTERAR");
                    if (op.consultar(codigo)) {
                        op.alterar(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 4: {
                    codigo = Util.lerInteiro("Digite o codigo do paciente que deseja excluir:", "EXCLUIR");
                    if (op.consultar(codigo)) {
                        op.excluir(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 5: {
                    op.listar();
                    break;
                }
                case 6: {
                    break;
                }
                default: {
                    Util.aviso("Opcao invalida.");
                }
            }
        } while (opcao != 6);
    }
}
