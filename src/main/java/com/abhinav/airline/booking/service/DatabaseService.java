package com.abhinav.airline.booking.service;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.jdbcclient.JDBCConnectOptions;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.*;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Central DB bootstrap + helpers. */
public class DatabaseService {

    private final Vertx vertx;
    private final Pool pool;   // keep the concrete type so we can read generated keys

    public DatabaseService(Vertx vertx, JsonObject cfg) {
        this.vertx = vertx;

        JsonObject db = cfg.getJsonObject("database");

        JDBCConnectOptions connect = new JDBCConnectOptions()
                .setJdbcUrl(db.getString("url"))
                .setUser(db.getString("user", "sa"))
                .setPassword(db.getString("password", ""));

        PoolOptions poolOptions = new PoolOptions().setMaxSize(10);

        // Vert.x 5 static factory returns a type that implements Pool; cast to JDBCPool for clarity
        this.pool = JDBCPool.pool(vertx, connect, poolOptions);
    }

    /** Generic pool for reads. */
    public Pool pool() {
        return pool;

    }
    /** Initialize H2 with schema then seed data. */
    public Future<Void> initDatabase() {
        return runSqlResourceSequentially("schema.sql")
                .compose(v -> runSqlResourceSequentially("data.sql"));
    }

    /** Read a classpath SQL file and execute semicolon-terminated statements on one connection. */
    private Future<Void> runSqlResourceSequentially(String resourceName) {
        String sql = readClasspathResource(resourceName);
        if (sql == null || sql.isBlank()) return Future.succeededFuture();

        Promise<Void> promise = Promise.promise();
        String[] raw = sql.split(";");

        pool.getConnection()
                .compose((SqlConnection conn) -> {
                    Future<Void> chain = Future.succeededFuture();
                    for (String stmt : raw) {
                        final String s = stripComments(stmt).trim();
                        if (!s.isEmpty()) {
                            chain = chain.compose(v -> conn.query(s).execute().mapEmpty());
                        }
                    }
                    // close connection afterwards
                    return chain.eventually(() -> conn.close());
                })
                .onSuccess(v -> promise.complete())
                .onFailure(promise::fail);

        return promise.future();
    }

    /** Helper: remove '--' line comments and '/* ... *​/' blocks */
    private static String stripComments(String sql) {
        if (sql == null) return "";
        // strip block comments
        String noBlock = sql.replaceAll("/\\*.*?\\*/", " ");
        StringBuilder out = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        new java.io.ByteArrayInputStream(noBlock.getBytes(StandardCharsets.UTF_8)),
                        StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--")) continue;
                out.append(line).append('\n');
            }
        } catch (Exception ignore) {
            return noBlock;
        }
        return out.toString();
    }

    private static String readClasspathResource(String resourceName) {
        ClassLoader cl = DatabaseService.class.getClassLoader();
        try (InputStream is = cl.getResourceAsStream(resourceName)) {
            if (is == null) return null;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            }
        } catch (Exception e) {
            return null;
        }
    }

}
