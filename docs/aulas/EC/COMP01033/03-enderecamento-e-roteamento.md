# Tópico 3 — Endereçamento lógico e roteamento

## Objetivos

- Interpretar prefixos e distinguir entrega local de remota.
- Aplicar a escolha da rota pelo prefixo mais específico.
- Comparar ideias de vetor de distância e estado de enlace.

## Conceitos centrais

A camada de rede permite encaminhar pacotes entre redes distintas. Na arquitetura Internet, endereços IP representam uma organização lógica associada às interfaces participantes. Uma máquina com múltiplas interfaces pode possuir mais de um endereço. O endereço não substitui os identificadores de enlace usados na transmissão local. Separar esses papéis é necessário para compreender por que a entrega a um destino remoto passa por dispositivos intermediários.

Um prefixo identifica um conjunto de endereços com bits iniciais comuns. Na notação CIDR, o número depois da barra informa quantos bits pertencem ao prefixo. Em IPv4, /24 representa vinte e quatro bits de prefixo dentro de um endereço de trinta e dois bits. A parte restante permite distinguir endereços dentro daquele bloco. Para exercícios de rede e broadcast, é importante declarar o tamanho e a finalidade do bloco, evitando aplicar uma regra de contagem fora de suas condições.

Um equipamento compara o destino com sua configuração de rede para decidir se a entrega pode ocorrer diretamente no enlace local ou se precisa usar um próximo salto. O gateway padrão serve como alternativa quando a tabela não possui uma rota mais específica aplicável. Ter um gateway configurado não garante, por si só, que exista um caminho funcional até qualquer destino: os roteadores seguintes e o caminho de retorno também precisam permitir a comunicação.

Encaminhamento e roteamento são conceitos relacionados, mas distintos. Encaminhamento aplica informações da tabela para decidir a saída de um pacote. Roteamento obtém ou constrói essas informações por configuração ou protocolos. Dentre rotas por prefixo que correspondem ao destino, a seleção considera o prefixo mais específico. Essa regra não significa escolher o endereço numericamente maior nem a primeira linha escrita em uma tabela didática.

Algoritmos de vetor de distância trabalham com informações de distância e próximos saltos trocadas entre participantes, segundo regras do protocolo. Abordagens de estado de enlace distribuem informações sobre ligações para permitir o cálculo de caminhos com uma visão da topologia. Essas descrições não tornam todos os protocolos equivalentes: métricas, mecanismos de atualização e comportamento durante falhas precisam ser examinados quando se estuda um protocolo concreto.

O funcionamento após mudanças depende da atualização das informações de roteamento. Durante a convergência, podem existir estados temporariamente inconsistentes. Além disso, uma rota alcançável não assegura baixa latência, ausência de perdas ou autorização de acesso. Na análise de um problema, combine endereços, prefixos, tabela, próximo salto e caminho de retorno. Só então relacione os sintomas a políticas de filtragem ou a limitações de capacidade.

## Exemplos

### Exemplo 1: identificar a rede

Considere 192.168.10.35/24 em uma rede didática. O prefixo corresponde a 192.168.10.0/24. O endereço 192.168.10.80 pertence ao mesmo bloco; 192.168.11.80 não pertence. A comparação relevante usa os bits do prefixo, não apenas a aparência dos primeiros caracteres. A comunicação efetiva também depende da configuração de enlace e das políticas existentes.

### Exemplo 2: escolher a rota

Uma tabela tem 10.0.0.0/8 pelo próximo salto A e 10.2.0.0/16 pelo próximo salto B. Um pacote destinado a 10.2.3.4 corresponde às duas entradas. A rota /16 é mais específica e deve orientar essa decisão, nas condições do exercício. O resultado não demonstra que B possui maior velocidade; demonstra apenas a aplicação da regra de correspondência por prefixo.

## Síntese

Endereços IP exercem papel lógico no encaminhamento.  
Prefixos identificam blocos por bits iniciais comuns.  
Entrega local e entrega via próximo salto são distintas.  
Encaminhamento aplica a tabela; roteamento a obtém ou constrói.  
O prefixo mais específico prevalece entre correspondências.  
Alcançabilidade não garante desempenho ou autorização de acesso.

## Para estudar mais

- KUROSE, J. Redes de Computadores e a Internet. 3. ed. Addison Wesley, 2006.
- TANENBAUM, A. Redes de Computadores. 4. ed. Campus, 2003.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
