package com.JBoard.JBoard.service;

import com.JBoard.JBoard.dao.BlockDAO;
import com.JBoard.JBoard.dao.CardDAO;
import com.JBoard.JBoard.dto.BoardColumnInfoOrderDTO;
import com.JBoard.JBoard.entity.CardEntity;
import com.JBoard.JBoard.exception.CardBlockedException;
import com.JBoard.JBoard.exception.CardFinishedException;
import com.JBoard.JBoard.exception.EntityNotFoundException;
import lombok.AllArgsConstructor;

import javax.swing.text.html.parser.Entity;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

import static com.JBoard.JBoard.entity.BoardColumnKindEnum.CANCEL;
import static com.JBoard.JBoard.entity.BoardColumnKindEnum.FINAL;

@AllArgsConstructor
public class CardService {

    private final Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            dao.insert(entity);
            connection.commit();
            return entity;
        } catch (SQLException e){
            connection.rollback();
            throw e;
        }

    }

    public void moveToNextColumn(final long cardId, final List<BoardColumnInfoOrderDTO> boardColumnInfo) throws SQLException{

        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card não foi encontrado!".formatted(cardId))
            );
            if(dto.blocked()){
                throw new CardBlockedException("erro");
            }
            var boardColumnsInfo = boardColumnInfo.stream().filter(bc -> Objects.equals(bc.id(), dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(""));
            if(boardColumnsInfo.kind().equals(FINAL)){
                throw new CardFinishedException("deu ruim");
            }
            var nextColumn = boardColumnInfo.stream().filter(bc -> bc.order() == boardColumnsInfo.order() + 1)
                    .findFirst().orElseThrow();
            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        } catch (SQLException e){

                connection.rollback();

            throw e;
        }
    }


    public void cancel(final long cardId, final long cancelColumn, final List<BoardColumnInfoOrderDTO> boardColumnInfo) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card não foi encontrado!".formatted(cardId))
            );
            if(dto.blocked()){
                throw new CardBlockedException("erro");
            }
            var boardColumnsInfo = boardColumnInfo.stream().filter(bc -> Objects.equals(bc.id(), dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(""));
            if(boardColumnsInfo.kind().equals(FINAL)){
                throw new CardFinishedException("deu ruim");
            }
            boardColumnInfo.stream().filter(bc -> bc.order() == boardColumnsInfo.order() + 1)
                    .findFirst().orElseThrow();
            dao.moveToColumn(cancelColumn, cardId);
            connection.commit();


        } catch (SQLException e){
            connection.rollback();

            throw e;
        }
    }

    public void block(final Long id, final String reason, final List<BoardColumnInfoOrderDTO> boardColumnsInfo) throws SQLException {
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id))
            );
            if (dto.blocked()){
                var message = "O card %s já está bloqueado".formatted(id);
                throw new CardBlockedException(message);
            }
            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> Objects.equals(bc.id(), dto.columnId()))
                    .findFirst()
                    .orElseThrow();
            if (currentColumn.kind().equals(FINAL) || currentColumn.kind().equals(CANCEL)){
                var message = "O card está em uma coluna do tipo %s e não pode ser bloqueado"
                        .formatted(currentColumn.kind());
                throw new IllegalStateException(message);
            }
            var blockDAO = new BlockDAO(connection);
            blockDAO.block(reason, id);
            connection.commit();
        }catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id))
            );
            if (!dto.blocked()){
                var message = "O card %s não está bloqueado".formatted(id);
                throw new CardBlockedException(message);
            }
            var blockDAO = new BlockDAO(connection);
            blockDAO.unblock(reason, id);
            connection.commit();
        }catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

}















