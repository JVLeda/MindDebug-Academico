# Roteiro de validação do sistema

## Precondições

- MySQL ativo, iniciado com `docker compose up -d` (`localhost:3306`, banco `minddebug`), conforme `docs/AMBIENTE_LOCAL.md`.
- Projeto compilado com `src/lib/mysql-connector-j-9.3.0.jar` e o JavaFX SDK 24.0.2.
- Banco novo ou já na versão atual do esquema (versão 3). Num banco novo, o sistema cria as tabelas, a matriz ENADE e os dados de demonstração (descritos em `docs/AMBIENTE_LOCAL.md`): os usuários `admin`, `prof`, `monitor` e os alunos `2026001` a `2026006`, com a senha definida em `src/controller/DadosIniciais.java`.
- Apresentação curta: em `Banco de Dados`, o simulado diagnóstico já vem respondido pela turma, com o objeto "CE 9. Bancos de dados" abaixo de 60%. Nesse caso, comece no passo 14 (três discursivas ainda esperam correção) e siga até o passo 18; o resumo das seis percepções já está disponível.

## Fluxo demonstravel

### Administrador

1. Iniciar a aplicação e confirmar que a tela de login abre sem erro de conexão. Tentar entrar com a senha errada e ver a recusa.
2. Entrar como `admin`. No painel, conferir os indicadores e o log de auditoria.
3. Cadastrar curso, período letivo e disciplina com professor responsável; tentar excluir um curso que tem disciplinas e ver o bloqueio.
4. Cadastrar uma conta com e-mail repetido e ver o bloqueio; cadastrar uma conta válida e confirmar que ela exige troca de senha no primeiro acesso.
5. Abrir uma disciplina e confirmar que o menu não tem aulas, grupos, banco de questões nem simulados (RN01J).

### Professor: aulas, grupos e alerta

6. Entrar como `prof` e abrir `Algoritmos e Programacao`.
7. Em Aulas, planejar uma aula com média esperada 7 e ligar a ela um objeto de conhecimento da matriz ENADE.
8. Entrar como `2026001`, abrir a disciplina e registrar feedback 5 para essa aula. Conferir que o aluno vê só a média da turma.
9. Voltar ao professor: o dashboard mostra o alerta da aula abaixo da média esperada.
10. Criar um grupo de estudo com o aluno e o monitor e atribuir uma atividade ao grupo.

### Nova funcionalidade: diagnóstico, reforço e reavaliação

11. No Banco de questões, cadastrar uma questão objetiva do mesmo objeto ligado à aula, com as cinco alternativas, a justificativa de cada uma e a correta marcada; cadastrar uma discursiva. Aprovar as duas.
12. Em Simulados ENADE, criar um simulado com finalidade `Diagnostico`, adicionar as duas questões e publicar (a confirmação avisa que as questões e a finalidade não mudam depois). Tentar retirar uma questão do simulado publicado e ver a recusa.
13. Entrar como aluno, abrir Simulados ENADE e conferir a coluna `Vale nota`. Começar o simulado, escolher uma alternativa errada, trocar por outra, responder a discursiva e finalizar. Ver o relatório com a justificativa de cada alternativa e enviar a percepção anônima.
14. Voltar ao professor: corrigir a discursiva pelos quatro critérios da rubrica. Em Resultados dos simulados, conferir participação, média, acertos por objeto e por competência, escolhas por alternativa, a cobertura da matriz e a percepção da turma. Na apresentação curta de `Banco de Dados`, conferir o resumo das seis percepções já gravadas. No fluxo completo a partir do passo 11, conferir o aviso enquanto houver menos de cinco respostas.
15. Em Planos de reforço, escolher o simulado diagnóstico: o objeto em que a turma ficou abaixo de 60% aparece na lista. Abrir o plano com a aula de revisão e o grupo de estudo.
16. Entrar como `monitor`: em Resultados dos simulados e em Planos de reforço ele vê os números da turma e o plano, sem os formulários do professor; o menu não tem Simulados ENADE para responder.
17. Voltar ao professor: criar um simulado `Reavaliacao` com a questão objetiva e publicar. O aluno responde certo e finaliza. O professor conclui o plano com a reavaliação; a tabela de planos e o dashboard mostram antes, depois e ganho.
18. Entrar como `admin`: o painel mostra simulados aplicados, planos abertos e concluídos e ganho médio, sem resultado de nenhum aluno.

### Persistência

19. Fechar e abrir a aplicação de novo e confirmar que tudo continua lá: aulas, feedbacks, questões, simulados, respostas, correção, percepção e plano.

## Critérios de aceitação

- Cada ator acessa somente as funções do seu papel, e o controller recusa a ação mesmo que a tela seja aberta por outro caminho.
- O sistema bloqueia nota fora de 0 a 10, questão objetiva sem as cinco alternativas ou sem a correta, questão em rascunho no simulado, simulado sem questões, resposta depois de finalizar e alteração de simulado publicado.
- O aluno vê só a média da turma e o próprio relatório; os painéis de resultados mostram só números da turma e nunca falam em "Conceito Enade".
- Nenhuma mensagem de erro exibe senha ou outro dado sensível.
- Cada operação é gravada no banco na hora; nada se perde ao fechar a janela.
