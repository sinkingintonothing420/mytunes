package sea.mytunes.dal;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnect {

    public Connection getConnection() throws SQLException {

        SQLServerDataSource ds = new SQLServerDataSource();

        ds.setServerName("IP_ADDRESS");
        ds.setPortNumber(1433);
        ds.setDatabaseName("DATABASE_NAME");
        ds.setUser("USER_NAME");
        ds.setPassword("USER_PASSWORD");
        ds.setTrustServerCertificate(true);

        return ds.getConnection();

    }
}
