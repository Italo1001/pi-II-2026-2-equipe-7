INSERT INTO area_direito (nome) VALUES
('Direito Civil'),
('Direito Penal'),
('Direito Trabalhista'),
('Direito Constitucional'),
('Direito Administrativo'),
('Direito Tributário'),
('Direito Empresarial'),
('Direito do Consumidor'),
('Direito Ambiental'),
('Direito Previdenciário');

INSERT INTO categoria (nome) VALUES
('Contratos'),
('Crimes'),
('Direitos Fundamentais'),
('Relações de Trabalho'),
('Tributos'),
('Empresas'),
('Consumidor'),
('Meio Ambiente'),
('Previdência'),
('Responsabilidade Civil');

INSERT INTO termo (
    nome,
    definicao_tecnica,
    explicacaoClara,
    area_direito_id,
    categoria_id,
    fonte
) VALUES

(
    'Dano Moral',
    'Lesão a direitos da personalidade que pode gerar obrigação de indenizar.',
    'É um prejuízo causado a aspectos como honra, imagem ou dignidade de uma pessoa.',
    1, 10, 'Código Civil'
),
(
    'Legítima Defesa',
    'Excludente de ilicitude caracterizada pelo uso moderado dos meios necessários para repelir injusta agressão.',
    'É a possibilidade de se defender de uma agressão injusta usando os meios necessários e de forma moderada.',
    2, 2, 'Código Penal'
),
(
    'Aviso Prévio',
    'Comunicação antecipada da rescisão do contrato de trabalho, observados os requisitos legais.',
    'É o período de aviso dado antes do encerramento de um contrato de trabalho.',
    3, 4, 'CLT'
),
(
    'Mandado de Segurança',
    'Remédio constitucional destinado à proteção de direito líquido e certo não amparado por habeas corpus ou habeas data.',
    'É uma ação utilizada para proteger determinado direito quando uma autoridade pratica ou ameaça praticar um ato ilegal.',
    4, 3, 'Constituição Federal'
),
(
    'Servidor Público',
    'Pessoa legalmente investida em cargo ou função pública, conforme as normas aplicáveis.',
    'É a pessoa que exerce uma função ou ocupa um cargo dentro da Administração Pública.',
    5, 6, 'Legislação Administrativa'
),
(
    'ICMS',
    'Imposto de competência dos Estados e do Distrito Federal incidente sobre determinadas operações e prestações.',
    'É um imposto estadual aplicado, entre outras situações, sobre determinadas operações com mercadorias e serviços.',
    6, 5, 'Legislação Tributária'
),
(
    'Falência',
    'Processo judicial destinado à liquidação do patrimônio de empresário ou sociedade empresária em situação de insolvência.',
    'É um processo utilizado quando uma empresa não consegue cumprir suas obrigações e precisa ter seu patrimônio organizado e liquidado conforme a lei.',
    7, 6, 'Lei de Falências'
),
(
    'Propaganda Enganosa',
    'Publicidade inteira ou parcialmente falsa ou capaz de induzir o consumidor a erro sobre características de produto ou serviço.',
    'É uma publicidade que apresenta informações falsas ou que pode levar o consumidor a entender algo diferente da realidade.',
    8, 7, 'Código de Defesa do Consumidor'
),
(
    'Área de Preservação Permanente',
    'Área protegida, coberta ou não por vegetação nativa, destinada a preservar recursos ambientais e funções ecológicas.',
    'É uma área que recebe proteção especial para conservar recursos naturais e ambientais.',
    9, 8, 'Código Florestal'
),
(
    'Pensão por Morte',
    'Benefício previdenciário devido aos dependentes do segurado em razão de seu falecimento, observados os requisitos legais.',
    'É um benefício que pode ser pago aos dependentes de uma pessoa segurada que faleceu.',
    10, 9, 'Legislação Previdenciária'
),

-- DIREITO CIVIL
(
    'Contrato de Compra e Venda',
    'Negócio jurídico pelo qual uma parte se obriga a transferir o domínio de determinado bem, mediante pagamento de preço.',
    'É um acordo em que uma pessoa vende um bem e outra paga por ele.',
    1, 1, 'Código Civil'
),
(
    'Usucapião',
    'Forma originária de aquisição da propriedade pela posse prolongada, contínua e preenchimento dos requisitos legais.',
    'É a possibilidade de adquirir a propriedade de um bem após possuí-lo durante determinado período, cumprindo os requisitos da lei.',
    1, 10, 'Código Civil'
),
(
    'Prescrição',
    'Extinção da pretensão de exigir judicialmente um direito em razão do decurso do prazo legal.',
    'É quando alguém perde a possibilidade de exigir judicialmente determinado direito porque deixou passar o prazo previsto em lei.',
    1, 10, 'Código Civil'
),
(
    'Obrigação Alimentar',
    'Dever jurídico de prestar alimentos a pessoa que não possui meios suficientes para sua própria subsistência, conforme os requisitos legais.',
    'É o dever de ajudar financeiramente alguém que precisa de recursos para se manter, como pode ocorrer entre pais e filhos.',
    1, 10, 'Código Civil'
),

-- DIREITO PENAL
(
    'Furto',
    'Subtração de coisa alheia móvel para si ou para outra pessoa, sem violência ou grave ameaça.',
    'É pegar um objeto que pertence a outra pessoa sem autorização e sem utilizar violência ou ameaça.',
    2, 2, 'Código Penal'
),
(
    'Roubo',
    'Subtração de coisa móvel alheia mediante grave ameaça ou violência à pessoa, ou após reduzi-la à impossibilidade de resistência.',
    'É quando alguém toma um bem de outra pessoa utilizando violência ou ameaça.',
    2, 2, 'Código Penal'
),
(
    'Homicídio',
    'Conduta de matar alguém, podendo apresentar diferentes modalidades conforme as circunstâncias previstas em lei.',
    'É o ato de causar a morte de outra pessoa.',
    2, 2, 'Código Penal'
),
(
    'Estado de Necessidade',
    'Excludente de ilicitude caracterizada pela prática de fato para salvar direito próprio ou alheio de perigo atual, nas condições legais.',
    'É uma situação em que alguém pratica um ato para proteger um direito diante de um perigo atual, desde que cumpra os requisitos legais.',
    2, 2, 'Código Penal'
),

-- DIREITO TRABALHISTA
(
    'Férias',
    'Período anual de descanso remunerado concedido ao empregado após o cumprimento do período aquisitivo previsto em lei.',
    'É o período de descanso remunerado a que o trabalhador tem direito após completar o tempo exigido pela legislação.',
    3, 4, 'CLT'
),
(
    'FGTS',
    'Fundo constituído por depósitos mensais realizados pelo empregador em conta vinculada do trabalhador.',
    'É um fundo formado por depósitos feitos pelo empregador e que pode ser sacado em situações previstas em lei.',
    3, 4, 'Lei nº 8.036/1990'
),
(
    'Hora Extra',
    'Tempo de trabalho que excede a jornada normal contratual ou legal, sujeito à remuneração adicional conforme a legislação.',
    'É o período em que o trabalhador permanece trabalhando além da sua jornada normal.',
    3, 4, 'CLT'
),
(
    'Rescisão Indireta',
    'Forma de encerramento do contrato de trabalho por iniciativa do empregado em razão de falta grave praticada pelo empregador.',
    'É quando o trabalhador encerra o contrato porque o empregador cometeu uma falta grave prevista em lei.',
    3, 4, 'CLT'
),

-- DIREITO CONSTITUCIONAL
(
    'Habeas Corpus',
    'Remédio constitucional destinado à proteção da liberdade de locomoção diante de ilegalidade ou abuso de poder.',
    'É uma medida judicial utilizada para proteger alguém que sofre ou está ameaçado de sofrer restrição ilegal à sua liberdade de ir e vir.',
    4, 3, 'Constituição Federal'
),
(
    'Habeas Data',
    'Remédio constitucional destinado a assegurar o conhecimento ou a retificação de informações pessoais constantes de registros ou bancos de dados governamentais ou de caráter público.',
    'É uma ação que permite conhecer ou corrigir informações pessoais armazenadas em determinados bancos de dados.',
    4, 3, 'Constituição Federal'
),
(
    'Devido Processo Legal',
    'Garantia constitucional que assegura que ninguém será privado da liberdade ou de seus bens sem o devido processo legal.',
    'É o direito de passar por um processo que respeite as regras legais e garanta a defesa das pessoas envolvidas.',
    4, 3, 'Constituição Federal'
),
(
    'Liberdade de Expressão',
    'Direito fundamental que assegura a manifestação do pensamento, observados os limites constitucionais e legais.',
    'É o direito de expressar opiniões e pensamentos, respeitando os limites estabelecidos pela legislação.',
    4, 3, 'Constituição Federal'
),

-- DIREITO ADMINISTRATIVO
(
    'Licitação',
    'Procedimento administrativo destinado à seleção da proposta mais vantajosa para a Administração Pública, conforme a legislação.',
    'É um processo utilizado pelo governo para contratar serviços, comprar produtos ou realizar obras, seguindo regras específicas.',
    5, 6, 'Lei nº 14.133/2021'
),
(
    'Improbidade Administrativa',
    'Ato ilícito praticado por agente público ou terceiro que se enquadre nas hipóteses legais de improbidade administrativa.',
    'É uma conduta ilegal que viola os deveres da Administração Pública e pode gerar sanções previstas em lei.',
    5, 6, 'Lei nº 8.429/1992'
),
(
    'Poder de Polícia',
    'Atividade da Administração Pública que limita ou disciplina direitos e atividades individuais em benefício do interesse público.',
    'É o poder que o Estado possui para estabelecer limites a determinadas atividades particulares em benefício da sociedade.',
    5, 6, 'Código Tributário Nacional'
),
(
    'Responsabilidade Civil do Estado',
    'Dever estatal de reparar danos causados por seus agentes a terceiros, nos termos e limites previstos na Constituição.',
    'É a obrigação do Estado de indenizar alguém quando uma ação de seus agentes causa um dano que gera responsabilidade.',
    5, 10, 'Constituição Federal'
),

-- DIREITO TRIBUTÁRIO
(
    'IPTU',
    'Imposto municipal incidente sobre a propriedade, o domínio útil ou a posse de bem imóvel localizado em zona urbana.',
    'É um imposto cobrado pelos municípios sobre imóveis localizados em áreas urbanas.',
    6, 5, 'Código Tributário Nacional'
),
(
    'IPVA',
    'Imposto de competência dos Estados e do Distrito Federal incidente sobre a propriedade de veículos automotores.',
    'É um imposto cobrado anualmente dos proprietários de veículos automotores.',
    6, 5, 'Constituição Federal'
),
(
    'Imposto de Renda',
    'Tributo federal incidente sobre a renda e os proventos de qualquer natureza, observadas as regras legais.',
    'É um imposto cobrado sobre determinados rendimentos recebidos por pessoas físicas e jurídicas.',
    6, 5, 'Legislação do Imposto de Renda'
),
(
    'Fato Gerador',
    'Situação definida em lei como necessária e suficiente para o surgimento da obrigação tributária principal.',
    'É o acontecimento que, quando ocorre, faz surgir a obrigação de pagar determinado tributo.',
    6, 5, 'Código Tributário Nacional'
),

-- DIREITO EMPRESARIAL
(
    'Recuperação Judicial',
    'Procedimento judicial destinado a viabilizar a superação da situação de crise econômico-financeira do empresário ou da sociedade empresária.',
    'É um processo que permite a uma empresa em dificuldades tentar reorganizar suas dívidas e continuar funcionando.',
    7, 6, 'Lei nº 11.101/2005'
),
(
    'Sociedade Limitada',
    'Sociedade empresária constituída por pessoas cuja responsabilidade é limitada ao valor de suas quotas, observadas as disposições legais.',
    'É uma empresa formada por sócios cuja responsabilidade geralmente está limitada ao valor das quotas que possuem.',
    7, 6, 'Código Civil'
),
(
    'Título de Crédito',
    'Documento necessário ao exercício do direito literal e autônomo nele mencionado, conforme suas características legais.',
    'É um documento que representa um direito de crédito, como ocorre com determinados títulos utilizados em operações comerciais.',
    7, 6, 'Código Civil'
),
(
    'Propriedade Industrial',
    'Conjunto de direitos relativos a marcas, patentes, desenhos industriais e demais institutos protegidos pela legislação específica.',
    'É a proteção legal de criações e sinais utilizados na atividade empresarial, como marcas e invenções.',
    7, 6, 'Lei nº 9.279/1996'
),

-- DIREITO DO CONSUMIDOR
(
    'Vício do Produto',
    'Defeito de qualidade ou quantidade que torne o produto impróprio ou inadequado ao consumo ou diminua seu valor.',
    'É quando um produto apresenta um problema que prejudica seu funcionamento, qualidade ou utilização.',
    8, 7, 'Código de Defesa do Consumidor'
),
(
    'Direito de Arrependimento',
    'Direito do consumidor de desistir de determinadas contratações realizadas fora do estabelecimento comercial no prazo legal.',
    'É o direito de desistir de uma compra feita fora da loja física, como pela internet, dentro do prazo previsto em lei.',
    8, 7, 'Código de Defesa do Consumidor'
),
(
    'Prática Abusiva',
    'Conduta do fornecedor que se enquadra nas hipóteses vedadas pelo Código de Defesa do Consumidor.',
    'É uma atitude de uma empresa que desrespeita os direitos do consumidor, como exigir uma vantagem excessiva.',
    8, 7, 'Código de Defesa do Consumidor'
),
(
    'Inversão do Ônus da Prova',
    'Possibilidade de atribuir ao fornecedor o encargo probatório em favor do consumidor, quando presentes os requisitos legais.',
    'É a possibilidade de o juiz determinar que a empresa apresente provas que normalmente caberiam ao consumidor apresentar.',
    8, 7, 'Código de Defesa do Consumidor'
),

-- DIREITO AMBIENTAL
(
    'Licenciamento Ambiental',
    'Procedimento administrativo destinado a licenciar atividades ou empreendimentos que utilizem recursos ambientais ou possam causar degradação ambiental.',
    'É um processo pelo qual o órgão ambiental avalia e autoriza determinadas atividades que podem afetar o meio ambiente.',
    9, 8, 'Lei Complementar nº 140/2011'
),
(
    'Reserva Legal',
    'Área localizada no interior de propriedade ou posse rural, delimitada nos termos da legislação, destinada à conservação da vegetação nativa.',
    'É uma parte de um imóvel rural que deve manter vegetação nativa conforme as exigências da legislação ambiental.',
    9, 8, 'Código Florestal'
),
(
    'Crime Ambiental',
    'Conduta que viola as normas de proteção ambiental e está tipificada como infração penal na legislação específica.',
    'É uma ação proibida por lei que causa danos ao meio ambiente ou desrespeita sua proteção.',
    9, 8, 'Lei nº 9.605/1998'
),
(
    'Princípio do Poluidor-Pagador',
    'Princípio ambiental segundo o qual o responsável pela poluição deve suportar os custos de prevenção e reparação dos danos ambientais.',
    'Significa que quem causa poluição deve assumir os custos necessários para prevenir ou reparar os danos ambientais.',
    9, 8, 'Política Nacional do Meio Ambiente'
),

-- DIREITO PREVIDENCIÁRIO
(
    'Aposentadoria por Idade',
    'Benefício previdenciário concedido ao segurado que cumpre os requisitos legais de idade e tempo de contribuição ou carência.',
    'É um benefício concedido ao trabalhador que atinge a idade exigida e cumpre os demais requisitos da legislação previdenciária.',
    10, 9, 'Legislação Previdenciária'
),
(
    'Auxílio por Incapacidade Temporária',
    'Benefício previdenciário devido ao segurado que fica temporariamente incapacitado para o trabalho ou atividade habitual, observados os requisitos legais.',
    'É um benefício pago ao segurado que fica temporariamente impossibilitado de trabalhar por motivo de saúde, quando cumpre os requisitos legais.',
    10, 9, 'Lei nº 8.213/1991'
),
(
    'Salário-Maternidade',
    'Benefício previdenciário devido à segurada em razão de parto, adoção, guarda judicial para fins de adoção ou outras hipóteses legais.',
    'É um benefício pago à segurada durante o período previsto em lei em situações como nascimento ou adoção de uma criança.',
    10, 9, 'Lei nº 8.213/1991'
),
(
    'Qualidade de Segurado',
    'Condição jurídica daquele que mantém vínculo de proteção com o Regime Geral de Previdência Social, conforme os requisitos legais.',
    'É a condição de quem está protegido pelo sistema previdenciário, cumprindo as regras necessárias para manter essa proteção.',
    10, 9, 'Lei nº 8.213/1991'
);

INSERT INTO exemplo (texto, termo_id) VALUES
(
    'Uma pessoa pode buscar indenização quando sofre um dano moral comprovado em determinadas situações.',
    1
),
(
    'Uma pessoa que reage moderadamente para se proteger de uma agressão injusta pode alegar legítima defesa.',
    2
),
(
    'Quando o empregador encerra o contrato sem justa causa, pode existir a obrigação de conceder aviso prévio.',
    3
),
(
    'Uma pessoa pode utilizar o mandado de segurança para proteger um direito líquido e certo diante de ato ilegal de autoridade.',
    4
),
(
    'Um servidor público pode exercer suas funções em um órgão da Administração Pública conforme as regras do cargo.',
    5
),
(
    'Uma operação comercial que se enquadre nas hipóteses previstas em lei pode estar sujeita à cobrança de ICMS.',
    6
),
(
    'Uma empresa que não consegue cumprir suas obrigações pode ser submetida a um processo de falência.',
    7
),
(
    'Um consumidor que compra um produto fora do estabelecimento comercial pode, em determinadas situações, desistir da compra dentro do prazo legal.',
    8
),
(
    'Uma área classificada como Área de Preservação Permanente recebe proteção legal para conservar recursos ambientais, como margens de rios e encostas.',
    9
),
(
    'Um segurado que cumpre os requisitos previstos na legislação pode ter direito à aposentadoria.',
    10
);


-- Senha de desenvolvimento dos administradores: senha123 (hash BCrypt).
INSERT INTO administrador (nome, email, senha) VALUES
('Pedro Maciel', 'pedro.maciel@jurisfacil.com', '$2a$10$LhXN5b76QQqQKaoIzIn/duwf0Xo5PycfRcEkKxRQW5YWGRLv0vZd2'),
('Italo Costa', 'italo.costa@jurisfacil.com', '$2a$10$9r0DpzwacfvUubUzkKd8POORjO2KAgA4Ebqiv.9/meo7Lgzt2DNA.'),
('Vinicius Azevedo', 'vinicius.azevedo@jurisfacil.com', '$2a$10$2FlZusjt.S8J9bHWa4pRrumQdymYGWEjghG13utcqc6CWtsYcgBCC'),
('Felipe Gabriel', 'felipe.gabriel@jurisfacil.com', '$2a$10$r9G/zSPUj1.oYX/x.nnkxOEcrfBEpJhmHug3.18bE9mgsEP4L2Gb.'),
('Juan Alves', 'juan.alves@jurisfacil.com', '$2a$10$ycSxm0jWqVyZa8CqNEotr.SrGAM6.6dTTLpBHrEjUc4P1RFReuTgS'),
('Rykelme Gonçalves', 'rykelme.goncalves@jurisfacil.com', '$2a$10$sxGCunbzyd2ieluqRXv34uW8hRK3XG6XpHSi7SXQ47bND.B6LmKX2'),
('Caliel Ximenes', 'caliel.ximenes@jurisfacil.com', '$2a$10$uRqPkrmUOiavZkcTgzpbguI7b86EopGpRh1pJQCIipPSUL.YGgW/q'),
('Luiz Felipe', 'luiz.felipe@jurisfacil.com', '$2a$10$YCcmi7QfwCNbBTiWKrtmke980nlcfSB94rs2xvWwOGhjBL/ZSFgOS'),
('Larissa', 'larissa@jurisfacil.com', '$2a$10$sM0gDKT8g3VqFHpN.ZvTz.9TghoU1j9qqM9Vgqz0qm..O1tgjJ3Ty'),
('Administrador Teste', 'teste@jurisfacil.com', '$2a$10$IjMP22yXDMLXzoyjxoZ69OLIUHIE8eitdQNWz64OtUomCb1ZYkyp2');