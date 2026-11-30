# Tópico 3 — Condicionais e laços de repetição

## Objetivos

- Construir decisões com condições não ambíguas.
- Distinguir contador, acumulador e condição de parada.
- Testar limites e justificar a terminação de laços.

## Conceitos centrais

O fluxo de controle determina quais instruções são executadas e em que ordem. Em uma sequência simples, o programa segue o próximo comando. Uma estrutura condicional introduz uma escolha baseada em uma expressão lógica. Se a condição é verdadeira, executa-se um bloco; caso contrário, pode ser executado outro. O planejamento dos caminhos deve considerar todos os casos relevantes, incluindo os valores exatamente iguais aos limites.

Uma decisão entre aprovado e reprovado, por exemplo, depende de uma regra explícita. Se a aprovação exige média maior ou igual a sete, uma média exatamente sete pertence ao primeiro caminho. Trocar maior ou igual por apenas maior altera a regra. Para várias faixas, a ordem das condições também importa: uma condição muito ampla, colocada primeiro, pode impedir que uma faixa mais específica seja alcançada.

Estruturas de repetição executam um bloco mais de uma vez. Em um laço com teste no início, o corpo pode não executar nenhuma vez. A cada avaliação, a condição decide se o próximo ciclo ocorrerá. Para compreender esse comportamento, separamos três partes: inicialização do estado, condição de continuação e atualização que aproxima a execução do término. A ausência de atualização pode manter a condição verdadeira indefinidamente.

Contadores registram quantas ocorrências foram observadas; acumuladores combinam valores, como uma soma. Embora ambos sejam variáveis atualizadas durante um laço, seus papéis não são iguais. Para somar cinco notas, o contador acompanha quantas notas foram lidas e o acumulador acompanha o total. Inicializar o acumulador dentro do corpo apagaria a contribuição das iterações anteriores e mudaria o resultado.

Uma repetição pode ser controlada por quantidade conhecida ou por um valor sentinela. No primeiro caso, o número de elementos determina o limite. No segundo, um valor especial sinaliza que a leitura terminou. O sentinela não deve ser confundido com um dado comum, salvo quando o enunciado definir isso expressamente. Também é necessário prever a possibilidade de nenhum dado válido ser fornecido antes da parada.

Para verificar um laço, faça um teste de mesa registrando estado inicial, condição, execução do corpo e estado atualizado. Use casos com zero, um e vários elementos quando forem válidos. Identifique o que permanece verdadeiro ao longo da repetição, como “a soma contém exatamente os valores já processados”. Essa afirmação ajuda a justificar o resultado final, em vez de depender apenas da impressão de que o código parece correto.

## Exemplos

### Exemplo 1: soma de uma sequência curta

```text
soma <- 0
i <- 1
enquanto i <= 3 faça
    soma <- soma + i
    i <- i + 1
fim
```

As somas intermediárias são 1, 3 e 6. Após o terceiro ciclo, i vale 4 e a condição fica falsa. Se o incremento fosse retirado, i permaneceria 1 e o algoritmo não terminaria. Se a condição fosse i menor que 3, o número 3 não participaria da soma.

### Exemplo 2: contagem com sentinela

Um programa lê idades até receber menos um. A leitura de 18, 20 e menos um deve registrar duas pessoas. O sentinela encerra o processo, sem entrar na soma de idades. Se menos um for o primeiro valor, o contador fica zero; não há média a calcular. Uma mensagem informa a ausência de dados em vez de realizar divisão por zero.

## Síntese

Condicionais selecionam caminhos pela avaliação de condições.  
Limites inclusivos precisam ser escritos explicitamente.  
Laços exigem inicialização, teste e atualização.  
Contadores e acumuladores representam informações diferentes.  
Sentinelas encerram a entrada sem necessariamente ser dados.  
Casos de fronteira ajudam a verificar resultado e terminação.

## Para estudar mais

- MEDINA, M.; FERTIG, C. Algoritmos e Programação: Teoria e Prática. 2. ed. Novatec, 2005.
- PEREIRA, S. L. Algoritmos e Lógica de Programação em C: Uma Abordagem Didática. Érica, 2010.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
