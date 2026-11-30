# Ambiente local

Requisitos: JDK, IntelliJ e Docker Desktop.

## Banco de dados

Na raiz do projeto:

```
docker compose up -d     # inicia o MySQL local
docker compose stop      # para o MySQL, mantendo os dados
docker compose down -v   # remove o container e TODOS os dados
```

O MySQL fica disponivel em `localhost:3306`, banco `minddebug`, usuario `minddebug`, senha `minddebug`.
Esses valores estao em um unico lugar no codigo: `src/util/Conexao.java`, e devem ser iguais aos do `compose.yaml`.
O teste `util.ConexaoTest` confere se os dois arquivos continuam alinhados.

As tabelas sao criadas pela propria aplicacao na primeira execucao: para cada tabela do esquema (`src/dao/EsquemaBanco.java`), o sistema consulta o catalogo do MySQL (`information_schema.tables`) e cria so as que faltam. Na mesma hora grava os dados fixos: os quatro perfis, as permissoes, as permissoes padrao de cada perfil e a matriz ENADE 2026 de Engenharia da Computacao (fontes normativas, competencias e objetos de conhecimento) usada pelo banco de questoes e pelos simulados.

Com o banco ainda sem usuarios, o sistema grava tambem os dados de demonstracao (`src/controller/DadosIniciais.java`): administrador, professor, monitor e seis alunos; o curso de Engenharia da Computacao com a grade dos dez modulos; as disciplinas Algoritmos e Programacao, Banco de Dados e Engenharia de Software com aulas e feedbacks (a aula "Chaves e restricoes" fica critica), um grupo de estudo e um horario do monitor. Essa base e gravada numa unica transacao. Em seguida, pelos mesmos controllers das telas, o sistema grava o simulado diagnostico ENADE de Banco de Dados ja respondido pelos seis alunos, com as percepcoes. Depois disso, cada operacao feita nas telas e gravada no banco na hora; fechar a janela nao salva nada.

O script `src/MindDebugBD.sql` cria o mesmo esquema manualmente, se necessario (por exemplo, pelo MySQL Workbench). Ele deve ser executado uma vez, com o banco ainda vazio. O teste `dao.ScriptBancoTest` confere se o script e o esquema continuam iguais.

### Banco com as tabelas da versao anterior

A tabela `versao_esquema` guarda a versao do esquema (`EsquemaBanco.VERSAO`). Quando uma tabela que ja existe muda, a versao aumenta; se o banco tiver tabelas de uma versao anterior (ou ainda nao tiver a tabela `perfis`), o sistema nao abre e avisa. Os dados antigos nao sao convertidos. Para recriar:

- com o `compose.yaml` do projeto: `docker compose down -v` e depois `docker compose up -d`;
- em outro MySQL: apagar as tabelas do MindDebug no banco configurado e abrir o sistema de novo. Ele cria as tabelas atuais e grava os dados de demonstracao.

### Datas e horas

Datas sao digitadas no formato `dd/mm/aaaa` e horas no formato `HH:mm`. No banco, datas ficam em colunas `DATE` e horas em `VARCHAR(5)`.

## Aplicacao e testes

A interface e feita em JavaFX 24.0.2, montada em codigo Java, com o estilo em `src/view/minddebug.css`. O JavaFX nao vem com o JDK: baixe o SDK 24.0.2 para Windows em https://gluonhq.com/products/javafx/ e descompacte numa pasta sua (por exemplo `C:\javafx-sdk-24.0.2`). O JavaFX 24 precisa do JDK 22 ou mais novo.

No IntelliJ:

1. Adicionar `src/lib/mysql-connector-j-9.3.0.jar` como biblioteca do modulo.
2. Adicionar a pasta `lib` do JavaFX SDK como biblioteca (File > Project Structure > Libraries > + > Java).
3. Na configuracao de execucao de `app.Main`, em VM options: `--module-path "C:\javafx-sdk-24.0.2\lib" --add-modules javafx.controls` (com a pasta onde o SDK foi descompactado).
4. Executar `app.Main` para abrir o sistema. O IntelliJ copia o `minddebug.css` junto com as classes.
5. Executar cada classe de teste da pasta `test` (cada uma tem um metodo `main`). Os testes nao precisam do MySQL ativo, exceto os de integracao.

Pela linha de comando (Git Bash), com `JAVAFX` apontando para a pasta `lib` do SDK:

```
javac -encoding UTF-8 --module-path "$JAVAFX" --add-modules javafx.controls -cp src/lib/mysql-connector-j-9.3.0.jar -d out $(find src test -name "*.java")
cp src/view/minddebug.css out/view/
java --module-path "$JAVAFX" --add-modules javafx.controls -cp "out;src/lib/mysql-connector-j-9.3.0.jar" app.Main
```

O `cp` e necessario porque o `javac` so gera os `.class`; sem o `.css` a janela abre sem o tema.
