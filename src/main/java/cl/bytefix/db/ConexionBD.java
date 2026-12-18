package cl.bytefix.db;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static ConexionBD instancia;

    private static final String RUTA_WALLET = Paths.get(
            System.getProperty("user.home"), "Wallet_Unidad3"
    ).toString().replace("\\", "/") + "/";

    private static final String URL = "jdbc:oracle:thin:@unidad3_high?TNS_ADMIN=" + RUTA_WALLET;
    private static final String USER = "Admin";
    private static final String PASSWORD = "Apex.Duoc.2026";
    private Connection connection;

    private ConexionBD() throws SQLException {
        this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connection established successfully.");
    }

    public static ConexionBD getInstancia() throws SQLException {
        if (instancia == null || instancia.getConnection() == null || instancia.getConnection().isClosed()) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    public Connection getConnection() {
        return this.connection;
    }
}