package com.sirela.config;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConnectionTest {

    @Test
    void koneksiBerhasil() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection()) {
            assertTrue(connection.isValid(2));
            System.out.println(connection.getMetaData().getDatabaseProductName());
            System.out.println(connection.getCatalog());
        }
    }
}