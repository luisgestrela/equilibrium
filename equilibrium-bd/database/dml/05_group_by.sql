select status, count(*) as quantidade
 from sessao
 group by status;

select sa.nome_sala as sala, count(s.cod_sessao) as quantidade
 from sala sa
  left join sessao s
   on s.fk_sala_cod_sala = sa.cod_sala
 group by sa.nome_sala;

select tipo_pagamento, count(*) as quantidade, sum(valor_total) as total
 from pagamento
 where status_pagamento = 'PAGO'
 group by tipo_pagamento;

select pa.nome_paciente as paciente, count(*) as faltas
 from sessao s
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
 where s.status = 'FALTA'
 group by pa.nome_paciente
 having count(*) >= 2;
