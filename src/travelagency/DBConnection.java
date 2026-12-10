// ============================================================================
// FILE : DBConnection.java
// ROLE : Gives the rest of the program ONE database connection, and knows where the database is.
// KEY POINTS:
//   - Opening a new online connection takes 1-2 seconds, so ONE connection is kept open and reused
//   - Settings (host, port, user, password) come from db.properties; the user's own file wins
//   - synchronized = only one thread at a time can use these methods
// ============================================================================
package travelagency;

// Imports: java.io / java.nio = reading and writing the settings file,
// java.sql = Connection and DriverManager (JDBC), Properties = a list of key=value settings.
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// All members are static: there is only one connection for the whole program.
public class DBConnection {
    // The user's own settings file (saved from the Database Settings window):
    // C:\Users\<name>\.travelJ\db.properties
    public static final Path USER_CONFIG = Paths.get(System.getProperty("user.home"), ".travelJ", "db.properties");

    // cfg = the settings in memory (key = value pairs).
    private static final Properties cfg = new Properties();
    // A static block runs once, when the class is used for the first time. It loads the settings.
    static { reload(); }

    // Reads the settings again. Called at the start and after the settings were saved.
    public static synchronized void reload() {
        // The settings may have changed -> forget the old connection and the cached hotels.
        closeConnection();
        BookingDAO.clearCache();
        cfg.clear();
        // Default values (local XAMPP). The files read below replace them.
        cfg.setProperty("db.host", "localhost");
        cfg.setProperty("db.port", "3306");
        cfg.setProperty("db.name", "travel_agency");
        cfg.setProperty("db.user", "root");
        cfg.setProperty("db.pass", "");
        cfg.setProperty("db.ssl",  "PREFERRED");
        // 1) The built-in settings that are packed inside the program (src/db.properties).
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) cfg.load(in);
        } catch (Exception ignored) { }
        // 2) The user's own settings. They win over the built-in ones.
        try (InputStream in = Files.newInputStream(USER_CONFIG)) {
            cfg.load(in);
        } catch (Exception ignored) { }
    }

    // Reads one setting, for example get("db.host").
    public static synchronized String get(String key) { return cfg.getProperty(key, ""); }

    // Saves the settings from the Database Settings window into the user's file, then loads them.
    public static synchronized void save(String host, String port, String name, String user, String pass, String ssl) throws Exception {
        Properties p = new Properties();
        p.setProperty("db.host", host);
        p.setProperty("db.port", port);
        p.setProperty("db.name", name);
        p.setProperty("db.user", user);
        p.setProperty("db.pass", pass);
        p.setProperty("db.ssl",  ssl);
        // Create the .travelJ folder if it does not exist yet.
        Files.createDirectories(USER_CONFIG.getParent());
        try (OutputStream out = Files.newOutputStream(USER_CONFIG)) {
            p.store(out, "travelJ database settings");
        }
        reload();
    }

    // Builds the JDBC address, for example jdbc:mysql://host:3306/database?options.
    // sslMode = encrypt the connection, the time zone is Bangladesh, the timeouts stop the program from waiting forever.
    private static String url(String host, String port, String name, String ssl) {
        return "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?sslMode=" + ssl + "&connectTimeout=8000&socketTimeout=30000&allowPublicKeyRetrieval=true"
                + "&connectionTimeZone=Asia/Dhaka&forceConnectionTimeZoneToSession=true";
    }

    // The ONE shared connection and the time when it was last used.
    private static Connection shared;
    private static long lastUsed;

    // ============================================================
    // LOGIC: Database connection (reused)
    //   ONE connection is kept open and reused (opening a new online connection takes 1-2 seconds).
    //   If it is closed or was idle for long and is no longer valid, a new one is opened.
    //   Settings (host, port, user, password) come from db.properties.
    // ============================================================
    public static synchronized Connection getConnection() throws SQLException {
        // Reuse the open connection when possible.
        long now = System.currentTimeMillis();
        if (shared != null) {
            // If it was not used for 15 seconds, test it first (the online server may have closed it).
            boolean idleLong = now - lastUsed > 15000;
            if (!shared.isClosed() && (!idleLong || shared.isValid(3))) {
                lastUsed = now;
                return shared;
            }
            closeConnection();
        }
        // No usable connection -> open a new one (this is the slow part, 1-2 seconds online).
        shared = DriverManager.getConnection(
                url(get("db.host"), get("db.port"), get("db.name"), get("db.ssl")),
                get("db.user"), get("db.pass"));
        lastUsed = now;
        return shared;
    }

    // Closes the shared connection (errors are ignored). The next getConnection() opens a new one.
    public static synchronized void closeConnection() {
        try {
            if (shared != null) shared.close();
        } catch (SQLException ignored) { }
        shared = null;
    }

    // ============================================================
    // LOGIC: Test connection button (Database Settings)
    //   Tries to connect with the typed settings and read the hotels table.
    // ============================================================
    public static void test(String host, String port, String name, String user, String pass, String ssl) throws SQLException {
        try (Connection c = DriverManager.getConnection(url(host, port, name, ssl), user, pass)) {
            c.createStatement().execute("SELECT 1 FROM hotels LIMIT 1");
        }
    }
}
