package com.JBoard.JBoard.dao;

import com.JBoard.JBoard.dto.CardDetailsDTO;
import com.JBoard.JBoard.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static com.JBoard.JBoard.converter.OffsetDateTimeConverter.toOffsetDateTime;
import static java.util.Objects.nonNull;

@AllArgsConstructor
public class CardDAO {

    private Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException{
        var sql = "INSERT INTO cards (title, description, board_column_id) VALUES (?, ?, ?)";
        try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            var i = 1;
            statement.setString(i++, entity.getTitle());
            statement.setString(i++, entity.getDescription());
            statement.setLong(i, entity.getBoardColumn().getId());
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getLong(1)); // pega o ID gerado
                }
            }
        }
        return entity;

    }


    public void moveToColumn(final long cardId, final long columnId) throws SQLException{
        var sql = "UPDATE cards SET board_column_id = ? WHERE id = ?";
        try(var statement = connection.prepareStatement(sql)){
            var i = 1;
            statement.setLong(i++, columnId);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }


    public Optional<CardDetailsDTO> findById(final long id) throws SQLException {
        var sql = """
                SELECT c.id,
                       c.name,
                       c.description,
                       b.block_at,
                       b.block_reason,
                       b.board_column_id,
                       bc.name,
                       (SELECT COUNT (sub_b.id)
                                FROM blocks sub_b WHERE sub_b.card_id = c.id) blocks_amount
                   FROM cards c
                   LEFT JOIN blocks b
                     ON c.id = b.card_id
                     AND b.unblock_at IS NULL
                   INNER JOIN boards_columns bc
                     ON bc.id = c.board_column_id
                   WHERE c.id = ?
                """;
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, id);
            statement.executeQuery();
            var rs = statement.getResultSet();
            if(rs.next()){
                var dto = new CardDetailsDTO(
                        rs.getLong("c.id"),
                        rs.getString("c.title"),
                        rs.getString("c.description"),
                        nonNull(rs.getString("b.block_reason")),
                        toOffsetDateTime(rs.getTimestamp(".block_at")),
                        rs.getString("b.block_reason"),
                        rs.getInt("blocks_amount"),
                        rs.getLong("c.board_column_id"),
                        rs.getString("bc.name")
                );
                return Optional.of(dto);
            }
        }
        return Optional.empty();
    }
}
