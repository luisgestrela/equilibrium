package equilibrium;

import conectaBD.ConectaPostgres;

public class MenuPsicologo {

    private OperacoesPsicologo op;

    public MenuPsicologo(ConectaPostgres banco) {
        op = new OperacoesPsicologo(banco);
    }

    public void executar() {
        int opcao = 0;
        int codigo = 0;
        do {
            opcao = Util.lerInteiro("1-CADASTRAR\n2-CONSULTAR\n3-ALTERAR\n4-EXCLUIR\n5-LISTAR\n6-VINCULAR ESPECIALIDADE\n7-DESVINCULAR ESPECIALIDADE\n8-VOLTAR", "PSICOLOGOS");
            switch (opcao) {
                case 1: {
                    op.cadastrar();
                    break;
                }
                case 2: {
                    codigo = Util.lerInteiro("Digite o codigo do psicologo que deseja consultar:", "CONSULTAR");
                    if (!op.consultar(codigo)) {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 3: {
                    codigo = Util.lerInteiro("Digite o codigo do psicologo que deseja alterar:", "ALTERAR");
                    if (op.consultar(codigo)) {
                        op.alterar(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 4: {
                    codigo = Util.lerInteiro("Digite o codigo do psicologo que deseja excluir:", "EXCLUIR");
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
                    codigo = Util.lerInteiro("Digite o codigo do psicologo:", "VINCULAR ESPECIALIDADE");
                    if (op.consultar(codigo)) {
                        op.vincularEspecialidade(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 7: {
                    codigo = Util.lerInteiro("Digite o codigo do psicologo:", "DESVINCULAR ESPECIALIDADE");
                    if (op.consultar(codigo)) {
                        op.desvincularEspecialidade(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 8: {
                    break;
                }
                default: {
                    Util.aviso("Opcao invalida.");
                }
            }
        } while (opcao != 8);
    }
}
