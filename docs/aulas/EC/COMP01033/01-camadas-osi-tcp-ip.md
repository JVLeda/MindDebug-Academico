# Tópico 1 — Modelos OSI e arquitetura TCP/IP

## Objetivos

- Distinguir serviço, protocolo e interface entre camadas.
- Relacionar funções dos modelos OSI e TCP/IP.
- Explicar encapsulamento e diagnosticar falhas por responsabilidade.

## Conceitos centrais

Uma rede de computadores permite a troca de informações entre sistemas conectados. Para que essa troca tenha significado, os participantes precisam compartilhar regras. Um protocolo define formatos, sequências de mensagens e ações relacionadas à comunicação. Um serviço descreve o que uma camada oferece à camada que a utiliza. Uma interface estabelece como esse serviço é solicitado. Esses conceitos se relacionam, mas não são sinônimos.

Organizar a comunicação em camadas reduz a complexidade de seu estudo e projeto. Cada camada assume responsabilidades e utiliza serviços das camadas inferiores. A aplicação não precisa controlar diretamente cada mudança elétrica no meio de transmissão. Entretanto, a separação não significa que problemas das camadas inferiores sejam irrelevantes: uma falha física pode impedir que todos os serviços superiores funcionem. O benefício está em distinguir responsabilidades para analisar a causa.

O modelo de referência OSI apresenta sete camadas: física, enlace, rede, transporte, sessão, apresentação e aplicação. Ele organiza funções e serve como referência conceitual. A arquitetura Internet costuma ser descrita por aplicação, transporte, Internet e acesso à rede; em abordagens didáticas, acesso à rede pode ser desdobrado em enlace e física. Por isso, é necessário informar a convenção usada antes de comparar quantidades de camadas.

A comparação entre OSI e TCP/IP não deve ser feita como uma correspondência perfeita e obrigatória entre todos os blocos. Funções tratadas separadamente no OSI podem aparecer reunidas na aplicação em descrições da Internet. O objetivo da comparação é compreender serviços e responsabilidades, não decorar uma troca de nomes. A camada de rede trata de entrega entre redes; a de transporte oferece comunicação entre processos nas extremidades, conforme o protocolo escolhido.

Encapsulamento é o processo de envolver dados de uma camada com informações de controle de outra. Uma mensagem de aplicação pode ser transportada em segmentos ou datagramas de transporte, que são carregados em pacotes IP e depois em quadros do enlace. No destino, o processamento remove e interpreta essas informações de maneira correspondente. Os nomes variam conforme o protocolo, mas a ideia de composição permanece útil.

Distinguir comunicação lógica e transmissão efetiva evita confusões. Protocolos de uma camada são compreendidos por entidades correspondentes, embora os dados atravessem serviços inferiores para chegar ao outro extremo. Roteadores normalmente encaminham pacotes com base em informações da camada de rede. Um comutador de enlace decide a entrega local usando informações de quadros. Nenhuma dessas descrições autoriza concluir que todo equipamento real executa apenas uma função ou pertence exclusivamente a um único bloco conceitual.

## Exemplos

### Exemplo 1: consulta a um serviço acadêmico

Uma aplicação envia uma solicitação a um servidor. A informação precisa atravessar transporte, rede e enlace até alcançar o destino. Se o endereço do servidor responde, mas o serviço específico não aceita conexões, há evidência para investigar o processo, a porta ou políticas de filtragem. Isso não prova que toda a rede esteja sem funcionamento. A análise deve separar o que foi efetivamente testado do que apenas foi presumido.

### Exemplo 2: comparação entre endereços

Um quadro numa rede local contém informações de enlace para a transmissão naquele trecho. Um pacote IP transportado dentro dele possui endereços lógicos usados entre redes. Ao passar por um roteador, o pacote pode ser colocado em um novo quadro para o próximo enlace. Concluir que o endereço físico de um destino remoto precisa aparecer em todos os quadros do caminho ignora a separação entre entrega local e encaminhamento entre redes.

## Síntese

Protocolos definem regras de comunicação entre participantes.  
Serviços descrevem o que uma camada oferece.  
Camadas ajudam a separar responsabilidades e falhas.  
OSI e TCP/IP não possuem correspondência perfeita em todos os níveis.  
Encapsulamento transporta dados com informações de controle.  
Entrega local, roteamento e comunicação entre processos são funções distintas.

## Para estudar mais

- KUROSE, J. Redes de Computadores e a Internet. 3. ed. Addison Wesley, 2006.
- TANENBAUM, A. Redes de Computadores. 4. ed. Campus, 2003.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
