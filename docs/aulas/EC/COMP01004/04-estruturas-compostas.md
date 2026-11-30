# Tópico 4 — Vetores, matrizes, registros e tipos abstratos

## Objetivos

- Escolher entre vetor, matriz e registro para um problema.
- Percorrer índices válidos e distinguir capacidade de ocupação.
- Descrever operações e regras de um tipo abstrato de dados.

## Conceitos centrais

Uma informação composta reúne valores que precisam ser tratados em conjunto. Em um vetor, elementos de um mesmo tipo são organizados em uma sequência e acessados por índices. A posição identifica onde está um elemento; seu conteúdo é o dado armazenado. Essa diferença impede confundir, por exemplo, a posição de uma nota no vetor com o valor da nota. O intervalo válido depende da convenção da linguagem escolhida.

Em Java, um vetor com comprimento quatro possui índices de zero a três. O comprimento indica quantas posições existem, não o maior índice válido. Uma tentativa de acessar a posição quatro ultrapassa seus limites. Percorrer todos os elementos exige iniciar no índice zero e continuar enquanto o índice for menor que o comprimento. Nos exemplos em pseudocódigo, a convenção também deve ser declarada para evitar que o estudante combine limites incompatíveis.

Uma matriz acrescenta dimensões à organização dos dados. Uma tabela de temperaturas, com dias nas linhas e horários nas colunas, precisa de dois índices para localizar uma medição. O significado de cada dimensão deve ser definido antes do processamento. Para calcular a média de um dia, percorremos suas colunas; para comparar um horário ao longo dos dias, percorremos as linhas naquela coluna. Trocar esses percursos pode produzir um valor numérico válido, mas responder a outra pergunta.

Registros agrupam campos que descrevem uma mesma entidade e podem ter tipos distintos. Um estudante pode ter nome, matrícula e média. Esses campos não são elementos intercambiáveis de um vetor de notas: cada um possui função própria. A estrutura permite manipular o conjunto sem abandonar o significado individual de seus componentes. A distinção entre uma coleção de entidades e os campos de uma entidade é central na modelagem de dados em memória.

Também precisamos distinguir capacidade e quantidade ocupada. Um vetor reservado para cem resultados pode conter apenas doze resultados válidos. Calcular a média usando o comprimento total, nesse caso, incluiria posições que não representam observações. O algoritmo deve manter a quantidade efetiva de elementos e estabelecer quais posições estão ocupadas. Essa regra faz parte da representação escolhida e precisa orientar inserções, consultas e percursos.

Um tipo abstrato de dados descreve valores, operações permitidas e regras de comportamento sem obrigar uma representação interna específica. Uma pilha, por exemplo, oferece inserção e retirada no topo, com saída do último elemento inserido. Ela pode ser representada por vetor e um índice de topo, mas essa escolha não define sozinha o conceito. O usuário da pilha depende do contrato das operações, inclusive do tratamento de pilha vazia ou cheia.

## Exemplos

### Exemplo 1: maior elemento

```text
notas = [6, 9, 7]
maior <- notas[0]
para i de 1 ate 2 faça
    se notas[i] > maior então
        maior <- notas[i]
    fim
fim
```

A inicialização usa um elemento existente. Isso é mais geral que começar com zero, especialmente quando o problema admite números negativos. Para vetor vazio, o algoritmo precisaria de uma regra anterior, pois não existe primeiro elemento.

### Exemplo 2: matriz e registro

Uma matriz com duas turmas e três avaliações guarda seis notas. Para obter a média da primeira turma, somam-se as três colunas de sua linha e divide-se por três. Já um registro de aluno reúne matrícula e nome, informações de naturezas distintas. Um vetor de registros pode representar vários alunos, mantendo os campos de cada pessoa associados em uma mesma posição.

## Síntese

Vetores usam índices para acessar elementos homogêneos.  
Matrizes exigem significado claro para cada dimensão.  
Registros agrupam campos de uma mesma entidade.  
Comprimento e maior índice não são iguais em Java.  
Capacidade reservada pode exceder a ocupação real.  
Tipos abstratos definem operações e regras independentemente da implementação.

## Para estudar mais

- MEDINA, M.; FERTIG, C. Algoritmos e Programação: Teoria e Prática. 2. ed. Novatec, 2005.
- PEREIRA, S. L. Algoritmos e Lógica de Programação em C: Uma Abordagem Didática. Érica, 2010.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
