# Simulado ENADE — Engenharia da Computação

## Orientação

Simulado autoral com casos inteiramente fictícios, para estudo. Não reproduz uma prova oficial nem afirma que as situações aconteceram na Unifesspa. Está hospedado em PFC II, no décimo módulo, e reúne três questões de Formação Geral, cinco do Componente Específico e uma discursiva. As matrizes de classificação são as já cadastradas no sistema; a situação normativa de cada fonte deve ser consultada no próprio cadastro.

## Questão 1 — Formação Geral

**Resposta: A.**

A alternativa correta combina acessibilidade, canais alternativos e participação dos grupos afetados. A inclusão não pode depender de que o usuário supere sozinho barreiras econômicas ou funcionais. A proteção de dados exige limitar a coleta e a exposição ao necessário para prestar o serviço. Contagens agregadas de acesso não substituem a investigação de quem ficou excluído.

- **A — Correta:** Canais acessíveis, alternativas de atendimento e testes com os grupos afetados enfrentam a exclusão sem coletar dados além do necessário.
- **B — Incorreta:** Culpar os moradores mantém as barreiras identificadas, em vez de melhorar o acesso ao serviço.
- **C — Incorreta:** Divulgar documentos e nomes expõe pessoas sem resolver as limitações de acesso.
- **D — Incorreta:** Exigir a compra de um aparelho transfere o custo da solução ao usuário e agrava a exclusão.
- **E — Incorreta:** O total de acessos não revela as necessidades de quem não conseguiu utilizar o portal.
## Questão 2 — Formação Geral

**Resposta: B.**

O ciclo de vida inclui fabricação, uso, manutenção e destinação. Reparar e reutilizar pode evitar substituições desnecessárias, mas precisa respeitar segurança e adequação. Apagar dados e verificar o funcionamento são cuidados prévios ao reuso. Equipamentos sem condições de aproveitamento exigem destinação ambientalmente adequada; não basta transferir o problema a outra pessoa.

- **A — Incorreta:** Produtos novos não possuem necessariamente impacto total menor: fabricação e descarte também precisam entrar na análise.
- **B — Correta:** Inventário, reparo ou reuso viável, remoção cuidadosa de dados e destinação adequada atendem conjuntamente aos requisitos.
- **C — Incorreta:** Doar sem verificar funcionamento nem proteger os dados pode transferir resíduos e expor informações.
- **D — Incorreta:** Evitar toda substituição, mesmo quando há insegurança ou inadequação, não constitui uma avaliação de ciclo de vida.
- **E — Incorreta:** Preço inicial não representa todos os custos, riscos e impactos ambientais da decisão.
## Questão 3 — Formação Geral

**Resposta: C.**

Uma medida global não mostra necessariamente como benefícios e erros se distribuem. A análise deve examinar representatividade, condições de acesso e impactos sobre grupos pertinentes. Transparência significa explicar critérios e permitir contestação, com proteção das informações individuais. A matemática não torna neutras as decisões sobre dados, objetivos e critérios de avaliação.

- **A — Incorreta:** Uma medida agregada pode ocultar diferenças relevantes entre grupos; não prova ausência de desigualdade.
- **B — Incorreta:** Dados e escolhas de projeto não se tornam neutros apenas por serem utilizados em um modelo matemático.
- **C — Correta:** Analisar representatividade, erros e impactos, com participação e transparência, responde ao problema sem expor indevidamente os candidatos.
- **D — Incorreta:** Avaliação transparente não exige divulgação irrestrita dos dados pessoais dos participantes.
- **E — Incorreta:** Tempo de processamento não avalia a distribuição social de erros e oportunidades.
## Questão 4 — Componente Específico

**Resposta: D.**

A disponibilidade é um recurso disputado por operações concorrentes. A leitura e a confirmação precisam formar uma operação consistente, com mecanismo de controle de concorrência adequado. Uma chave estrangeira resolve outro problema: impede referências não nulas a associados inexistentes. Nem ordenação da tela nem o formato do identificador substituem esses mecanismos.

- **A — Incorreta:** A chave estrangeira valida a referência ao associado, mas não coordena o consumo concorrente do equipamento disponível.
- **B — Incorreta:** Ordenar nomes na interface não torna atômicas as operações que consultam e alteram disponibilidade.
- **C — Incorreta:** Identificadores distintos distinguem reservas, mas não impedem que duas delas consumam o mesmo recurso.
- **D — Correta:** Transação com controle de concorrência protege a disponibilidade; a chave estrangeira preserva a referência válida ao associado.
- **E — Incorreta:** Duplicar associados e remover restrições enfraquece a integridade sem resolver a disputa pelo equipamento.
## Questão 5 — Componente Específico

**Resposta: E.**

Filas e escalonamento administram recursos finitos. A avaliação precisa medir atraso, variação de atraso, perdas e efeito sobre outras classes. Limitar cópias pode proteger tráfego sensível ao tempo, mas uma prioridade não cria capacidade adicional. O projeto deve declarar seus limites e não prometer garantias em trechos que não controla.

- **A — Incorreta:** Marcar todos os pacotes como prioritários não diferencia os requisitos nem cria capacidade adicional.
- **B — Incorreta:** Elevar indefinidamente a carga das cópias pode agravar congestionamento, filas e atrasos.
- **C — Incorreta:** Filas maiores não eliminam o gargalo e podem aumentar a espera das chamadas.
- **D — Incorreta:** Memória livre no receptor não comprova disponibilidade de recursos em todos os equipamentos intermediários.
- **E — Correta:** Medir resultados, escalonar classes e limitar cópias permite avaliar compromissos diante da capacidade existente.
## Questão 6 — Componente Específico

**Resposta: A.**

A quantidade real de observações deve ser positiva antes da divisão. Em Java, dividir inteiros descarta a parte fracionária antes de atribuir o resultado a double. Um operando decimal no cálculo evita essa perda inicial. Se não há atendimentos, o sistema deve informar ausência de dados em vez de inventar uma média a partir da capacidade do vetor.

- **A — Correta:** A quantidade positiva evita divisão por zero, e o operando decimal impede a perda inicial da parte fracionária.
- **B — Incorreta:** Guardar em double depois da divisão inteira não recupera a fração que já foi descartada.
- **C — Incorreta:** A capacidade do vetor não corresponde necessariamente à quantidade de observações válidas.
- **D — Incorreta:** Substituir zero por um mascara a ausência de observações e produz uma suposta média sem fundamento.
- **E — Incorreta:** Arredondar os dados altera o cálculo e não resolve o caso em que nenhuma observação existe.
## Questão 7 — Componente Específico

**Resposta: B.**

O prefixo /16 é mais específico que /8 para o destino indicado. Essa escolha descreve o encaminhamento de ida, mas não comprova a existência de retorno. Rotas, políticas e disponibilidade dos dois sentidos precisam ser analisadas. Não se descarta um pacote apenas porque duas rotas por prefixo correspondem ao mesmo endereço.

- **A — Incorreta:** A rota mais ampla não prevalece por cobrir mais endereços: a correspondência mais específica orienta a seleção.
- **B — Correta:** O destino corresponde à rota /16, mas a comunicação também depende de um caminho de retorno funcional.
- **C — Incorreta:** A existência de ida não garante que a resposta encontre uma rota válida até a origem.
- **D — Incorreta:** Escolher a rota ampla não elimina a necessidade de verificar o retorno a partir do destino.
- **E — Incorreta:** Prefixos sobrepostos são resolvidos pela regra de seleção; não exigem descarte automático do pacote.
## Questão 8 — Componente Específico

**Resposta: C.**

Contas individuais permitem atribuir ações a operadores identificáveis. Permissões por necessidade reduzem o alcance de erros e uso indevido, enquanto registros protegidos apoiam a investigação. Auditoria também contém informações que precisam de controle de acesso. Publicar credenciais ou eliminar registros para evitar análises contraria os requisitos do caso.

- **A — Incorreta:** Uma conta compartilhada atribuída ao setor não distingue qual operador realizou uma ação.
- **B — Incorreta:** Administração total para todos amplia o alcance de erros e uso indevido, contrariando o menor privilégio.
- **C — Correta:** Contas individuais, permissões por necessidade e auditoria protegida apoiam rastreabilidade e reduzem exposição.
- **D — Incorreta:** Eliminar os registros remove a evidência necessária para investigar incidentes.
- **E — Incorreta:** Registrar apenas o login de uma conta compartilhada não oferece identificação individual dos operadores.

## Questão 9 — Discursiva: padrão de resposta

Uma resposta adequada distingue a repetição de uma solicitação já recebida de uma nova intenção de reserva. O cliente pode manter um identificador da solicitação e reutilizá-lo nas tentativas de envio da mesma operação. O servidor registra esse identificador com uma restrição de unicidade, associada ao contexto pertinente, e devolve o resultado já produzido quando recebe uma repetição. Se o cliente não sabe se houve confirmação, a falta de resposta não deve ser interpretada automaticamente como prova de que nada foi gravado. A proposta não deve prometer entrega exatamente uma vez apenas pela existência de retransmissões na rede.

A verificação de disponibilidade, a criação da reserva e o registro do resultado precisam ocorrer de forma consistente em transação, com controle de concorrência adequado. As referências ao usuário devem ser validadas por integridade referencial. O projeto deve definir quando a reserva está confirmada, como responder a indisponibilidade e como recuperar o resultado após uma interrupção. Reconhecer uma solicitação repetida não significa autorizar outra pessoa a consultar seu conteúdo: autenticação e autorização continuam necessárias.

Registros de auditoria devem permitir correlacionar solicitação, tentativa, resultado e momento da ocorrência, preservando apenas os dados necessários. Credenciais e dados pessoais desnecessários não devem aparecer nos registros. O acesso aos registros deve ser controlado e seu prazo de conservação justificado. A investigação deve separar falha de transporte, atraso de resposta, recusa de negócio e erro de persistência; essas situações não são equivalentes.

Por fim, testes devem simular resposta perdida depois da confirmação, envio repetido, interrupção antes da confirmação, duas reservas concorrentes e referência a usuário inexistente. O resultado esperado inclui não duplicar a mesma intenção, não ultrapassar a disponibilidade e conseguir explicar o estado final. Outras soluções são aceitáveis quando preservam esses requisitos e apresentam seus limites com clareza.

### Critérios para revisão da resposta

- **Compreensão:** reconhece que ausência de resposta não prova ausência de execução e distingue repetição de nova operação.
- **Domínio técnico:** propõe identificação da solicitação, unicidade, transação, controle de concorrência e integridade referencial com papéis corretos.
- **Argumentação:** relaciona as medidas aos cenários de falha e apresenta testes coerentes com os resultados esperados.
- **Clareza:** explica a sequência e os estados de confirmação sem confundir transporte, persistência e autorização.

## Referências para estudo

- DATE, C. J.; VIEIRA, D. Introdução a sistemas de banco de dados. 8. ed. Campus, 2004.
- TANENBAUM, A. Redes de Computadores. 4. ed. Campus, 2003.
- PPC de Engenharia da Computação da Unifesspa, 2021: ementas de Banco de Dados e Redes de Computadores.

O gabarito é um apoio didático autoral, não uma norma oficial de correção do Enade.
