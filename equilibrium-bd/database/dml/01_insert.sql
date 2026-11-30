insert into convenio (nome_convenio, porcentagem_cobertura, status_convenio) values
  ('Bradesco',  70, 'ATIVO'),
  ('Bem Estar', 60, 'INATIVO');

insert into paciente (nome_paciente, cpf, data_nascimento, telefone_paciente, email_paciente, fk_convenio_cod_convenio) values
  ('Ana Souza',      '11122233344', '1995-04-12', '71991110001', 'ana@email.com',   1),
  ('Carla Mendes',   '33344455566', '2001-01-15', '71991110003', 'carla@email.com', null),
  ('Diego Rocha',    '44455566677', '1979-07-22', '71991110004', 'diego@email.com', 2),
  ('Fábio Teixeira', '66677788899', '1992-02-28', '71991110006', 'fabio@email.com', null);

insert into psicologo (nome_psicologo, crp, valor_sessao, telefone_psicologo, email_psicologo) values
  ('Marina Alves', '03/11111', 200, '71992220001', 'marina@equilibrium.com'),
  ('Rafael Costa', '03/22222', 180, '71992220002', 'rafael@equilibrium.com');

insert into especialidade (nome_especialidade) values
  ('Psicologia Infantil'),
  ('Terapia Cognitivo-Comportamental'),
  ('Psicologia Clínica'),
  ('Terapia de Casal');

insert into psicologo_especialidade (fk_psicologo_cod_psicologo, fk_especialidade_cod_especialidade) values
  (1, 1), (1, 3),
  (2, 2), (2, 3);

insert into sala (nome_sala, status_sala) values
  ('Sala Azul',  'DISPONIVEL'),
  ('Sala Verde', 'DISPONIVEL');

insert into sessao (data, hora_inicio, duracao, status, obs, fk_paciente_cod_paciente, fk_psicologo_cod_psicologo, fk_sala_cod_sala) values
  ('2026-11-03', '09:00', 50, 'REALIZADA', 'Primeira sessão',   1, 1, 1),
  ('2026-11-05', '14:00', 60, 'REALIZADA', 'Avaliação inicial', 2, 2, 2),
  ('2026-11-10', '09:00', 50, 'REALIZADA', null,                1, 1, 1),
  ('2026-11-10', '11:00', 50, 'FALTA',     'Não avisou',        3, 2, 2),
  ('2026-11-17', '10:00', 50, 'FALTA',     null,                3, 2, 2),
  ('2026-11-19', '14:00', 50, 'REALIZADA', null,                3, 1, 1),
  ('2026-11-26', '11:00', 50, 'AGENDADA',  null,                2, 2, 1),
  (current_date + 3, '09:00', 50, 'AGENDADA', null,             1, 1, 1),
  (current_date + 5, '10:00', 50, 'AGENDADA', 'Retorno',        2, 2, 1);

call proc_gerar_pagamento(1);
call proc_gerar_pagamento(2);
call proc_gerar_pagamento(3);
call proc_gerar_pagamento(6);
