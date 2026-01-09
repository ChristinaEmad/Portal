package utils.database;

import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for database operations in tests
 * Provides methods for executing queries and handling database connections
 */
public class DatabaseUtil {
    private static final Logger log = LoggerUtils.getLogger(DatabaseUtil.class);
    private static final ConfigManager config = ConfigManager.getInstance();
    private static final ThreadLocal<Connection> connectionThreadLocal = new ThreadLocal<>();

    private DatabaseUtil() {
        // Utility class, no instantiation
    }

    /**
     * Get a database connection from the connection pool
     *
     * @return Database connection
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        Connection connection = connectionThreadLocal.get();

        if (connection == null || connection.isClosed()) {
            String url = config.getProperty("db.url");
            String username = config.getProperty("db.username");
            String password = config.getProperty("db.password");

            log.info("Creating new database connection to: {}", url);
            connection = DriverManager.getConnection(url, username, password);
            connectionThreadLocal.set(connection);
        }

        return connection;
    }

    /**
     * Close the database connection
     */
    public static void closeConnection() {
        Connection connection = connectionThreadLocal.get();

        if (connection != null) {
            try {
                log.info("Closing database connection");
                connection.close();
                connectionThreadLocal.remove();
            } catch (SQLException e) {
                log.error("Error closing database connection: {}", e.getMessage());
            }
        }
    }

    /**
     * Execute a SELECT query and return results as a list of maps
     *
     * @param query  SQL query
     * @param params Query parameters (optional)
     * @return List of maps (column name -> value)
     */
    public static List<Map<String, Object>> executeQuery(String query, Object... params) {
        log.info("Executing query: {}", query);
        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement stmt = prepareStatement(connection, query, params);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                results.add(row);
            }

            log.info("Query returned {} results", results.size());
            return results;
        } catch (SQLException e) {
            log.error("Error executing query: {}", e.getMessage());
            throw new RuntimeException("Database query failed", e);
        }
    }

    /**
     * Execute a SELECT query and return a single result
     *
     * @param query  SQL query
     * @param params Query parameters (optional)
     * @return Map of column name -> value, or null if no results
     */
    public static Map<String, Object> executeQuerySingle(String query, Object... params) {
        List<Map<String, Object>> results = executeQuery(query, params);

        if (results.isEmpty()) {
            return null;
        }

        if (results.size() > 1) {
            log.warn("Query returned multiple results, returning only the first one");
        }

        return results.get(0);
    }

    /**
     * Execute an UPDATE, INSERT, or DELETE query
     *
     * @param query  SQL query
     * @param params Query parameters (optional)
     * @return Number of affected rows
     */
    public static int executeUpdate(String query, Object... params) {
        log.info("Executing update: {}", query);

        try (Connection connection = getConnection();
             PreparedStatement stmt = prepareStatement(connection, query, params)) {

            int affectedRows = stmt.executeUpdate();
            log.info("Update affected {} rows", affectedRows);
            return affectedRows;
        } catch (SQLException e) {
            log.error("Error executing update: {}", e.getMessage());
            throw new RuntimeException("Database update failed", e);
        }
    }

    /**
     * Execute an INSERT query and return the generated keys
     *
     * @param query  SQL query
     * @param params Query parameters (optional)
     * @return Map of generated keys
     */
    public static Map<String, Object> executeInsert(String query, Object... params) {
        log.info("Executing insert: {}", query);

        try (Connection connection = getConnection();
             PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            setParameters(stmt, params);
            stmt.executeUpdate();

            Map<String, Object> generatedKeys = new HashMap<>();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        generatedKeys.put(columnName, value);
                    }
                }
            }

            log.info("Insert successful, generated keys: {}", generatedKeys);
            return generatedKeys;
        } catch (SQLException e) {
            log.error("Error executing insert: {}", e.getMessage());
            throw new RuntimeException("Database insert failed", e);
        }
    }

    /**
     * Execute a stored procedure
     *
     * @param procedureName Procedure name
     * @param params        Procedure parameters (optional)
     * @return List of maps (column name -> value) if procedure returns results
     */
    public static List<Map<String, Object>> executeStoredProcedure(String procedureName, Object... params) {
        log.info("Executing stored procedure: {}", procedureName);
        String query = buildStoredProcedureCall(procedureName, params.length);

        try (Connection connection = getConnection();
             CallableStatement stmt = connection.prepareCall(query)) {

            setParameters(stmt, params);

            boolean hasResults = stmt.execute();
            List<Map<String, Object>> results = new ArrayList<>();

            if (hasResults) {
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            String columnName = metaData.getColumnName(i);
                            Object value = rs.getObject(i);
                            row.put(columnName, value);
                        }
                        results.add(row);
                    }
                }
            }

            log.info("Stored procedure returned {} results", results.size());
            return results;
        } catch (SQLException e) {
            log.error("Error executing stored procedure: {}", e.getMessage());
            throw new RuntimeException("Stored procedure execution failed", e);
        }
    }

    /**
     * Build a stored procedure call string
     *
     * @param procedureName Procedure name
     * @param paramCount    Number of parameters
     * @return Stored procedure call string
     */
    private static String buildStoredProcedureCall(String procedureName, int paramCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("{call ").append(procedureName).append("(");

        for (int i = 0; i < paramCount; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }

        sb.append(")}");
        return sb.toString();
    }

    /**
     * Prepare a statement with parameters
     *
     * @param connection Database connection
     * @param query      SQL query
     * @param params     Query parameters
     * @return Prepared statement
     * @throws SQLException if preparation fails
     */
    private static PreparedStatement prepareStatement(Connection connection, String query, Object... params) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(query);
        setParameters(stmt, params);
        return stmt;
    }

    /**
     * Set parameters on a prepared statement
     *
     * @param stmt   Prepared statement
     * @param params Parameters to set
     * @throws SQLException if setting parameters fails
     */
    private static void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object param = params[i];
            int paramIndex = i + 1;

            if (param == null) {
                stmt.setNull(paramIndex, Types.NULL);
            } else if (param instanceof String) {
                stmt.setString(paramIndex, (String) param);
            } else if (param instanceof Integer) {
                stmt.setInt(paramIndex, (Integer) param);
            } else if (param instanceof Long) {
                stmt.setLong(paramIndex, (Long) param);
            } else if (param instanceof Double) {
                stmt.setDouble(paramIndex, (Double) param);
            } else if (param instanceof Boolean) {
                stmt.setBoolean(paramIndex, (Boolean) param);
            } else if (param instanceof Date) {
                stmt.setDate(paramIndex, (Date) param);
            } else if (param instanceof Timestamp) {
                stmt.setTimestamp(paramIndex, (Timestamp) param);
            } else {
                stmt.setObject(paramIndex, param);
            }
        }
    }

    /**
     * Execute a transaction with multiple queries
     *
     * @param queries    List of SQL queries
     * @param paramsList List of parameter arrays for each query
     * @return Number of affected rows (sum of all queries)
     */
    public static int executeTransaction(List<String> queries, List<Object[]> paramsList) {
        log.info("Executing transaction with {} queries", queries.size());
        Connection connection = null;

        try {
            connection = getConnection();
            connection.setAutoCommit(false);

            int totalAffectedRows = 0;

            for (int i = 0; i < queries.size(); i++) {
                String query = queries.get(i);
                Object[] params = paramsList.get(i);

                try (PreparedStatement stmt = prepareStatement(connection, query, params)) {
                    totalAffectedRows += stmt.executeUpdate();
                }
            }

            connection.commit();
            log.info("Transaction committed successfully, affected {} rows", totalAffectedRows);
            return totalAffectedRows;
        } catch (SQLException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                    log.info("Transaction rolled back due to error");
                }
            } catch (SQLException rollbackEx) {
                log.error("Error rolling back transaction: {}", rollbackEx.getMessage());
            }

            log.error("Error executing transaction: {}", e.getMessage());
            throw new RuntimeException("Database transaction failed", e);
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                log.error("Error resetting auto-commit: {}", e.getMessage());
            }
        }
    }

    /**
     * Check if a table exists
     *
     * @param tableName Table name
     * @return true if the table exists
     */
    public static boolean tableExists(String tableName) {
        try (Connection connection = getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("Error checking if table exists: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Clean up all test data from a table
     *
     * @param tableName Table name
     * @param condition WHERE condition (optional)
     * @return Number of deleted rows
     */
    public static int cleanupTable(String tableName, String condition) {
        String query = "DELETE FROM " + tableName;

        if (condition != null && !condition.isEmpty()) {
            query += " WHERE " + condition;
        }

        return executeUpdate(query);
    }

    /**
     * دالة main مؤقتة للتحقق السريع من الاتصال بالـ DB.
     * يمكن حذفها بعد التأكد من عمل الاتصال.
     */
    public static void main(String[] args) {
        Connection testConn = null;
        try {
            System.out.println("--- Starting DB Connection Test ---");

            // محاولة الاتصال باستخدام دالتك الموجودة
            testConn = getConnection();

            if (testConn != null && !testConn.isClosed()) {
                System.out.println("\n✅ SUCCESS: Database connection is established and active.");

                // يمكنك إضافة استعلام بسيط للتأكد من أن السيرفر يستجيب
                // مثال: List<Map<String, Object>> result = executeQuery("SELECT 1 AS check_status");
                //       System.out.println("DB responded to SELECT query.");

            } else {
                System.out.println("\n❌ FAILED: Connection object is null or closed unexpectedly.");
            }

        } catch (SQLException e) {
            System.err.println("\n❌ FAILED: Could not connect to the database.");
            System.err.println("------------------------------------------------------------------");
            System.err.println("1. Check DB Server status (MySQL/PostgreSQL/etc. is running).");
            System.err.println("2. Check 'db.url', 'db.username', 'db.password' in your ConfigManager source.");
            System.err.println("3. Check for firewall blocks on the DB port.");
            System.err.println("------------------------------------------------------------------");
            System.err.println("Detailed SQL Error: " + e.getMessage());
            // e.printStackTrace(); // إلغاء التعليق إذا احتجتِ إلى تتبع كامل للخطأ
        } finally {
            // إغلاق الاتصال باستخدام دالتك الموجودة
            closeConnection();
            System.out.println("\n--- DB Connection Test Finished ---");
        }
    }
} //
