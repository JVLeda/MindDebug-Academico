# Tópico 1 — SGBD e modelagem conceitual

## Objetivos

- Distinguir banco de dados, SGBD e aplicação.
- Identificar entidades, atributos e relacionamentos no domínio.
- Validar cardinalidades com regras e exemplos concretos.

## Conceitos centrais

Um banco de dados é uma coleção organizada de dados relacionados. O sistema gerenciador de banco de dados, ou SGBD, oferece mecanismos para definir estruturas, consultar informações e controlar operações sobre essa coleção. A aplicação utiliza esses serviços para atender tarefas dos usuários. Separar esses papéis ajuda a perceber que uma tela não é o próprio banco, e que as regras importantes não deveriam depender exclusivamente do preenchimento correto de um formulário.

A arquitetura de um sistema de banco de dados pode ser estudada em níveis de abstração. O nível externo apresenta visões adequadas a usuários ou funções. O nível conceitual descreve a organização lógica global. O nível interno trata de como os dados são armazenados. Essa separação permite discutir o significado de uma informação sem decidir imediatamente a posição de um arquivo em disco. Independência de dados significa reduzir a necessidade de alterar aplicações diante de certas mudanças de representação.

Na modelagem conceitual, uma entidade representa algo distinguível no domínio, como estudante ou disciplina. Um tipo de entidade descreve características compartilhadas; uma ocorrência representa um caso particular. Atributos descrevem propriedades relevantes, e um identificador distingue ocorrências. O nome de uma pessoa pode ser importante para apresentação, mas normalmente não garante identificação única. A escolha de identificadores deve refletir regras verificáveis do domínio.

Relacionamentos expressam associações entre entidades. Uma matrícula associa um estudante a uma disciplina, podendo possuir atributos próprios, como data ou situação. Não devemos transformar automaticamente toda palavra de um enunciado em entidade. Primeiro verificamos se há identidade, propriedades e associações que justifiquem a representação. Um conceito dependente de outro pode exigir tratamento diferente de um objeto com existência e identificação próprias.

Cardinalidades descrevem quantas ocorrências podem participar de uma associação. Se um estudante pode cursar várias disciplinas e cada disciplina pode receber vários estudantes, o relacionamento é muitos para muitos. A participação mínima informa se a associação é obrigatória ou opcional. Dizer que uma disciplina possui no máximo um professor não esclarece, sozinho, se ela pode existir temporariamente sem professor. As duas decisões precisam ser registradas separadamente.

Um modelo deve ser validado com perguntas e exemplos antes de virar esquema relacional. Quem pode existir sem quem? O que identifica uma ocorrência? Uma mesma associação pode acontecer duas vezes? Que mudanças precisam ser registradas no tempo? Responder a essas perguntas reduz ambiguidades que poderiam aparecer apenas depois da implementação. O diagrama organiza a discussão, mas não substitui o entendimento compartilhado das regras que ele representa.

## Exemplos

### Exemplo 1: matrícula com atributo próprio

Considere a estudante Joana e a disciplina Banco de Dados. A data de matrícula descreve a associação entre as duas ocorrências, e não uma propriedade permanente de Joana ou da disciplina. Se Joana cursar outra disciplina em outra data, precisaremos manter as duas informações sem sobrescrever uma pela outra. Esse cenário justifica colocar a data no relacionamento de matrícula.

### Exemplo 2: identificadores e cardinalidades

Uma biblioteca fictícia registra obras e exemplares físicos. O título pode se repetir entre obras; o código de exemplar identifica cada unidade emprestável. Uma obra pode possuir vários exemplares, enquanto cada exemplar pertence a uma obra. O modelo deve esclarecer se uma obra pode ser cadastrada antes da chegada de seu primeiro exemplar. Essa pergunta define a participação mínima e afeta quais estados o sistema aceita.

## Síntese

Banco de dados, SGBD e aplicação têm papéis distintos.  
Abstrações separam visões, organização lógica e armazenamento.  
Entidades representam ocorrências distinguíveis do domínio.  
Atributos e identificadores exigem significado definido.  
Relacionamentos podem ter atributos próprios.  
Cardinalidades e exemplos validam as regras antes das tabelas.

## Para estudar mais

- DATE, C. J.; VIEIRA, D. Introdução a sistemas de banco de dados. 8. ed. Campus, 2004.
- ELMASRI, R.; NAVATHE, S. B. Sistemas de banco de dados. 4. ed. Pearson Addison-Wesley, 2005.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
