# Tópico 1 — Organização de computadores e pseudocódigo

## Objetivos

- Distinguir memória, processamento e entrada/saída.
- Representar uma solução finita em pseudocódigo.
- Rastrear entradas, estados intermediários e saídas.

## Conceitos centrais

Um computador executa instruções representadas em uma linguagem que seu processador consegue interpretar. A unidade central de processamento coordena operações, realiza cálculos e compara valores. A memória principal mantém instruções e dados necessários durante a execução. Dispositivos de entrada fornecem informações, como as teclas pressionadas; dispositivos de saída apresentam resultados, como os caracteres na tela. Esses papéis são diferentes, embora cooperem na mesma tarefa.

A memória principal não deve ser confundida com armazenamento persistente. Um arquivo pode permanecer em uma unidade de armazenamento depois que um programa termina. Já as variáveis de uma execução representam estados temporários usados no processamento. Aumentar a capacidade de armazenamento não corrige uma decisão lógica errada. Da mesma forma, um processador mais rápido pode apenas produzir mais depressa um resultado incorreto quando as instruções estão erradas.

Um algoritmo é uma sequência organizada de passos para resolver um problema dentro de condições definidas. Precisamos identificar quais entradas são aceitas, que transformação será feita e qual saída é esperada. A descrição deve evitar ambiguidades: “calcule a situação” não informa quais valores comparar. Uma especificação melhor declara, por exemplo, que duas notas válidas serão somadas e divididas por dois, produzindo uma média aritmética.

Pseudocódigo é uma forma textual de representar essa lógica sem depender da sintaxe completa de uma linguagem. Palavras como leia, escreva e fim servem como convenções didáticas. O importante é usar uma notação consistente, explicar suas operações e não misturar significados. A seta de atribuição indica que o valor calculado à direita será guardado na variável à esquerda. Ela não expressa uma igualdade matemática permanente.

Antes de programar, um teste de mesa acompanha cada instrução. Registra-se o estado das variáveis depois de cada passo e compara-se a saída obtida com o resultado previsto. Esse procedimento encontra erros de ordem, de cálculo e de interpretação do enunciado. Escolher entradas simples ajuda a conferir manualmente os cálculos. Também é necessário testar casos que representem os limites previstos pelo problema, sem inventar comportamento para entradas não especificadas.

Uma solução não fica completa apenas porque produz uma resposta para um exemplo. É preciso perguntar se cada entrada válida recebe tratamento e se a execução termina. Em tarefas sem repetição, a ordem dos passos já esclarece boa parte dessas questões. Quando há repetição, precisamos conhecer a condição de parada. A relação entre organização do computador e algoritmo está justamente na execução ordenada de operações elementares sobre estados bem definidos.

## Exemplos

### Exemplo 1: média de duas notas

```text
leia nota1, nota2
media <- (nota1 + nota2) / 2
escreva media
```

Para entradas 6 e 8, a soma é 14 e a saída é 7. O teclado representa entrada, o cálculo ocorre no processamento e a tela representa saída. As variáveis guardam os valores necessários durante a execução. Observe que os parênteses fazem a soma ocorrer antes da divisão.

### Exemplo 2: troca de valores

```text
auxiliar <- a
a <- b
b <- auxiliar
```

Com a igual a 3 e b igual a 9, a variável auxiliar preserva o 3 antes de a receber 9. Ao final, b recebe 3. Se fizéssemos apenas a receber b e depois b receber a, os dois ficariam com 9. O teste de mesa evidencia a perda de informação e explica por que a ordem precisa ser planejada.

## Síntese

Memória mantém estados usados pela execução.  
Processamento transforma e compara esses valores.  
Entrada e saída conectam o programa ao ambiente.  
Algoritmos exigem passos claros e uma saída definida.  
Pseudocódigo torna a lógica independente da sintaxe final.  
O teste de mesa verifica a ordem das operações e seus resultados.

## Para estudar mais

- MEDINA, M.; FERTIG, C. Algoritmos e Programação: Teoria e Prática. 2. ed. Novatec, 2005.
- PEREIRA, S. L. Algoritmos e Lógica de Programação em C: Uma Abordagem Didática. Érica, 2010.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
