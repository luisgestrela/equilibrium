update pagamento
set status_pagamento = 'PAGO', tipo_pagamento = 'PIX', data_pagamento = '2026-11-03'
where fk_sessao_cod_sessao in (1, 3);

update pagamento
set status_pagamento = 'PAGO', tipo_pagamento = 'CREDITO', data_pagamento = '2026-11-05'
where fk_sessao_cod_sessao = 2;

update sessao
set status = 'REALIZADA'
where cod_sessao = 7;

update paciente
set telefone_paciente = '71999998888'
where cpf = '33344455566';

update psicologo
set valor_sessao = valor_sessao * 1.10
where crp = '03/22222';

update sala
set status_sala = 'INDISPONIVEL'
where nome_sala = 'Sala Verde';

update sessao
set status = 'CANCELADA', obs = 'Desmarcou por telefone'
where cod_sessao = 9;
