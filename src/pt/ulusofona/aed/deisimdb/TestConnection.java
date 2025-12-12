package pt.ulusofona.aed.deisimdb;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("Teste de Conexão à Base de Dados");
        System.out.println("===========================================\n");

        // Criar objeto Dao com configurações de conexão
        Dao dao = new Dao();

        System.out.println("URL de conexão:");
        System.out.println(dao.getConnectionUrl());
        System.out.println("\nTentando conectar...\n");

        try (Connection connection = dao.getConnection()) {
            if (connection != null && !connection.isClosed()) {
                System.out.println("✓ CONEXÃO BEM-SUCEDIDA!");
                System.out.println("✓ Conectado à base de dados deisIMDB");
                System.out.println("\nInformações da conexão:");
                System.out.println("  - Database: " + connection.getCatalog());
                System.out.println("  - Driver: " + connection.getMetaData().getDriverName());
                System.out.println("  - Versão: " + connection.getMetaData().getDriverVersion());
            } else {
                System.out.println("✗ ERRO: Conexão nula ou fechada");
            }
        } catch (SQLException e) {
            System.out.println("✗ ERRO NA CONEXÃO!");
            System.out.println("\nDetalhes do erro:");
            System.out.println("  Mensagem: " + e.getMessage());
            System.out.println("  SQLState: " + e.getSQLState());
            System.out.println("  Código de erro: " + e.getErrorCode());
            System.out.println("\nPossíveis causas:");
            System.out.println("  1. SQL Server não está a correr (verifique o Docker)");
            System.out.println("  2. Credenciais incorretas");
            System.out.println("  3. Base de dados 'deisIMDB' não existe");
            System.out.println("  4. Porta 1433 bloqueada ou em uso");
            e.printStackTrace();
        }

        System.out.println("\n===========================================");
    }
}
