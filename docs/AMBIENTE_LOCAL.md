# Ambiente local

Requisitos: JDK, IntelliJ e Docker Desktop.

## Banco de dados

Na raiz do projeto:

```
docker compose up -d     # inicia o MySQL local
docker compose stop      # para o MySQL, mantendo os dados
docker compose down -v   # remove o container e TODOS os dados
```

O MySQL fica disponível em `localhost:3306`, banco `minddebug`, usuário `minddebug`, senha `minddebug`.
Esses valores estão em um único lugar no código: `src/util/Conexao.java`, e devem ser iguais aos do `compose.yaml`.
O teste `util.ConexaoTest` confere se os dois arquivos continuam alinhados.

Na primeira execução, a aplicação cria as tabelas que faltam e os dados fixos: perfis, permissões e matriz ENADE 2026. Se não houver usuários, grava a base de demonstração com administrador, professor, monitor, seis alunos, grade do curso e atividades de exemplo. O simulado diagnóstico de Banco de Dados já vem respondido para permitir o roteiro de reforço.

Depois da abertura, cada operação é gravada na hora. Fechar a janela não salva dados pendentes.

O script `src/MindDebugBD.sql` cria o mesmo esquema manualmente, se necessário (por exemplo, pelo MySQL Workbench). Ele deve ser executado uma vez, com o banco ainda vazio. O teste `dao.ScriptBancoTest` confere se o script e o esquema continuam iguais.

### Banco com as tabelas da versão anterior

A tabela `versao_esquema` guarda a versão do esquema (`EsquemaBanco.VERSAO`). Quando uma tabela que já existe muda, a versão aumenta; se o banco tiver tabelas de uma versão anterior (ou ainda não tiver a tabela `perfis`), o sistema não abre e avisa. Os dados antigos não são convertidos. Para recriar:

- com o `compose.yaml` do projeto: `docker compose down -v` e depois `docker compose up -d`;
- em outro MySQL: apagar as tabelas do MindDebug no banco configurado e abrir o sistema de novo. Ele cria as tabelas atuais e grava os dados de demonstração.

### Datas e horas

Datas são digitadas no formato `dd/mm/aaaa` e horas no formato `HH:mm`. No banco, datas ficam em colunas `DATE` e horas em `VARCHAR(5)`.

## Aplicação e testes

A interface é feita em JavaFX 24.0.2, montada em código Java, com o estilo em `src/view/minddebug.css`. As bibliotecas do JavaFX para Windows já estão em `src/lib` (`javafx-base`, `javafx-graphics` e `javafx-controls`, versão 24.0.2), junto com o conector do MySQL. Não é preciso baixar o SDK nem configurar VM options. É preciso o JDK 22 ou mais novo.

A classe `app.Main` só tem o método `main` e chama `app.AplicacaoMindDebug`, que estende `Application`. Essa separação é o que permite abrir o JavaFX direto das bibliotecas de `src/lib`: quando a classe com `main` estende `Application`, o Java exige o JavaFX configurado como módulo.

No IntelliJ:

1. Abrir a pasta do projeto. As bibliotecas de `src/lib` e a configuração de execução **MindDebug** já vêm prontas.
2. Se o IntelliJ pedir, escolher um JDK 22 ou mais novo em *File > Project Structure > Project > SDK*.
3. Escolher **MindDebug** no topo e executar. O IntelliJ copia o `minddebug.css` junto com as classes.
4. Executar cada classe de teste da pasta `test` (cada uma tem um método `main`). Os testes não precisam do MySQL ativo, exceto os de integração.

Ao abrir, o Java mostra avisos (`WARNING: Unsupported JavaFX configuration` e outros sobre acesso nativo). Eles aparecem porque o JavaFX está no classpath e não atrapalham o funcionamento.

Pela linha de comando (Git Bash):

```
CP="src/lib/mysql-connector-j-9.3.0.jar;src/lib/javafx-base-24.0.2-win.jar;src/lib/javafx-graphics-24.0.2-win.jar;src/lib/javafx-controls-24.0.2-win.jar"
javac -encoding UTF-8 -cp "$CP" -d out $(find src test -name "*.java")
cp src/view/minddebug.css out/view/
java -cp "out;$CP" app.Main
```

O `cp` é necessário porque o `javac` só gera os `.class`; sem o `.css` a janela abre sem o tema.

## Carga complementar da Unifesspa

Depois da base original, na primeira abertura sem usuarios, `DadosIniciais.gravarSeVazio` chama `dao.DadosDemonstracaoDao`. Ela le `src/dados/demonstracao_ec.sql` e depois `src/dados/demonstracao_bio.sql` com Scanner e File e executa os comandos de cada arquivo numa transacao. Arquivo ausente e permitido; um erro desfaz o arquivo inteiro e informa o comando. A base original ja foi gravada: depois de corrigir o arquivo, recrie o banco para repetir a carga. O sistema recarrega os dados para a demonstracao aparecer na mesma abertura.

O formato e os exemplos completos estao em [DADOS_DEMONSTRACAO.md](DADOS_DEMONSTRACAO.md). Os textos completos de aula ficam em `docs/aulas/`, referenciados pelos materiais. Edite a carga antes de iniciar um banco vazio. A configuracao MindDebug fixa o diretorio de trabalho na raiz do projeto; use a mesma raiz ao executar no terminal.

O esquema e a versao 4: fontes normativas agora possuem area; NULL vale para Formacao Geral. Para recriar, na raiz do projeto que controla o Docker:

```
docker compose down -v
docker compose up -d
```

Aguarde o MySQL ficar saudavel e abra o MindDebug uma vez. Isso apaga TODOS os dados anteriores, cria o esquema atual e carrega ambas as demonstracoes. Rode todos os testes; `dao.DadosDemonstracaoIntegracaoTest` valida a integridade da carga e a existencia dos arquivos de aula.
