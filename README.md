# MindDebug

Sistema desktop de acompanhamento acadêmico. O aluno avalia de 0 a 10 o quanto entendeu de cada aula; o professor vê a média da turma por aula e, quando ela fica abaixo da média esperada, monta um plano de reforço com grupo de estudo, monitor, atividades e simulado no formato ENADE. Depois da reavaliação, o dashboard mostra o antes e o depois.

Projeto das disciplinas de Banco de Dados e Engenharia de Software (Unifesspa, Engenharia da Computação, 2026), com quatro atores: Administrador do sistema, Professor, Aluno e Monitor.

Tecnologias: Java, JavaFX 24.0.2 com CSS, MySQL 8 por JDBC, arquitetura MVC com DAO.

## Como executar

Requisitos: JDK 22 ou mais novo, IntelliJ e Docker Desktop.

1. Na pasta do projeto, inicie o banco de dados:
   ```
   docker compose up -d
   ```
2. Abra a pasta do projeto no IntelliJ. As bibliotecas (JavaFX e conector MySQL) já estão em `src/lib` e configuradas. Se o IntelliJ pedir, escolha um JDK 22 ou mais novo.
3. Escolha a configuração **MindDebug** no topo e execute.

Na primeira execução, o sistema cria as tabelas e grava uma base de demonstração com dois anos de uso fictício. Isso leva cerca de um minuto e acontece só uma vez; o console avisa enquanto grava. Logins (senha `1234`):

| Login | Perfil |
|---|---|
| `admin` | Administrador do sistema |
| `prof` | Professor |
| `monitor` | Monitor |
| `2026001` | Aluno |

Ao abrir, o console mostra avisos (`WARNING`) do JavaFX. Eles são esperados e não afetam o sistema.

Sem Docker, também é possível usar um MySQL já instalado em `localhost:3306`: execute `src/MindDebugBD.sql` no MySQL Workbench (ele cria o banco `minddebug`) e crie o usuário `minddebug`, com senha `minddebug` e acesso a esse banco.

## Organização do código

| Pacote | Conteúdo |
|---|---|
| `app` | `Main` e a classe que abre a janela JavaFX |
| `model` | Entidades do domínio (`Usuario` e subclasses, `Curso`, `Materia`, `Aula`, `Feedback`, simulados, planos de reforço) |
| `controller` | Regras de negócio e permissões, separadas por ator |
| `dao` | Acesso ao MySQL, uma classe por entidade |
| `view` | Telas JavaFX, separadas por ator, e o estilo `minddebug.css` |
| `excecao` | Exceções do domínio |
| `util` | Conexão com o banco e validações |

Os testes ficam em `test`. Cada classe tem um método `main` e termina com erro quando uma verificação falha; os testes `...IntegracaoTest` usam o MySQL.

## Documentação

- `docs/AMBIENTE_LOCAL.md`: banco de dados, compilação pela linha de comando e testes
- `docs/RESPONSABILIDADES_POR_ATOR.md`: o que cada ator faz e em quais classes
- `docs/ROTEIRO_VALIDACAO_SISTEMA.md`: roteiro de demonstração passo a passo
- `docs/CASOS_DE_TESTE.md`: casos de teste
- `docs/MATRIZ_RASTREABILIDADE.md`: requisitos, classes, telas e testes
