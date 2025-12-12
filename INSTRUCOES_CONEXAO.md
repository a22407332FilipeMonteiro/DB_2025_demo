# 📋 GUIA PASSO A PASSO - Conectar Java à Base de Dados

## ✓ Configuração Completa

O seu projeto já está configurado com:

1. **Driver JDBC** → `lib/mssql-jdbc-13.2.1.jre11.jar`
2. **Classe de Conexão** → `Dao.java`
3. **Configuração VSCode** → `.vscode/settings.json`
4. **Programa de Teste** → `TestConnection.java`

---

## ✅ PASSO 1: Verificar o SQL Server

Primeiro, vamos verificar se o SQL Server está a correr:

```bash
docker ps
```

**Se aparecer uma linha com `mssql/server`** → SQL Server está a correr ✓
**Se não aparecer nada** → Precisa iniciar o SQL Server:

```bash
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong!Passw0rd" \
   -p 1433:1433 --name sqlserver --hostname sqlserver \
   -d mcr.microsoft.com/mssql/server:2022-latest
```

---

## ✅ PASSO 2: Criar a Base de Dados

### Opção A: Via Docker (mais fácil)

```bash
# Entrar no SQL Server
docker exec -it sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost \
   -U sa -P "YourStrong!Passw0rd" -C
```

Depois, dentro do SQL, copie e cole os comandos do ficheiro `sql/DDL.sql`:

```sql
CREATE database deisIMDB;
GO

USE deisIMDB;
GO

-- (copiar resto do ficheiro DDL.sql)
```

Para sair: digite `EXIT`

### Opção B: Via Azure Data Studio ou outro cliente SQL

1. Abra o Azure Data Studio
2. Conecte ao servidor: `localhost,1433`
3. User: `sa` | Password: `YourStrong!Passw0rd`
4. Abra o ficheiro `sql/DDL.sql`
5. Execute todo o script (F5)

---

## ✅ PASSO 3: Importar os Dados CSV

Navegue até à pasta dos ficheiros CSV:

```bash
cd test-files/demofiles
```

Execute os comandos de importação (um de cada vez):

```bash
# Importar movies
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.movies in \
/work/movies.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1

# Importar movie_votes
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.movie_votes in \
/work/movie_votes.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1

# Importar genres
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.genres in \
/work/genres.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1

# Importar actors
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.actors in \
/work/actors.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1

# Importar directors
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.directors in \
/work/directors.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1

# Importar genres_movies
docker run --rm -v ${PWD}:/work --entrypoint /opt/mssql-tools18/bin/bcp \
mcr.microsoft.com/mssql/server:2022-latest deisIMDB.dbo.genres_movies in \
/work/genres_movies.csv -S host.docker.internal,1433 -U sa \
-P "YourStrong!Passw0rd" -u -c -t "," -r "\n" -F 1
```

Volte para a pasta raiz do projeto:
```bash
cd ../..
```

---

## ✅ PASSO 4: Criar os Objetos SQL (Funções, Procedures, Triggers)

Execute o ficheiro `sql/deisIMDB.sql` que contém as funções e procedures necessárias:

```bash
# Entrar no SQL Server
docker exec -it sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost \
   -U sa -P "YourStrong!Passw0rd" -C -d deisIMDB
```

Depois copie e cole o conteúdo do ficheiro `sql/deisIMDB.sql`

---

## ✅ PASSO 5: Compilar o Projeto Java

Na pasta raiz do projeto (`DB_2025_demo`):

```bash
# Criar pasta bin se não existir
mkdir -p bin

# Compilar todos os ficheiros Java
javac -cp "lib/*:src" -d bin src/pt/ulusofona/aed/deisimdb/*.java
```

**Se aparecer erros**: Verifique se tem Java instalado (`java -version`)

---

## ✅ PASSO 6: Testar a Conexão

### Teste Simples - Programa de Teste

```bash
java -cp "lib/*:bin" pt.ulusofona.aed.deisimdb.TestConnection
```

**Resultado esperado:**
```
===========================================
Teste de Conexão à Base de Dados
===========================================

URL de conexão:
jdbc:sqlserver://localhost:1433;databaseName=deisIMDB;...

Tentando conectar...

✓ CONEXÃO BEM-SUCEDIDA!
✓ Conectado à base de dados deisIMDB

Informações da conexão:
  - Database: deisIMDB
  - Driver: Microsoft JDBC Driver 13.2 for SQL Server
  - Versão: 13.2.1.0
===========================================
```

---

## ✅ PASSO 7: Executar o Programa Principal

```bash
java -cp "lib/*:bin" pt.ulusofona.aed.deisimdb.Main
```

Irá aparecer o menu de comandos. Digite:

```
> LISTAR_ACTORES
```

**Resultado esperado:** Uma lista de actores da base de dados

---

## 🎮 COMANDOS DISPONÍVEIS NO PROGRAMA

Após executar o `Main.java`, pode usar:

```
LISTAR_ACTORES                              - Lista todos os actores
INSERT_ACTOR 999;João Silva;M;1             - Insere novo actor
UPDATE_ACTOR 999;João Santos;M;2            - Atualiza actor
APAGAR_ACTOR 999                            - Remove actor
HELP                                        - Mostra menu de ajuda
QUIT                                        - Sair
```

---

## 🔧 Configuração no VSCode

Se estiver a usar o VSCode, já está tudo configurado automaticamente:

1. **Ficheiro criado**: `.vscode/settings.json`
2. **Bibliotecas registadas**: `lib/mssql-jdbc-13.2.1.jre11.jar`
3. **Classpath configurado**: Automático

**Se o VSCode não reconhecer o JDBC:**
- Pressione `F1`
- Digite: `Java: Clean Java Language Server Workspace`
- Selecione a opção e reinicie o VSCode

---

## 📝 Como Usar a Classe Dao no Seu Código

### Exemplo 1: Query Simples

```java
Dao dao = new Dao();

try (Connection connection = dao.getConnection();
     Statement stmt = connection.createStatement()) {

    ResultSet rs = stmt.executeQuery("SELECT * FROM actors");

    while (rs.next()) {
        int id = rs.getInt("actorID");
        String nome = rs.getString("actorName");
        System.out.println(id + " - " + nome);
    }

} catch (SQLException e) {
    e.printStackTrace();
}
```

### Exemplo 2: Query com Parâmetros (PreparedStatement - Recomendado)

```java
Dao dao = new Dao();
String sql = "SELECT * FROM actors WHERE actorID = ?";

try (Connection connection = dao.getConnection();
     PreparedStatement stmt = connection.prepareStatement(sql)) {

    stmt.setInt(1, 123); // Substitui o ? pelo valor 123
    ResultSet rs = stmt.executeQuery();

    if (rs.next()) {
        String nome = rs.getString("actorName");
        System.out.println("Actor: " + nome);
    }

} catch (SQLException e) {
    e.printStackTrace();
}
```

### Exemplo 3: INSERT

```java
Dao dao = new Dao();
String sql = "INSERT INTO actors (actorID, actorName, actorGender, movieID) VALUES (?, ?, ?, ?)";

try (Connection connection = dao.getConnection();
     PreparedStatement stmt = connection.prepareStatement(sql)) {

    stmt.setInt(1, 999);
    stmt.setString(2, "João Silva");
    stmt.setString(3, "M");
    stmt.setInt(4, 1);

    int linhas = stmt.executeUpdate();
    System.out.println(linhas + " linha(s) inserida(s)");

} catch (SQLException e) {
    e.printStackTrace();
}
```

---

## ⚙️ Configuração da Classe Dao

A classe `Dao.java` tem os seguintes parâmetros (linhas 19-24):

```java
private String sqlserver = "//localhost:1433";
private String databaseName = "deisIMDB";
private String user = "sa";
private String password = "YourStrong!Passw0rd";
private String encrypt = "true";
private String trustServerCertificate = "true";
```

**Altere estes valores se:**
- O SQL Server estiver noutro endereço
- Usar credenciais diferentes
- O nome da base de dados for diferente

---

## ❌ Resolver Problemas Comuns

### Erro: "Login failed for user 'sa'"
✓ Verifique a password no ficheiro `Dao.java` (linha 22)
✓ A password padrão é: `YourStrong!Passw0rd`

### Erro: "Cannot open database 'deisIMDB'"
✓ Execute o script `sql/DDL.sql` para criar a base de dados

### Erro: "Connection refused"
✓ Verifique se o SQL Server está a correr: `docker ps`
✓ Verifique a porta: `netstat -an | grep 1433`

### Erro: "ClassNotFoundException: com.microsoft.sqlserver.jdbc"
✓ Verifique se existe `.vscode/settings.json`
✓ Recompile: `javac -cp "lib/*:src" -d bin src/pt/ulusofona/aed/deisimdb/*.java`

---

## 📚 Exemplos Incluídos no Projeto

O ficheiro `Main.java` já tem vários exemplos de operações CRUD:

1. **INSERT** → `insertActor()` (linha 177)
2. **SELECT** → `listarActores()` (linha 138)
3. **UPDATE** → `updateActor()` (linha 203)
4. **DELETE** → `deleteActor()` (linha 223)
5. **Chamar Função** → `actorExists()` (linha 66)

Execute o programa principal e use os comandos:
- `LISTAR_ACTORES` - Lista todos os actores
- `INSERT_ACTOR 999;João Silva;M;1` - Insere actor
- `UPDATE_ACTOR 999;João Santos;M;1` - Atualiza actor
- `APAGAR_ACTOR 999` - Remove actor

---

## ✅ Checklist Final

- [ ] SQL Server está a correr (`docker ps`)
- [ ] Base de dados `deisIMDB` foi criada
- [ ] Dados CSV foram importados
- [ ] Funções SQL foram criadas (`deisIMDB.sql`)
- [ ] Projeto compilou sem erros
- [ ] `TestConnection.java` executou com sucesso
- [ ] `Main.java` lista actores corretamente

---

## 🎯 Próximos Passos

1. ✓ Teste a conexão com `TestConnection.java`
2. ✓ Execute `Main.java` e teste `LISTAR_ACTORES`
3. ✓ Explore os exemplos CRUD em `Actor.java`
4. ✓ Implemente as funções marcadas com "*" no menu

---

Está tudo pronto! O seu código Java já consegue ligar-se à base de dados. 🎉
