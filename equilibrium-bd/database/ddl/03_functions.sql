create function func_qtd_faltas_paciente(
in pcod_paciente integer
)
returns bigint
language 'sql'
as $BODY$
select count(cod_sessao) as qtd
 from sessao
  where fk_paciente_cod_paciente = pcod_paciente
    and status = 'FALTA';
$BODY$;

select func_qtd_faltas_paciente(3);

create function func_valor_cobertura(
in pcod_sessao integer
)
returns numeric
language 'sql'
as $BODY$
select ps.valor_sessao * c.porcentagem_cobertura / 100 as valor
 from sessao s
  inner join psicologo ps
   on ps.cod_psicologo = s.fk_psicologo_cod_psicologo
  inner join paciente pa
   on pa.cod_paciente = s.fk_paciente_cod_paciente
  inner join convenio c
   on c.cod_convenio = pa.fk_convenio_cod_convenio
  where s.cod_sessao = pcod_sessao
    and c.status_convenio = 'ATIVO';
$BODY$;

select func_valor_cobertura(1);
