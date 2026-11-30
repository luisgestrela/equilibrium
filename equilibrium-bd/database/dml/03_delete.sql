delete from paciente
where cpf = '66677788899';

delete from sessao
where cod_sessao = 9 and status = 'CANCELADA';

delete from psicologo_especialidade
where fk_psicologo_cod_psicologo = 1 and fk_especialidade_cod_especialidade = 1;
