-- Explore cards (R12.1, D39): one card per career in the career module's own tables.
CREATE TABLE explore_cards (
  career_id BIGINT PRIMARY KEY,
  hook      VARCHAR(500) NOT NULL,
  CONSTRAINT explore_cards_career_fk FOREIGN KEY (career_id) REFERENCES careers (id)
);

CREATE TABLE explore_card_blocks (
  career_id   BIGINT NOT NULL,
  block_order INT NOT NULL,
  block_type  VARCHAR(20) NOT NULL,
  url         VARCHAR(2000) NOT NULL,
  label       VARCHAR(200),
  PRIMARY KEY (career_id, block_order),
  CONSTRAINT explore_card_blocks_card_fk FOREIGN KEY (career_id) REFERENCES explore_cards (career_id),
  CONSTRAINT explore_card_blocks_type_ck CHECK (block_type IN ('VIDEO_EMBED', 'IMAGE_URL', 'EXTERNAL_LINK'))
);
