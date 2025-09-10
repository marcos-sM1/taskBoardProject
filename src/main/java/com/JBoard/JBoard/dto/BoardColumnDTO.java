package com.JBoard.JBoard.dto;

import com.JBoard.JBoard.entity.BoardColumnKindEnum;

public record BoardColumnDTO(long id, String name, BoardColumnKindEnum kind, int cardsAmount) {

}
