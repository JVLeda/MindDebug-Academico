# Tópico 2 — Tipos, variáveis, expressões e entrada e saída

## Objetivos

- Relacionar tipos de dados às informações do problema.
- Avaliar expressões com precedência e divisão inteira.
- Planejar entrada, validação e apresentação de resultados.

## Conceitos centrais

A programação imperativa descreve comandos que alteram o estado de uma execução. Uma variável é uma posição identificada por um nome, associada a um tipo e a um valor em determinado momento. O nome permite referenciar essa informação no algoritmo; o tipo delimita representações e operações disponíveis. Um contador de participantes, por exemplo, normalmente exige valores inteiros não negativos, enquanto uma média pode precisar de parte fracionária.

Tipos primitivos representam categorias básicas, como números inteiros, números de ponto flutuante, caracteres e valores lógicos. A escolha deve partir do significado da informação. Uma matrícula contendo zeros à esquerda não deve ser tratada automaticamente como quantidade para cálculos. Mesmo que seus símbolos sejam algarismos, sua função é identificar uma pessoa. A representação escolhida precisa preservar o que o sistema realmente necessita distinguir.

Uma atribuição calcula primeiro uma expressão e depois substitui o valor anterior da variável de destino. Em uma instrução como quantidade recebe quantidade mais um, o valor antigo participa da soma e o resultado passa a ser o novo estado. Isso é válido em um algoritmo, mas não corresponde a uma igualdade algébrica. Já uma comparação verifica uma relação e produz um resultado lógico, sem necessariamente modificar os operandos.

Operadores aritméticos combinam valores numéricos. A precedência define a ordem usual, mas parênteses tornam a intenção explícita. Multiplicação e divisão ocorrem antes de adição e subtração em expressões comuns. Operadores relacionais comparam valores; operadores lógicos combinam condições. Na análise de uma expressão, convém identificar tanto o valor produzido quanto seu tipo, porque o mesmo símbolo pode ter efeitos dependentes dos operandos.

Em Java, a divisão entre dois inteiros produz um quociente inteiro, descartando a parte fracionária em direção a zero. Atribuir esse resultado posteriormente a uma variável decimal não recupera o que foi descartado. Para obter um resultado fracionário, ao menos um operando da divisão precisa ter representação apropriada, como o literal 2.0. Essa distinção é frequente no cálculo de médias e porcentagens.

Entrada e saída completam a relação com o usuário. Ler um valor não garante que ele seja adequado ao problema. Uma quantidade negativa pode ser representável pelo tipo inteiro e ainda ser inválida no domínio. O algoritmo deve prever uma resposta para entradas fora das condições aceitas. Na saída, unidade e significado precisam estar claros: apresentar apenas 15 pode confundir segundos, reais e quantidade de pessoas.

## Exemplos

### Exemplo 1: média com divisão inteira

```java
int soma = 13;
double mediaIncorreta = soma / 2;
double mediaCorreta = soma / 2.0;
```

A primeira média recebe 6.0, pois a divisão inteira ocorre antes da atribuição. A segunda recebe 6.5. Não basta observar o tipo da variável que recebe o resultado; precisamos examinar os operandos no ponto em que a operação acontece.

### Exemplo 2: cálculo de consumo

Um exercício recebe distância de 150 quilômetros e volume de 12 litros. O consumo médio solicitado é distância dividida por volume, resultando em 12,5 quilômetros por litro. Antes do cálculo, o algoritmo verifica se o volume é maior que zero. Um valor zero não deve gerar uma divisão: deve produzir uma mensagem de entrada inválida. A validação não muda a fórmula; protege suas condições de aplicação.

## Síntese

Tipos devem acompanhar o significado da informação.  
Atribuição modifica o estado de uma variável.  
Comparação produz um valor lógico.  
Precedência e parênteses controlam a avaliação de expressões.  
Divisão inteira pode descartar a parte fracionária.  
Entrada válida e saída com unidades fazem parte da solução.

## Para estudar mais

- MEDINA, M.; FERTIG, C. Algoritmos e Programação: Teoria e Prática. 2. ed. Novatec, 2005.
- PEREIRA, S. L. Algoritmos e Lógica de Programação em C: Uma Abordagem Didática. Érica, 2010.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
