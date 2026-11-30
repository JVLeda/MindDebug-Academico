# Tópico 2 — Meios físicos, enlace e acesso ao meio

## Objetivos

- Comparar meios físicos e suas limitações.
- Distinguir detecção de erros, controle de fluxo e acesso ao meio.
- Relacionar topologia e compartilhamento às decisões de projeto.

## Conceitos centrais

A camada física trata da transmissão de sinais pelo meio utilizado. Pares metálicos, fibra óptica e propagação sem fio possuem características diferentes de alcance, atenuação e exposição a interferências. Escolher um meio exige considerar o ambiente, a distância, os equipamentos e a instalação. Uma taxa nominal anunciada não representa, sozinha, a capacidade efetivamente disponível para uma aplicação nem garante ausência de falhas ao longo do tempo.

Atenuação corresponde à redução da intensidade do sinal durante sua propagação. Ruído acrescenta perturbações, e distorção modifica características do sinal. Essas condições podem comprometer a interpretação dos bits recebidos. Elas não são corrigidas simplesmente por aumentar o tamanho das mensagens ou ignorar os erros. Um projeto precisa avaliar limites de transmissão e, quando necessário, combinar medidas físicas e mecanismos de comunicação adequados ao cenário.

O enlace organiza a entrega em um trecho de comunicação, frequentemente usando quadros. Informações de controle permitem identificar limites, participantes e condições de recepção. A detecção de erros acrescenta redundância que ajuda o receptor a perceber alterações, como em verificações baseadas em códigos. Detectar um erro não significa necessariamente corrigi-lo. Dependendo do protocolo, uma unidade detectada como incorreta pode ser descartada e sua recuperação depender de outra camada.

Controle de fluxo e controle de erros resolvem problemas diferentes. O primeiro procura compatibilizar o envio com a capacidade de recepção. O segundo lida com perdas, alterações e eventuais recuperações, conforme os mecanismos previstos. Um receptor pode receber dados sem alterações e ainda ser sobrecarregado pelo ritmo de chegada. Inversamente, diminuir a taxa de envio não garante que interferências deixem de alterar os sinais.

Quando múltiplos participantes utilizam um meio compartilhado, é necessário coordenar o acesso. Protocolos podem disputar oportunidades de transmissão ou dividir recursos por regras previamente definidas. O comportamento depende da tecnologia e do modo de operação. Não é adequado afirmar que toda Ethernet atual funciona como um barramento compartilhado com colisões: enlaces comutados em operação full duplex têm propriedades diferentes das redes compartilhadas históricas.

Topologia física descreve a organização concreta das conexões; topologia lógica descreve aspectos do fluxo ou compartilhamento da comunicação. Uma instalação com conexões físicas em estrela pode ter mecanismos internos que precisam ser estudados separadamente. Na análise de disponibilidade, pergunte quais falhas isolam um equipamento e quais atingem um conjunto inteiro. Para desempenho, examine quem compartilha capacidade e como essa capacidade se distribui entre transmissões simultâneas.

## Exemplos

### Exemplo 1: prédio com interferência

Uma equipe fictícia precisa conectar dois pontos próximos a equipamentos elétricos que produzem interferência. A avaliação compara o percurso, os requisitos de isolamento e as características dos meios disponíveis. Fibra óptica não conduz o sinal como corrente elétrica no cabo e não sofre interferência eletromagnética da mesma forma que cabos metálicos. Isso não a torna imune a cortes, instalação inadequada ou perdas ópticas; o projeto ainda precisa considerar esses riscos.

### Exemplo 2: receptor sobrecarregado

Um dispositivo recebe quadros sem erros detectados, mas não consegue processá-los no ritmo de chegada. O problema descrito aponta para controle de fluxo ou dimensionamento de capacidade, e não prova ruído no canal. Se, em outro teste, a verificação de integridade acusa alterações, temos evidência diferente, relacionada a erros de transmissão. Separar as duas situações orienta a escolha do mecanismo e a interpretação dos registros de diagnóstico.

## Síntese

Meios físicos apresentam limites e vulnerabilidades diferentes.  
Atenuação, ruído e distorção afetam a transmissão de sinais.  
Enlace organiza a comunicação em um trecho.  
Detectar erros não equivale automaticamente a corrigi-los.  
Controle de fluxo limita sobrecarga do receptor.  
Acesso ao meio e topologia precisam ser analisados conforme a tecnologia.

## Para estudar mais

- KUROSE, J. Redes de Computadores e a Internet. 3. ed. Addison Wesley, 2006.
- TANENBAUM, A. Redes de Computadores. 4. ed. Campus, 2003.

Ementa e bibliografia básica: PPC de Engenharia da Computação da Unifesspa (2021), Anexo VIII. Os casos e dados desta aula são didáticos e fictícios.
