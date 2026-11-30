select s.cod_sessao, s.data, s.hora_inicio, s.status,
       pa.nome_paciente, c.nome_convenio, ps.nome_psicologo, sa.nome_sala
 from sessao s
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join sala sa
   on sa.cod_sala = s.fk_sala_cod_sala
  left join convenio c
   on c.cod_convenio = pa.fk_convenio_cod_convenio;

create view vw_agenda_sessoes
as
 select s.cod_sessao, s.data, s.hora_inicio, s.status,
        pa.nome_paciente, c.nome_convenio, ps.nome_psicologo, sa.nome_sala
 from sessao s
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join sala sa
   on sa.cod_sala = s.fk_sala_cod_sala
  left join convenio c
   on c.cod_convenio = pa.fk_convenio_cod_convenio;

select * from vw_agenda_sessoes;

create view vw_faturamento_psicologo
as
 select ps.nome_psicologo,
        count(pg.cod_pagamento) as sessoes_pagas,
        sum(pg.valor_total) as faturamento_total,
        sum(pg.valor_convenio) as recebido_convenio,
        sum(pg.valor_paciente) as recebido_paciente
 from psicologo ps
  inner join sessao s
   on s.fk_psicologo_cod_psicologo = ps.cod_psicologo
  inner join pagamento pg
   on pg.fk_sessao_cod_sessao = s.cod_sessao
 where pg.status_pagamento = 'PAGO'
 group by ps.nome_psicologo;

select * from vw_faturamento_psicologo;
