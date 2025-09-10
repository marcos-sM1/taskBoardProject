package com.JBoard.JBoard.ui;

import com.JBoard.JBoard.dto.BoardColumnInfoOrderDTO;
import com.JBoard.JBoard.entity.BoardColumnEntity;
import com.JBoard.JBoard.entity.BoardEntity;
import com.JBoard.JBoard.entity.CardEntity;
import com.JBoard.JBoard.service.BoardColumnQueryService;
import com.JBoard.JBoard.service.BoardQueryService;
import com.JBoard.JBoard.service.CardQueryService;
import com.JBoard.JBoard.service.CardService;
import lombok.AllArgsConstructor;

import java.sql.SQLException;
import java.util.Scanner;

import static com.JBoard.JBoard.config.ConnectionConfig.getConnection;
import static com.JBoard.JBoard.entity.BoardColumnKindEnum.INITIAL;

@AllArgsConstructor
public class BoardMenu {

    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    private final BoardEntity entity;

    public void execute(){
        try {
            System.out.printf("Bem Vindo!! \n board(active): %s\n", entity.getId());
            var option = -1;
            while (option != 9) {
                System.out.println("1 - Criar card");
                System.out.println("2 - Mover card");
                System.out.println("3 - Bloquear card");
                System.out.println("4 - Desbloquear card");
                System.out.println("5 - Cancelar");

                System.out.println("6 - Vizualisar board");
                System.out.println("7 - Vizualizar coluna com cards");
                System.out.println("8 - Ver card");

                System.out.println("9 - Voltar para menu anterior");

                System.out.println("10 - Sair");
                option = scanner.nextInt();
                switch (option) {
                    case 1 -> createCard();
                    case 2 -> moveCardToNextColumn();
                    case 3 -> blockCard();
                    case 4 -> unblockCard();
                    case 5 -> cancelCard();
                    case 6 -> showBoard();
                    case 7 -> showColumn();
                    case 8 -> showCard();
                    case 9 -> System.out.println("Voltando para o menu anterior...");
                    case 10 -> System.exit(0);
                    default -> System.out.println("Opção inválida '-' ");
                }
            }
        } catch (SQLException e){
            e.printStackTrace();
            System.exit(0);
        }

    }

    private void createCard() throws SQLException{
        var card = new CardEntity();
        System.out.println("Informe o título do card:");
        card.setTitle(scanner.next());
        System.out.println("Informe o descricao do card:");
        card.setDescription(scanner.next());
        card.setBoardColumn(entity.getInitialColumn());
        try (var connection = getConnection()){
            new CardService(connection).insert(card);
        }
    }

    private void moveCardToNextColumn() throws SQLException {
        System.out.println("Informe o id do card que quer mover: ");
        var cardId = scanner.nextLong();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoOrderDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try (var connection = getConnection()){
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
        } catch (RuntimeException e){
            System.out.println(e.getMessage());
        }

    }

    private void blockCard() throws SQLException{
        System.out.println("Informe o id para bloquear");
        var cardId = scanner.nextLong();
        System.out.println("Informe o motivo:");
        var reason = scanner.next();
    }

    private void unblockCard() throws SQLException{
    }

    private void cancelCard() throws SQLException{
        System.out.println("Informe o id do card que quer cancelar: ");
        var cardId = scanner.nextLong();
        var cancelColumn = entity.getCancelColumn();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoOrderDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();

        try (var connection = getConnection()){
            new CardService(connection).cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
        } catch (RuntimeException e){
            System.out.println(e.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try(var connection = getConnection()){
            var optional = new BoardQueryService(connection).showBoardDetails(entity.getId());
            optional.ifPresent(b -> {
                System.out.printf("Board [%s, %s]\n", b.id(), b.name());
                b.columns().forEach(c -> {
                    System.out.printf("Coluna [%s] tipo: [%s] tem %s cards\n", c.name(), c.kind(), c.cardsAmount());
                });
            });
        }
    }

    private void showColumn() throws SQLException{
        System.out.printf("Ecolha uma coluna do board: %s\n", entity.getName());
        var columnsIds = entity.getBoardColumns().stream().map(BoardColumnEntity::getId).toList();
        var selectedColumn = -1L;
        while (!columnsIds.contains(selectedColumn)){
            entity.getBoardColumns().forEach(c -> System.out.printf("%s - %s [%s]\n", c.getId(), c.getName(), c.getKind()));
            selectedColumn = scanner.nextLong();
        }
        try (var connection = getConnection()){
            var column = new BoardColumnQueryService(connection).findById(selectedColumn);
            column.ifPresent(co -> {
                System.out.printf("Coluna %s tipo %s\n", co.getName(), co.getKind());
                co.getCards().forEach(ca -> System.out.printf("Card %s - %s\nDescription: %s", ca.getId(), ca.getTitle(), ca.getDescription()));
            });
        }
    }

    private void showCard() throws SQLException{
        System.out.println("Informe o ID do card q deseja visualizar: ");
        var selectedCardId = scanner.nextLong();
        try(var connection = getConnection()){
            new CardQueryService(connection).findById(selectedCardId)
                    .ifPresentOrElse(c -> {
                        System.out.printf("Card %s - %s.\nDescrição: %s\nJá foi bloqueado %s vezes.\n", c.id(), c.title(), c.description(), c.blocksAmount());
                        System.out.println(c.blocked() ? "Está bloqueado. Motivo: %s" + c.blockReason() : "Não está bloqueado");
                        System.out.printf("\nEstá na coluna: %s - %s\n", c.columnId(), c.columnName());
                    }, () -> System.out.printf("Não existe card com o id: %s\n", selectedCardId));
        }
    }

}
