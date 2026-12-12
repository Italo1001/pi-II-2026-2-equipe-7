-- Um exemplo de uso para cada termo da base inicial que ainda não tinha exemplo (mesmo estilo da planilha
-- de verbetes aprovados). Idempotente: só insere quando o termo existe e ainda não tem nenhum exemplo.
INSERT INTO exemplo (texto, termo_id)
SELECT v.texto, t.id
FROM (VALUES
  ('Contrato de Compra e Venda', 'As partes assinaram um contrato de compra e venda do apartamento, com pagamento em parcelas.'),
  ('Usucapião', 'Após morar no terreno por mais de quinze anos sem oposição, ele pediu o reconhecimento da usucapião.'),
  ('Prescrição', 'O credor demorou demais para cobrar a dívida na Justiça, e o juiz reconheceu a prescrição.'),
  ('Obrigação Alimentar', 'O pai foi condenado a cumprir a obrigação alimentar e pagar pensão mensal ao filho.'),
  ('Furto', 'O celular foi levado da mesa sem que a vítima percebesse, o que caracteriza furto.'),
  ('Roubo', 'O assaltante ameaçou a vítima com uma faca e levou sua bolsa, praticando roubo.'),
  ('Homicídio', 'O réu foi levado a júri popular acusado de homicídio.'),
  ('Estado de Necessidade', 'Ele arrombou a porta para salvar uma criança do incêndio e agiu em estado de necessidade.'),
  ('Férias', 'Depois de doze meses de trabalho, a empregada tirou trinta dias de férias remuneradas.'),
  ('FGTS', 'Ao ser demitido sem justa causa, o trabalhador sacou o saldo do FGTS.'),
  ('Hora Extra', 'O empregado trabalhou duas horas além da jornada e recebeu o pagamento de hora extra.'),
  ('Rescisão Indireta', 'Como o empregador deixou de pagar os salários por meses, a funcionária pediu a rescisão indireta do contrato.'),
  ('Habeas Corpus', 'O advogado impetrou habeas corpus para libertar o cliente preso ilegalmente.'),
  ('Habeas Data', 'O cidadão impetrou habeas data para corrigir informações erradas sobre ele em um cadastro público.'),
  ('Devido Processo Legal', 'A demissão do servidor foi anulada porque não respeitou o devido processo legal.'),
  ('Liberdade de Expressão', 'O jornalista publicou sua opinião sobre o governo amparado pela liberdade de expressão.'),
  ('Licitação', 'A prefeitura abriu licitação para contratar a empresa que fará a reforma da escola.'),
  ('Improbidade Administrativa', 'O prefeito respondeu a ação de improbidade administrativa por desviar verbas da saúde.'),
  ('Poder de Polícia', 'A vigilância sanitária interditou o restaurante no exercício do poder de polícia.'),
  ('Responsabilidade Civil do Estado', 'O município foi condenado a indenizar o motorista cujo carro caiu em um buraco na via, com base na responsabilidade civil do Estado.'),
  ('IPTU', 'O proprietário pagou o IPTU da casa em cota única no início do ano.'),
  ('IPVA', 'Antes de licenciar o carro, ela quitou o IPVA do ano.'),
  ('Imposto de Renda', 'O contribuinte entregou a declaração do Imposto de Renda dentro do prazo.'),
  ('Fato Gerador', 'A venda da mercadoria foi o fato gerador do imposto devido pela empresa.'),
  ('Recuperação Judicial', 'Endividada, a empresa pediu recuperação judicial para renegociar com os credores e continuar funcionando.'),
  ('Sociedade Limitada', 'Os dois amigos abriram uma sociedade limitada para proteger seus bens pessoais das dívidas do negócio.'),
  ('Título de Crédito', 'O cheque devolvido, por ser título de crédito, foi cobrado diretamente na Justiça.'),
  ('Propriedade Industrial', 'A empresa registrou sua marca no INPI para proteger sua propriedade industrial.'),
  ('Vício do Produto', 'A geladeira parou de funcionar na primeira semana, e o consumidor reclamou do vício do produto.'),
  ('Direito de Arrependimento', 'Ela comprou um tênis pela internet e, em sete dias, exerceu o direito de arrependimento.'),
  ('Prática Abusiva', 'Condicionar a venda do produto à compra de outro é uma prática abusiva.'),
  ('Inversão do Ônus da Prova', 'O juiz determinou a inversão do ônus da prova, e o banco teve de provar que a cobrança era devida.'),
  ('Licenciamento Ambiental', 'A fábrica só pôde começar a operar depois de concluir o licenciamento ambiental.'),
  ('Reserva Legal', 'O fazendeiro manteve a mata nativa em parte da propriedade como reserva legal.'),
  ('Crime Ambiental', 'A empresa foi processada por crime ambiental após despejar resíduos no rio.'),
  ('Princípio do Poluidor-Pagador', 'Com base no princípio do poluidor-pagador, a indústria arcou com a limpeza da área contaminada.'),
  ('Aposentadoria por Idade', 'Ao completar a idade mínima e o tempo de contribuição exigido, ela pediu a aposentadoria por idade ao INSS.'),
  ('Auxílio por Incapacidade Temporária', 'Afastado após uma cirurgia, o trabalhador recebeu auxílio por incapacidade temporária.'),
  ('Salário-Maternidade', 'Após o nascimento da filha, a segurada recebeu o salário-maternidade.'),
  ('Qualidade de Segurado', 'Mesmo desempregado, ele manteve a qualidade de segurado e conseguiu o benefício.')
) AS v(nome, texto)
JOIN termo t ON lower(t.nome) = lower(v.nome)
WHERE NOT EXISTS (SELECT 1 FROM exemplo e WHERE e.termo_id = t.id);
