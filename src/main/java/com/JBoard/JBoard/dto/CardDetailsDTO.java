package com.JBoard.JBoard.dto;

import java.time.OffsetDateTime;

public record CardDetailsDTO(long id, String title, String description, boolean blocked, OffsetDateTime block_at,
                             String blockReason, int blocksAmount, long columnId,
                             String columnName) {
}
