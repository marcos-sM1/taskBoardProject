CREATE TABLE cards(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(255) NOT NULL,
    `order` INT NOT NULL,
    board_column_id BIGINT NOT NULL,
    CONSTRAINT fk_boards_columns__cards FOREIGN KEY (board_column_id) REFERENCES boards_columns(id) ON DELETE CASCADE
)engine=InnoDB;