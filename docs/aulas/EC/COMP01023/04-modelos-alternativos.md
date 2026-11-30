# Tópico 4 — Modelos hierárquico, em rede, orientado a objetos e NoSQL

## Objetivos

- Comparar as estruturas básicas dos modelos de dados.
- Relacionar padrões de acesso a escolhas de representação.
- Analisar limites e compromissos sem supor um modelo universalmente superior.

## Conceitos centrais

Um modelo de dados define conceitos para representar informações, associações e operações. O relacional é uma possibilidade, mas não a única. Comparar modelos não significa procurar um vencedor universal. Uma escolha depende das perguntas que a aplicação precisa responder, do volume e da forma dos dados, das exigências de consistência e do custo de manutenção. Uma estrutura conveniente para uma consulta pode dificultar outra operação igualmente importante.

O modelo hierárquico organiza registros em estruturas de árvore, com relações de pai e filho. Em uma árvore, cada nó não raiz tem um pai dentro da estrutura. Esse arranjo representa naturalmente certas decomposições, como uma organização em departamentos e setores. Entretanto, associações em que o mesmo elemento participa de vários caminhos podem exigir cuidados adicionais. Não se deve concluir que qualquer domínio com algum nível de organização cabe sem dificuldades em uma única hierarquia.

O modelo em rede permite associações navegacionais mais gerais que uma árvore simples. Registros podem participar de múltiplas ligações, permitindo representar conexões que não seguem apenas um caminho de ascendência. Essa flexibilidade traz decisões sobre os caminhos usados para acessar dados. O significado histórico de banco em rede não deve ser confundido com o simples fato de um servidor estar conectado a uma rede de computadores.

Bancos orientados a objetos aproximam a persistência de conceitos como identidade de objeto, atributos e relacionamentos por referências. Podem representar estruturas complexas de maneira próxima à organização da aplicação. A identidade distingue um objeto de outro mesmo quando seus atributos têm valores iguais. Isso não elimina a necessidade de regras de integridade, controle de acesso ou planejamento de consultas. Persistir um objeto não garante automaticamente que todo o domínio esteja bem modelado.

NoSQL designa famílias diferentes de sistemas, não um modelo único com propriedades idênticas. Entre as organizações encontradas estão chave-valor, documentos, famílias de colunas e grafos. Um documento pode reunir informações que costumam ser recuperadas juntas. Um grafo evidencia vértices e arestas para explorar conexões. Já uma coleção de pares chave-valor permite recuperar um valor a partir de uma chave, sem prometer consultas relacionais arbitrárias sobre todos os seus campos.

Flexibilidade de estrutura não equivale à ausência de esquema ou de validação. Mesmo quando o SGBD permite documentos diferentes, a aplicação precisa entender o significado dos campos e lidar com sua evolução. Também não é correto afirmar que todo NoSQL dispensa transações ou que todo modelo relacional possui a mesma arquitetura de distribuição. Essas propriedades dependem do sistema concreto e de sua configuração. Na comparação introdutória, descreva requisitos antes de generalizar comportamentos de produtos.

## Exemplos

### Exemplo 1: pedidos como documentos

Uma aplicação fictícia recupera frequentemente um pedido com os itens e os endereços registrados no momento da compra. Um documento pode reunir esses dados para leitura conjunta. Porém, se o cadastro atual do cliente mudar, é preciso decidir se o endereço do pedido deve continuar sendo um retrato histórico. Copiar informações pode ser uma decisão de domínio, mas exige política explícita para atualização e consistência.

### Exemplo 2: conexões entre pesquisadores

Uma consulta procura caminhos de colaboração entre pessoas e projetos. Representar pessoas como vértices e colaborações como arestas torna as conexões parte central do modelo. Isso não impede uma representação relacional, nem garante que qualquer consulta será mais rápida. A escolha deve considerar as travessias necessárias, as regras de atualização e a forma como os resultados serão validados com casos conhecidos.

## Síntese

Modelos de dados organizam conceitos e operações.  
Hierarquias destacam estruturas de árvore.  
O modelo em rede admite associações navegacionais mais gerais.  
Orientação a objetos enfatiza identidade e estruturas de objetos.  
NoSQL reúne famílias com representações e recursos diferentes.  
A escolha deve partir dos requisitos, sem generalizações sobre produtos.

## Para estudar mais

- DATE, C. J.; VIEIRA, D. Introdução a sistemas de banco de dados. 8. ed. Campus, 2004.
- ELMASRI, R.; NAVATHE, S. B. Sistemas de banco de dados. 4. ed. Pearson Addison-Wesley, 2005.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
