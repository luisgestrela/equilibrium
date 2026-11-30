package equilibrium;

import conectaBD.ConectaPostgres;

public class MenuPagamento {

    private OperacoesPagamento op;

    public MenuPagamento(ConectaPostgres banco) {
        op = new OperacoesPagamento(banco);
    }

    public void executar() {
        int opcao = 0;
        int codigo = 0;
        do {
            opcao = Util.lerInteiro("1-CADASTRAR\n2-CONSULTAR\n3-ALTERAR\n4-EXCLUIR\n5-LISTAR\n6-VOLTAR", "PAGAMENTOS");
            switch (opcao) {
                case 1: {
                    op.cadastrar();
                    break;
                }
                case 2: {
                    codigo = Util.lerInteiro("Digite o codigo do pagamento que deseja consultar:", "CONSULTAR");
                    if (!op.consultar(codigo)) {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 3: {
                    codigo = Util.lerInteiro("Digite o codigo do pagamento que deseja alterar:", "ALTERAR");
                    if (op.consultar(codigo)) {
                        op.alterar(codigo);
                    } else {
                        Util.aviso("Registro nao encontrado.");
                    }
                    break;
                }
                case 4: {
                    codigo = Util.lerInteiro("Digite o codigo do pagamento que deseja excluir:", "EXCLUIR");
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
