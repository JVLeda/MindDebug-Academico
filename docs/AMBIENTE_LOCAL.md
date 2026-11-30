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

A interface é feita em JavaFX 24.0.2, montada em código Java, com o estilo em `src/view/minddebug.css`. O JavaFX não vem com o JDK: baixe o SDK 24.0.2 para Windows em https://gluonhq.com/products/javafx/ e descompacte numa pasta sua (por exemplo `C:\javafx-sdk-24.0.2`). O JavaFX 24 precisa do JDK 22 ou mais novo.

No IntelliJ:

1. Adicionar `src/lib/mysql-connector-j-9.3.0.jar` como biblioteca do módulo.
2. Adicionar a pasta `lib` do JavaFX SDK como biblioteca (File > Project Structure > Libraries > + > Java).
3. Na configuração de execução de `app.Main`, em VM options: `--module-path "C:\javafx-sdk-24.0.2\lib" --add-modules javafx.controls` (com a pasta onde o SDK foi descompactado).
4. Executar `app.Main` para abrir o sistema. O IntelliJ copia o `minddebug.css` junto com as classes.
5. Executar cada classe de teste da pasta `test` (cada uma tem um método `main`). Os testes não precisam do MySQL ativo, exceto os de integração.

Pela linha de comando (Git Bash), com `JAVAFX` apontando para a pasta `lib` do SDK:

```
javac -encoding UTF-8 --module-path "$JAVAFX" --add-modules javafx.controls -cp src/lib/mysql-connector-j-9.3.0.jar -d out $(find src test -name "*.java")
cp src/view/minddebug.css out/view/
java --module-path "$JAVAFX" --add-modules javafx.controls -cp "out;src/lib/mysql-connector-j-9.3.0.jar" app.Main
```

O `cp` é necessário porque o `javac` só gera os `.class`; sem o `.css` a janela abre sem o tema.
