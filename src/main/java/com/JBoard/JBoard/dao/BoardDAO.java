package com.JBoard.JBoard.dao;

import com.JBoard.JBoard.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

@AllArgsConstructor
public class BoardDAO {

    private final Connection connection;

    public BoardEntity insert(final BoardEntity entity) throws SQLException{
        var sql = "INSERT INTO boards (name) VALUES (?)";
        try(var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getName());
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getLong(1)); // pega o ID gerado
                }
            }
            return entity;
        }
    }

    public void delete(final long id) throws SQLException{
        var sql = "DELETE FROM boards WHERE id = ?";
        try(var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    public Optional<BoardEntity> findById(final long id) throws SQLException{
        var sql = "SELECT id, name FROM boards WHERE id = ?";
        try(var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeQuery();
            var rs = statement.getResultSet();
            if(rs.next()){
                var entity = new BoardEntity();
                entity.setId(rs.getLong("id"));
                entity.setName(rs.getString("name"));
                return Optional.of(entity);
            }
            return Optional.empty();
        }
    }

    public boolean exists(final long id) throws SQLException{
        var sql = "SELECT 1 FROM boards WHERE id = ?";
        try(var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeQuery();
            return statement.getResultSet().next();
        }
    }

}
