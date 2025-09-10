package com.JBoard.JBoard.dto;

import com.JBoard.JBoard.entity.BoardColumnKindEnum;

public record BoardColumnInfoOrderDTO(long id, int order, BoardColumnKindEnum kind) {
}
