# Instruções para Conectar Java à Base de Dados

## ✓ Configuração Completa

O seu projeto já está configurado com:

1. **Driver JDBC** → `lib/mssql-jdbc-13.2.1.jre11.jar`
2. **Classe de Conexão** → `Dao.java`
3. **Configuração VSCode** → `.vscode/settings.json`
4. **Programa de Teste** → `TestConnection.java`

---

## 🚀 Como Conectar

### Passo 1: Garantir que o SQL Server está a correr

```bash
# Verificar se o container Docker está a correr
docker ps

# Se não estiver, iniciar o SQL Server (exemplo das aulas)
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong!Passw0rd" \
   -p 1433:1433 --name sqlserver --hostname sqlserver \
   -d mcr.microsoft.com/mssql/server:2022-latest
```

### Passo 2: Criar a base de dados (se ainda não existir)

Execute o script `sql/DDL.sql` para criar a base de dados e tabelas:

```bash
# Aceder ao SQL Server
docker exec -it sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost \
   -U sa -P "YourStrong!Passw0rd" -C

# Depois execute os comandos do ficheiro DDL.sql
```

### Passo 3: Testar a Conexão

#### Opção A: Usar o programa de teste

```bash
# Compilar
javac -cp "lib/*:src" -d bin src/pt/ulusofona/aed/deisimdb/*.java

# Executar teste de conexão
java -cp "lib/*:bin" pt.ulusofona.aed.deisimdb.TestConnection
```

#### Opção B: Executar o programa principal

```bash
java -cp "lib/*:bin" pt.ulusofona.aed.deisimdb.Main
```

Depois execute: `LISTAR_ACTORES`

---

## 📝 Como Usar a Classe Dao no Seu Código

### Exemplo Básico de Conexão

```java
// 1. Criar objeto Dao
Dao dao = new Dao();

// 2. Obter conexão
try (Connection connection = dao.getConnection()) {
    // 3. Criar statement
    Statement stmt = connection.createStatement();

    // 4. Executar query
    ResultSet rs = stmt.executeQuery("SELECT * FROM actors");

    // 5. Processar resultados
    while (rs.next()) {
        System.out.println(rs.getString("actorName"));
    }
} catch (SQLException e) {
    e.printStackTrace();
}
```

### Exemplo com PreparedStatement (Recomendado)

```java
Dao dao = new Dao();
String sql = "SELECT * FROM actors WHERE actorID = ?";

try (Connection connection = dao.getConnection();
     PreparedStatement stmt = connection.prepareStatement(sql)) {

    stmt.setInt(1, 123); // Definir parâmetro
    ResultSet rs = stmt.executeQuery();

    if (rs.next()) {
        System.out.println("Actor: " + rs.getString("actorName"));
    }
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

## 🔍 Verificar Problemas

### Erro: "Login failed for user 'sa'"
- Verifique a password no Dao.java
- Verifique se o SQL Server está a aceitar conexões

### Erro: "Cannot open database 'deisIMDB'"
- Execute o script `DDL.sql` para criar a base de dados

### Erro: "Connection refused"
- Verifique se o SQL Server está a correr: `docker ps`
- Verifique se a porta 1433 está disponível: `netstat -an | grep 1433`

### Erro: "ClassNotFoundException: com.microsoft.sqlserver.jdbc"
- Verifique se o ficheiro `.vscode/settings.json` existe
- Recarregue o projeto no VSCode (F1 → "Java: Clean Java Language Server Workspace")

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

## 🎯 Próximos Passos

1. ✓ Teste a conexão com `TestConnection.java`
2. ✓ Execute `Main.java` e teste `LISTAR_ACTORES`
3. ✓ Explore os exemplos CRUD em `Actor.java`
4. ✓ Implemente as funções marcadas com "*" no menu

Boa sorte com o projeto!
