package com.sirela.config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.sql.DriverManager;

public final class DatabaseConnection {
    private static final Properties PROPS = new Properties();

    private DatabaseConnection(){
        //mencegah instansi
    }
    public static Connection getConnection()throws SQLException{
        try(InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")){
            if (input == null) {
                throw new SQLException("File db.properties tidak ditemukan");
            }
            PROPS.load(input);
        }
        catch(IOException e){
        throw new SQLException("Gagal memuat db.properties",e);
        }
    String url = PROPS.getProperty("db.url");
    String user = PROPS.getProperty("db.user");
    String password = PROPS.getProperty("db.password", "");

    if (url == null || url.isBlank()) {
        throw new SQLException("db.url kosong di db.properties");
    }
    if (user == null || user.isBlank()) {
        throw new SQLException("db.user kosong di db.properties");
    }

    return DriverManager.getConnection(url, user, password);

    }
   
}
