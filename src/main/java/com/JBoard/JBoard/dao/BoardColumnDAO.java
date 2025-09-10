package com.JBoard.JBoard.dao;

import com.JBoard.JBoard.dto.BoardColumnDTO;
import com.JBoard.JBoard.entity.BoardColumnEntity;
import com.JBoard.JBoard.entity.CardEntity;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.JBoard.JBoard.entity.BoardColumnKindEnum.findByName;
import static java.util.Objects.isNull;

@RequiredArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnEntity insert(final BoardColumnEntity entity) throws SQLException{
        var sql = "INSERT INTO boards_columns (name, `order`, kind, board_id) VALUES (?, ?, ?, ?)";
        try(var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            var i = 1;
            statement.setString(i++, entity.getName());
            statement.setInt(i++, entity.getOrder());
            statement.setString(i++, entity.getKind().name());
            statement.setLong(i, entity.getBoard().getId());
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getLong(1)); // pega o ID gerado
                }
                return entity;
            }
        }
    }

    public List<BoardColumnEntity> findByBoardId(long id) throws SQLException{
        List<BoardColumnEntity> entities = new ArrayList<>();
        var sql = "SELECT id, name, `order`, kind FROM boards_columns WHERE board_id = ? ORDER BY `order`";
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, id);
            statement.executeQuery();
            var rs = statement.getResultSet();
            while (rs.next()){
                var entity = new BoardColumnEntity();
                entity.setId(rs.getLong("id"));
                entity.setName(rs.getString("name"));
                entity.setOrder(rs.getInt("order"));
                entity.setKind(findByName(rs.getString("kind")));
                entities.add(entity);
            }
            return entities;
        }
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(long id) throws SQLException{
        List<BoardColumnDTO> dtos = new ArrayList<>();
        var sql = """
                SELECT bc.id,
                       bc.name,
                       bc.kind
                       (SELECT COUNT (c.id)
                            FROM cards c
                            WHERE c.board_column_id = bc.id) cards_amount
                   FROM boards_columns bc
                   WHERE board_id = ? ORDER BY `order`""";
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, id);
            statement.executeQuery();
            var rs = statement.getResultSet();
            while (rs.next()){
                var dto = new BoardColumnDTO(
                        rs.getLong("bc.id"),
                        rs.getString("bc.name"),
                        findByName(rs.getString("bc.kind")),
                        rs.getInt("cards_amount")

                );

                dtos.add(dto);
            }
            return dtos;
        }
    }


    public Optional<BoardColumnEntity> findById(long id) throws SQLException{
        var sql = """ 
                        SELECT bc.name,
                               bc.kind,
                               c.id,
                               c.title,
                               c.description
                        FROM boards_columns bc
                        LEFT JOIN cards c
                            ON c.board_column_id = bc.id
                        WHERE bc.id = ?
                  """;
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, id);
            statement.executeQuery();
            var rs = statement.getResultSet();
            if(rs.next()){
                var entity = new BoardColumnEntity();
                entity.setName(rs.getString("bc.name"));
                entity.setKind(findByName(rs.getString("bc.kind")));

                do{
                    if(isNull(rs.getString("c.title"))){
                        break;
                    }
                    var card = new CardEntity();
                    card.setId(rs.getLong("c.id"));
                    card.setTitle(rs.getString("c.title"));
                    card.setDescription(rs.getString("c.description"));
                    entity.getCards().add(card);
                }while (rs.next());
                return Optional.of(entity);
            }

            return Optional.empty();
        }
    }

}







