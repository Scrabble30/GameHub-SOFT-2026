package com.gamehub.migrationlogic.graphdb;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * Used by the backup test to compare selected MySQL rows before and after restore.
 * It prints row keys and hashes, without printing row contents or password hashes.
 */
public class BackupSnapshotManifest {

    public static void main(String[] args) {
        int port = Integer.parseInt(args[0]);
        String url = "jdbc:mysql://127.0.0.1:" + port
                + "/gameHub?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true";
        var dataSource = new DriverManagerDataSource(url, "root", System.getenv("MYSQL_PWD"));
        var jdbc = new JdbcTemplate(dataSource);

        jdbc.execute((ConnectionCallback<Void>) connection -> {
            printSnapshot(connection);
            return null;
        });
    }

    private static void printSnapshot(Connection connection) throws SQLException {
        var tables = new TreeMap<>(MySqlSnapshot.read(connection).tables());
        for (var table : tables.entrySet()) {
            String tableName = table.getKey();
            var primaryKeyColumns = readPrimaryKeyColumns(connection, tableName);
            var rowHashes = new TreeMap<String, String>();

            for (var row : table.getValue()) {
                String key = buildPrimaryKey(row, primaryKeyColumns);
                if (rowHashes.put(key, hashRow(row)) != null) {
                    throw new IllegalStateException("Duplicate key in " + tableName);
                }
            }

            System.out.println(tableName + "\trows\t" + rowHashes.size());
            rowHashes.forEach((key, hash) -> System.out.println(tableName + "\t" + key + "\t" + hash));
        }
    }

    private static Map<Integer, String> readPrimaryKeyColumns(Connection connection, String tableName)
            throws SQLException {
        var columns = new TreeMap<Integer, String>();
        try (var keys = connection.getMetaData().getPrimaryKeys(connection.getCatalog(), null, tableName)) {
            while (keys.next()) {
                columns.put(keys.getInt("KEY_SEQ"), keys.getString("COLUMN_NAME"));
            }
        }
        if (columns.isEmpty()) {
            throw new IllegalStateException("Missing primary key: " + tableName);
        }
        return columns;
    }

    private static String buildPrimaryKey(Map<String, Object> row, Map<Integer, String> primaryKeyColumns) {
        var key = new StringBuilder();
        for (String column : primaryKeyColumns.values()) {
            appendField(key, column);
            appendField(key, Objects.requireNonNull(row.get(column), column).toString());
        }
        return key.toString();
    }

    private static String hashRow(Map<String, Object> row) {
        var encoded = new StringBuilder();
        for (var entry : new TreeMap<>(row).entrySet()) {
            if (!entry.getKey().equals("password_hash")) {
                appendField(encoded, entry.getKey());
                appendField(encoded, entry.getValue().toString());
            }
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(encoded.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static void appendField(StringBuilder output, String value) {
        output.append(value.length()).append('#').append(value);
    }
}
