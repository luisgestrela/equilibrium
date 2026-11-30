create table convenio (
    cod_convenio          serial primary key,
    nome_convenio         varchar(100) not null unique,
    porcentagem_cobertura numeric(5,2) not null check (porcentagem_cobertura between 0 and 100),
    status_convenio       varchar(10)  not null default 'ATIVO'
                          check (status_convenio in ('ATIVO','INATIVO'))
);

create table psicologo (
    cod_psicologo      serial primary key,
    nome_psicologo     varchar(100)  not null,
    crp                varchar(20)   not null unique,
    valor_sessao       numeric(10,2) not null check (valor_sessao > 0),
    telefone_psicologo varchar(20),
    email_psicologo    varchar(100)
);

create table especialidade (
    cod_especialidade  serial primary key,
    nome_especialidade varchar(80) not null unique
);

create table sala (
    cod_sala    serial primary key,
    nome_sala   varchar(50) not null unique,
    status_sala varchar(15) not null default 'DISPONIVEL'
                check (status_sala in ('DISPONIVEL','INDISPONIVEL'))
);

create table paciente (
    cod_paciente             serial primary key,
    nome_paciente            varchar(100) not null,
    cpf                      char(11)     not null unique,
    data_nascimento          date         not null,
    telefone_paciente        varchar(20),
    email_paciente           varchar(100),
    fk_convenio_cod_convenio integer references convenio(cod_convenio) on delete set null
);

create table psicologo_especialidade (
    fk_psicologo_cod_psicologo         integer not null references psicologo(cod_psicologo) on delete cascade,
    fk_especialidade_cod_especialidade integer not null references especialidade(cod_especialidade) on delete cascade,
    primary key (fk_psicologo_cod_psicologo, fk_especialidade_cod_especialidade)
);

create table sessao (
    cod_sessao                 serial primary key,
    data                       date    not null,
    hora_inicio                time    not null,
    duracao                    integer not null check (duracao > 0),
    status                     varchar(10) not null default 'AGENDADA'
                               check (status in ('AGENDADA','REALIZADA','FALTA','CANCELADA')),
    obs                        text,
    fk_paciente_cod_paciente   integer not null references paciente(cod_paciente) on delete cascade,
    fk_psicologo_cod_psicologo integer not null references psicologo(cod_psicologo) on delete cascade,
    fk_sala_cod_sala           integer not null references sala(cod_sala) on delete cascade
);

create table pagamento (
    cod_pagamento        serial primary key,
    valor_total          numeric(10,2) not null check (valor_total >= 0),
    valor_convenio       numeric(10,2) not null check (valor_convenio >= 0),
    valor_paciente       numeric(10,2) not null check (valor_paciente >= 0),
    tipo_pagamento       varchar(10) check (tipo_pagamento in ('DEBITO','CREDITO','PIX')),
    data_pagamento       date,
    status_pagamento     varchar(10) not null default 'PENDENTE'
                         check (status_pagamento in ('PENDENTE','PAGO')),
    fk_sessao_cod_sessao integer not null unique references sessao(cod_sessao) on delete cascade
);
