package ru.project.finessystem;
import java.sql.*;

public class Connector {
    String connectionString;
    Connection connection;

    public Connector(String url, String user, String password) {
        try {
            // загружаем драйвер (на случай, если Class-Path не сработал)
            Class.forName("oracle.jdbc.OracleDriver");

            this.connection = DriverManager.getConnection(url, user, password);
            System.out.println("Подключено к БД как " + user);
        } catch (Exception e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // INSERT / UPDATE / DELETE
    public int executeUpdate(String query) {
        try (Statement stmt = connection.createStatement()) {
            int rows = stmt.executeUpdate(query);
            return rows;
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            return -1;
        }
    }

    // SELECT
    public void select(String query) {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            // Заголовки
            for (int i = 1; i <= cols; i++) {
                System.out.print(meta.getColumnName(i) + "\t");
            }
            System.out.println();

            // Данные
            while (rs.next()) {
                for (int i = 1; i <= cols; i++) {
                    System.out.print(rs.getObject(i) + "\t");
                }
                System.out.println();
            }

        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Соединение закрыто.");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при закрытии: " + e.getMessage());
        }
    }
}
