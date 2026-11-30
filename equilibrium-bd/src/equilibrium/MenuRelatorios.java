package equilibrium;

import conectaBD.ConectaPostgres;

public class MenuRelatorios {

    private OperacoesRelatorios op;

    public MenuRelatorios(ConectaPostgres banco) {
        op = new OperacoesRelatorios(banco);
    }

    public void executar() {
        int opcao = 0;
        do {
            opcao = Util.lerInteiro("1-AGENDA DAS PROXIMAS SESSOES\n2-FATURAMENTO POR PSICOLOGO\n"
                    + "3-PACIENTES COM FALTAS\n4-SIMULAR COBERTURA DO CONVENIO\n5-VOLTAR", "RELATORIOS");
            switch (opcao) {
                case 1: {
                    op.agendaProximasSessoes();
                    break;
                }
                case 2: {
                    op.faturamentoPorPsicologo();
                    break;
                }
                case 3: {
                    op.pacientesComFaltas();
                    break;
                }
                case 4: {
                    op.simularCobertura();
                    break;
                }
                case 5: {
                    break;
                }
                default: {
                    Util.aviso("Opcao invalida.");
                }
            }
        } while (opcao != 5);
    }
}
