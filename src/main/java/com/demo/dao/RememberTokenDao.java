package com.demo.dao;

import com.demo.model.RememberToken;
import com.demo.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class RememberTokenDao {

    public RememberTokenDao() {
        DatabaseUtil.initialize();
    }

    public boolean insert(RememberToken token) {
        String sql = "insert into remember_token "
                + "(user_id, selector, validator_hash, expires_at, created_at) "
                + "values (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql,
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, token.getUserId());
            stmt.setString(2, token.getSelector());
            stmt.setString(3, token.getValidatorHash());
            stmt.setTimestamp(4, new Timestamp(token.getExpiresAt().getTime()));
            stmt.setTimestamp(5, new Timestamp(token.getCreatedAt().getTime()));
            int affected = stmt.executeUpdate();
            if (affected == 1) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        token.setId(keys.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to insert remember token", e);
        }
        return false;
    }

    public RememberToken findBySelector(String selector) {
        String sql = "select * from remember_token where selector = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, selector);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to find remember token", e);
        }
        return null;
    }

    public boolean updateValidatorHash(String selector, String validatorHash) {
        String sql = "update remember_token set validator_hash = ? where selector = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, validatorHash);
            stmt.setString(2, selector);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update remember token", e);
        }
    }

    public boolean deleteBySelector(String selector) {
        String sql = "delete from remember_token where selector = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, selector);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete remember token", e);
        }
    }

    public boolean deleteByUserId(long userId) {
        String sql = "delete from remember_token where user_id = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            return stmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to delete remember tokens by user", e);
        }
    }

    private RememberToken mapRow(ResultSet rs) throws SQLException {
        RememberToken token = new RememberToken();
        token.setId(rs.getLong("id"));
        token.setUserId(rs.getLong("user_id"));
        token.setSelector(rs.getString("selector"));
        token.setValidatorHash(rs.getString("validator_hash"));
        token.setExpiresAt(rs.getTimestamp("expires_at"));
        token.setCreatedAt(rs.getTimestamp("created_at"));
        return token;
    }
}
