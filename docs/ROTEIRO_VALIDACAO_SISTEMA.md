# Roteiro de validacao do sistema

## Precondicoes

- MySQL ativo, iniciado com `docker compose up -d` (`localhost:3306`, banco `minddebug`), conforme `docs/AMBIENTE_LOCAL.md`.
- Projeto compilado com `src/lib/mysql-connector-j-9.3.0.jar` e o JavaFX SDK 24.0.2.
- Banco novo ou ja na versao atual do esquema (versao 3). Num banco novo, o sistema cria as tabelas, a matriz ENADE e os dados de demonstracao (descritos em `docs/AMBIENTE_LOCAL.md`): os usuarios `admin`, `prof`, `monitor` e os alunos `2026001` a `2026006`, com a senha definida em `src/controller/DadosIniciais.java`.
- Apresentacao curta: em "Banco de Dados", o simulado diagnostico ja vem respondido pela turma, com o objeto "CE 9. Bancos de dados" abaixo de 60%. Nesse caso, comece no passo 14 (tres discursivas ainda esperam correcao) e siga ate o passo 18.

## Fluxo demonstravel

### Administrador

1. Iniciar a aplicacao e confirmar que a tela de login abre sem erro de conexao. Tentar entrar com a senha errada e ver a recusa.
2. Entrar como `admin`. No painel, conferir os indicadores e o log de auditoria.
3. Cadastrar curso, periodo letivo e disciplina com professor responsavel; tentar excluir um curso que tem disciplinas e ver o bloqueio.
4. Cadastrar uma conta com e-mail repetido e ver o bloqueio; cadastrar uma conta valida e confirmar que ela exige troca de senha no primeiro acesso.
5. Abrir uma disciplina e confirmar que o menu nao tem aulas, grupos, banco de questoes nem simulados (RN01J).

### Professor: aulas, grupos e alerta

6. Entrar como `prof` e abrir "Algoritmos e Programacao".
7. Em Aulas, planejar uma aula com media esperada 7 e ligar a ela um objeto de conhecimento da matriz ENADE.
8. Entrar como `2026001`, abrir a disciplina e registrar feedback 5 para essa aula. Conferir que o aluno ve so a media da turma.
9. Voltar ao professor: o dashboard mostra o alerta da aula abaixo da media esperada.
10. Criar um grupo de estudo com o aluno e o monitor e atribuir uma atividade ao grupo.

### Nova funcionalidade: diagnostico, reforco e reavaliacao

11. No Banco de questoes, cadastrar uma questao objetiva do mesmo objeto ligado a aula, com as cinco alternativas, a justificativa de cada uma e a correta marcada; cadastrar uma discursiva. Aprovar as duas.
12. Em Simulados ENADE, criar um simulado com finalidade "Diagnostico", adicionar as duas questoes e publicar (a confirmacao avisa que as questoes e a finalidade nao mudam depois). Tentar retirar uma questao do simulado publicado e ver a recusa.
13. Entrar como aluno, abrir Simulados ENADE e conferir a coluna "Vale nota". Comecar o simulado, escolher uma alternativa errada, trocar por outra, responder a discursiva e finalizar. Ver o relatorio com a justificativa de cada alternativa e enviar a percepcao anonima.
14. Voltar ao professor: corrigir a discursiva pelos quatro criterios da rubrica. Em Resultados dos simulados, conferir participacao, media, acertos por objeto e por competencia, escolhas por alternativa, a cobertura da matriz e o aviso de que a percepcao so aparece com 5 ou mais respostas.
15. Em Planos de reforco, escolher o simulado diagnostico: o objeto em que a turma ficou abaixo de 60% aparece na lista. Abrir o plano com a aula de revisao e o grupo de estudo.
16. Entrar como `monitor`: em Resultados dos simulados e em Planos de reforco ele ve os numeros da turma e o plano, sem os formularios do professor; o menu nao tem Simulados ENADE para responder.
17. Voltar ao professor: criar um simulado "Reavaliacao" com a questao objetiva e publicar. O aluno responde certo e finaliza. O professor conclui o plano com a reavaliacao; a tabela de planos e o dashboard mostram antes, depois e ganho.
18. Entrar como `admin`: o painel mostra simulados aplicados, planos abertos e concluidos e ganho medio, sem resultado de nenhum aluno.

### Persistencia

19. Fechar e abrir a aplicacao de novo e confirmar que tudo continua la: aulas, feedbacks, questoes, simulados, respostas, correcao, percepcao e plano.

## Criterios de aceitacao

- Cada ator acessa somente as funcoes do seu papel, e o controller recusa a acao mesmo que a tela seja aberta por outro caminho.
- O sistema bloqueia nota fora de 0 a 10, questao objetiva sem as cinco alternativas ou sem a correta, questao em rascunho no simulado, simulado sem questoes, resposta depois de finalizar e alteracao de simulado publicado.
- O aluno ve so a media da turma e o proprio relatorio; os paineis de resultados mostram so numeros da turma e nunca falam em "Conceito Enade".
- Nenhuma mensagem de erro exibe senha ou outro dado sensivel.
- Cada operacao e gravada no banco na hora; nada se perde ao fechar a janela.
