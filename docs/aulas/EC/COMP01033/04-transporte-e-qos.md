# Tópico 4 — Transporte e qualidade de serviço

## Objetivos

- Comparar os serviços oferecidos por TCP e UDP.
- Distinguir fluxo, congestionamento e confiabilidade.
- Analisar requisitos de atraso, variação de atraso e perdas.

## Conceitos centrais

A camada de transporte oferece comunicação entre processos nas extremidades da rede. Portas ajudam a identificar pontos de atendimento dentro de um sistema. Não devem ser confundidas com conectores físicos nem com endereços IP. O endereço permite localizar uma interface na organização lógica da rede; a informação de transporte contribui para entregar os dados ao processo apropriado. A aplicação utiliza esse serviço segundo o protocolo e suas próprias regras.

TCP oferece uma comunicação orientada a conexão com entrega confiável e ordenada de um fluxo de bytes, dentro das condições de funcionamento do protocolo. Ele utiliza mecanismos como numeração, confirmações e retransmissões. A aplicação não deve supor que cada escrita será recebida como uma mensagem separada: seu protocolo precisa delimitar a informação. Confiabilidade de transporte também não significa que o significado do conteúdo seja verdadeiro ou que o programa destinatário tenha concluído uma operação de negócio.

UDP oferece serviço baseado em datagramas e não garante, por si só, entrega, ordem ou recuperação de perdas. Seu uso pode ser apropriado quando a aplicação assume certas funções ou quando esperar retransmissões prejudica seu objetivo. Isso não significa que UDP seja sempre mais adequado para qualquer transmissão rápida. A escolha precisa considerar as exigências da aplicação, o comportamento da rede e os mecanismos complementares adotados.

Controle de fluxo procura evitar que o emissor sobrecarregue a capacidade de recepção do destinatário. Controle de congestionamento responde à pressão sobre recursos da rede. São situações diferentes: um destinatário pode ter espaço disponível enquanto enlaces intermediários estão congestionados. Aumentar indefinidamente o envio pode piorar filas, perdas e retransmissões. Interpretar esses fenômenos exige observar onde está o recurso limitante, em vez de atribuir todo atraso ao receptor.

Qualidade de serviço, ou QoS, relaciona o tratamento do tráfego a requisitos de aplicações. Entre as medidas relevantes estão vazão, atraso, variação do atraso e perdas. Uma chamada interativa pode ser especialmente sensível a atraso elevado e irregularidade de chegada. Já uma transferência de arquivo valoriza a integridade completa, mesmo quando algum tempo adicional é necessário. Requisitos diferentes justificam políticas diferentes, desde que seus efeitos sejam explicitados.

Classificação, filas e escalonamento podem priorizar certos fluxos ou distribuir recursos. Isso não cria capacidade física ilimitada. Uma política precisa considerar o tráfego admitido, o recurso disponível e o efeito sobre outras classes. Prioridade absoluta sem análise pode prejudicar permanentemente parte dos usuários. Também não basta configurar uma fila em um ponto para prometer garantias em todo um caminho que atravessa equipamentos e redes sob administrações diferentes.

## Exemplos

### Exemplo 1: aula ao vivo e arquivo

Durante uma aula remota fictícia, receber um trecho de áudio muito atrasado pode ser menos útil que continuar acompanhando o conteúdo atual. Em uma cópia de arquivo, por outro lado, cada parte precisa ser recuperada corretamente antes de considerar a transferência concluída. Essa comparação explica requisitos distintos, mas não determina automaticamente um protocolo: a implementação pode combinar transporte e mecanismos de aplicação de diferentes formas.

### Exemplo 2: link compartilhado

Uma rede atende chamadas interativas e cópias de segurança. Quando as cópias ocupam toda a capacidade, filas longas podem elevar o atraso das chamadas. Uma política pode limitar ou escalonar o tráfego de cópia para proteger os requisitos interativos. A solução deve medir atraso, perdas e vazão antes e depois da mudança. Prometer que a prioridade elimina qualquer perda seria incorreto, sobretudo se a demanda admitida continuar excedendo os recursos existentes.

## Síntese

Transporte atende processos nas extremidades da comunicação.  
Portas e endereços IP exercem funções distintas.  
TCP oferece fluxo confiável e ordenado de bytes.  
UDP não garante sozinho entrega, ordem ou recuperação.  
Fluxo e congestionamento protegem recursos diferentes.  
QoS administra tratamento e capacidade diante de requisitos explícitos.

## Para estudar mais

- KUROSE, J. Redes de Computadores e a Internet. 3. ed. Addison Wesley, 2006.
- TANENBAUM, A. Redes de Computadores. 4. ed. Campus, 2003.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
