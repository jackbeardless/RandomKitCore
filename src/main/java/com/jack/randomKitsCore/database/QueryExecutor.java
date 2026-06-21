package com.jack.randomKitsCore.database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thin async JDBC wrapper backed by Java 21 virtual threads.
 * All public methods return CompletableFuture and never block the caller.
 */
public final class QueryExecutor {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private final DataSource dataSource;
    private final ExecutorService executor;

    public QueryExecutor(DataSource dataSource) {
        this.dataSource = dataSource;
        // Virtual threads: cheap, no pool cap needed for I/O-bound DB work
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    /** Query for a single optional row. */
    public <T> CompletableFuture<Optional<T>> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection c = dataSource.getConnection();
                 PreparedStatement ps = prepare(c, sql, params);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper.map(rs)) : Optional.empty();
            } catch (SQLException e) {
                throw new RuntimeException("queryOne failed: " + sql, e);
            }
        }, executor);
    }

    /** Query for a list of rows. */
    public <T> CompletableFuture<List<T>> queryList(String sql, RowMapper<T> mapper, Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            List<T> results = new ArrayList<>();
            try (Connection c = dataSource.getConnection();
                 PreparedStatement ps = prepare(c, sql, params);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapper.map(rs));
                return results;
            } catch (SQLException e) {
                throw new RuntimeException("queryList failed: " + sql, e);
            }
        }, executor);
    }

    /** Execute an INSERT/UPDATE/DELETE and return the affected row count. */
    public CompletableFuture<Integer> update(String sql, Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection c = dataSource.getConnection();
                 PreparedStatement ps = prepare(c, sql, params)) {
                return ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("update failed: " + sql, e);
            }
        }, executor);
    }

    /** Execute an INSERT and return the generated key. */
    public CompletableFuture<Long> insertGetKey(String sql, Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection c = dataSource.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) return keys.getLong(1);
                    throw new SQLException("No generated key returned");
                }
            } catch (SQLException e) {
                throw new RuntimeException("insertGetKey failed: " + sql, e);
            }
        }, executor);
    }

    /** Batch INSERT/UPDATE in a single transaction. */
    public CompletableFuture<int[]> batch(String sql, List<Object[]> paramsList) {
        return CompletableFuture.supplyAsync(() -> {
            if (paramsList.isEmpty()) return new int[0];
            try (Connection c = dataSource.getConnection()) {
                c.setAutoCommit(false);
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    for (Object[] params : paramsList) {
                        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
                        ps.addBatch();
                    }
                    int[] result = ps.executeBatch();
                    c.commit();
                    return result;
                } catch (SQLException e) {
                    c.rollback();
                    throw e;
                } finally {
                    c.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new RuntimeException("batch failed: " + sql, e);
            }
        }, executor);
    }

    private PreparedStatement prepare(Connection c, String sql, Object[] params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }

    public void shutdown() {
        executor.shutdown();
    }
}
