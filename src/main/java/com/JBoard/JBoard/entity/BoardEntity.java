package com.JBoard.JBoard.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static com.JBoard.JBoard.entity.BoardColumnKindEnum.CANCEL;
import static com.JBoard.JBoard.entity.BoardColumnKindEnum.INITIAL;

@Data
public class BoardEntity {

    private long id;
    private String name;
    @ToString.Exclude //para informar q esse objeto não deve aparecer no toString
    @EqualsAndHashCode.Exclude
    private List<BoardColumnEntity> boardColumns = new ArrayList<>();


    public BoardColumnEntity getInitialColumn(){
        return getFilteredColumn(bc -> bc.getKind().equals(INITIAL));
    }

    public BoardColumnEntity getCancelColumn(){
        return getFilteredColumn(bc -> bc.getKind().equals(CANCEL));
    }

    private BoardColumnEntity getFilteredColumn(Predicate<BoardColumnEntity> filter){
        return boardColumns.stream()
                .filter(filter)
                .findFirst().orElseThrow();
    }

}
