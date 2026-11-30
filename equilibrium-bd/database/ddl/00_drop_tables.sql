drop table if exists pagamento, sessao, psicologo_especialidade, paciente,
  especialidade, psicologo, sala, convenio cascade;

drop function if exists func_qtd_faltas_paciente(integer), func_valor_cobertura(integer);
drop procedure if exists proc_gerar_pagamento(integer), proc_registrar_pagamento(integer, varchar);
