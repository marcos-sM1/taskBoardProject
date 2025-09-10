CREATE TABLE blocks(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    block_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    block_reason VARCHAR(255) NOT NULL,
    unblock_at TIMESTAMP NULL,
    unblock_reason VARCHAR(255) NOT NULL,
    card_id BIGINT NOT NULL,
    CONSTRAINT fk_cards__blocks FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE
)engine=InnoDB;