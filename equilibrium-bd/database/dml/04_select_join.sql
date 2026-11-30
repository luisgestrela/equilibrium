select s.data, s.hora_inicio, pa.nome_paciente as paciente,
       ps.nome_psicologo as psicologo, sa.nome_sala as sala, s.status
 from sessao s
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join sala sa
   on sa.cod_sala = s.fk_sala_cod_sala
 where s.status <> 'CANCELADA';

select ps.nome_psicologo as psicologo, e.nome_especialidade as especialidade
 from psicologo ps
  inner join psicologo_especialidade pe
   on pe.fk_psicologo_cod_psicologo = ps.cod_psicologo
  inner join especialidade e
   on e.cod_especialidade = pe.fk_especialidade_cod_especialidade;

select pg.cod_pagamento, pa.nome_paciente as paciente, c.nome_convenio as convenio,
       pg.valor_total, pg.valor_convenio, pg.valor_paciente, pg.status_pagamento
 from pagamento pg
  inner join sessao s
   on s.cod_sessao = pg.fk_sessao_cod_sessao
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  left join convenio c
   on c.cod_convenio = pa.fk_convenio_cod_convenio;

select s.cod_sessao, s.data, pa.nome_paciente as paciente
 from sessao s
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
 where s.status = 'REALIZADA'
   and s.cod_sessao not in (select fk_sessao_cod_sessao from pagamento);
