create procedure proc_gerar_pagamento(
in pcod_sessao integer
)
language 'sql'
as $BODY$
 insert into pagamento (valor_total, valor_convenio, valor_paciente, fk_sessao_cod_sessao)
 select ps.valor_sessao,
        ps.valor_sessao * c.porcentagem_cobertura / 100,
        ps.valor_sessao - ps.valor_sessao * c.porcentagem_cobertura / 100,
        s.cod_sessao
 from sessao s
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  inner join convenio c
   on c.cod_convenio = pa.fk_convenio_cod_convenio
 where s.cod_sessao = pcod_sessao
   and s.status = 'REALIZADA'
   and c.status_convenio = 'ATIVO'
   and s.cod_sessao not in (select fk_sessao_cod_sessao from pagamento);

 insert into pagamento (valor_total, valor_convenio, valor_paciente, fk_sessao_cod_sessao)
 select ps.valor_sessao, 0, ps.valor_sessao, s.cod_sessao
 from sessao s
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
 where s.cod_sessao = pcod_sessao
   and s.status = 'REALIZADA'
   and (pa.fk_convenio_cod_convenio is null
        or pa.fk_convenio_cod_convenio not in (select cod_convenio
                                                 from convenio
                                                  where status_convenio = 'ATIVO'))
   and s.cod_sessao not in (select fk_sessao_cod_sessao from pagamento);
$BODY$;

call proc_gerar_pagamento(1);

create procedure proc_registrar_pagamento(
in pcod_pagamento integer,
in ptipo varchar
)
language 'sql'
as $BODY$
 update pagamento
  set status_pagamento = 'PAGO',
      tipo_pagamento = ptipo,
      data_pagamento = current_date
  where cod_pagamento = pcod_pagamento;
$BODY$;

call proc_registrar_pagamento(1, 'PIX');
