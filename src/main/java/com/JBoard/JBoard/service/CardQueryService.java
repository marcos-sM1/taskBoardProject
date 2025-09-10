package com.JBoard.JBoard.service;

import com.JBoard.JBoard.dao.BoardColumnDAO;
import com.JBoard.JBoard.dao.CardDAO;
import com.JBoard.JBoard.dto.CardDetailsDTO;
import com.JBoard.JBoard.entity.BoardColumnEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class CardQueryService {

    private final Connection connection;

    public Optional<CardDetailsDTO> findById(final long id) throws SQLException {
        var dao = new CardDAO(connection);
        return dao.findById(id);
    }
}
