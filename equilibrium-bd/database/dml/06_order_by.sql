select nome_paciente, cpf
 from paciente
 order by nome_paciente;

select nome_psicologo, valor_sessao
 from psicologo
 order by valor_sessao desc;

select cod_sessao, data, hora_inicio, status
 from sessao
 order by data asc, hora_inicio asc;

select ps.nome_psicologo as psicologo,
       count(pg.cod_pagamento) as sessoes_pagas,
       sum(pg.valor_total) as faturamento
 from psicologo ps
  inner join sessao s
   on s.fk_psicologo_cod_psicologo = ps.cod_psicologo
  inner join pagamento pg
   on pg.fk_sessao_cod_sessao = s.cod_sessao
 where pg.status_pagamento = 'PAGO'
   and s.data between '2026-11-01' and '2026-11-30'
 group by ps.nome_psicologo
 having count(pg.cod_pagamento) >= 2
 order by faturamento desc;

select sa.nome_sala as sala,
       count(s.cod_sessao) as sessoes,
       sum(s.duracao) as minutos_ocupados
 from sala sa
  inner join sessao s
   on s.fk_sala_cod_sala = sa.cod_sala
 where s.status <> 'CANCELADA'
 group by sa.nome_sala
 having count(s.cod_sessao) >= 3
 order by minutos_ocupados desc;

select c.nome_convenio as convenio,
       count(pg.cod_pagamento) as sessoes,
       sum(pg.valor_convenio) as total_a_receber
 from convenio c
  inner join paciente pa
   on pa.fk_convenio_cod_convenio = c.cod_convenio
  inner join sessao s
   on s.fk_paciente_cod_paciente = pa.cod_paciente
  inner join pagamento pg
   on pg.fk_sessao_cod_sessao = s.cod_sessao
 group by c.nome_convenio
 having sum(pg.valor_convenio) > 0
 order by total_a_receber desc;
