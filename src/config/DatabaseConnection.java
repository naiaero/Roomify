package config;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public final class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3308/roomify?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    static {
        muatDriver();
    }

    private DatabaseConnection() {}

    // Koneksi baru tiap dipanggil, supaya aman dipakai banyak thread
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static void muatDriver() {
        try {
            Class.forName(DRIVER_CLASS);
            return;
        } catch (ClassNotFoundException ignored) {
            // Lanjutkan dengan memuat JAR MySQL Connector dari folder lib/ secara otomatis
        }

        File jar = cariConnectorJar();
        if (jar == null) {
            throw new IllegalStateException(
                    "Driver MySQL JDBC tidak ditemukan. Pastikan mysql-connector-j-26.10.0.jar ada di folder lib/.");
        }

        try {
            URLClassLoader loader = new URLClassLoader(
                    new URL[]{jar.toURI().toURL()},
                    DatabaseConnection.class.getClassLoader()
            );
            Driver driver = (Driver) Class.forName(DRIVER_CLASS, true, loader)
                    .getDeclaredConstructor()
                    .newInstance();
            DriverManager.registerDriver(new DriverShim(driver));
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal memuat driver MySQL dari " + jar.getAbsolutePath(), ex);
        }
    }

    private static File cariConnectorJar() {
        List<File> kandidatDir = new ArrayList<>();
        File cwd = new File(System.getProperty("user.dir", "."));
        kandidatDir.add(new File(cwd, "lib"));
        kandidatDir.add(cwd);
        if (cwd.getParentFile() != null) {
            kandidatDir.add(new File(cwd.getParentFile(), "lib"));
            kandidatDir.add(cwd.getParentFile());
        }

        try {
            File codeLocation = new File(
                    DatabaseConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            File dir = codeLocation.isFile() ? codeLocation.getParentFile() : codeLocation;
            for (int i = 0; i < 4 && dir != null; i++) {
                kandidatDir.add(new File(dir, "lib"));
                kandidatDir.add(dir);
                dir = dir.getParentFile();
            }
        } catch (Exception ignored) {
        }

        for (File dir : kandidatDir) {
            if (dir == null || !dir.isDirectory()) continue;
            File[] files = dir.listFiles((d, name) ->
                    name.toLowerCase().startsWith("mysql-connector") && name.toLowerCase().endsWith(".jar"));
            if (files != null && files.length > 0) {
                return files[0];
            }
        }
        return null;
    }

    // Wrapper agar Driver dari URLClassLoader tetap dikenali DriverManager
    private static final class DriverShim implements Driver {
        private final Driver delegate;

        DriverShim(Driver delegate) {
            this.delegate = delegate;
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return delegate.connect(url, info);
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return delegate.acceptsURL(url);
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return delegate.getPropertyInfo(url, info);
        }

        @Override
        public int getMajorVersion() {
            return delegate.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return delegate.getMinorVersion();
        }

        @Override
        public boolean jdbcCompliant() {
            return delegate.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return delegate.getParentLogger();
        }
    }
}
