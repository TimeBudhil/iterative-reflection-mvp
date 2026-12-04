CREATE TABLE explore_swipes (
  student_id BIGINT NOT NULL,
  career_id  BIGINT NOT NULL,
  direction  VARCHAR(16) NOT NULL,
  swiped_at  TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (student_id, career_id),
  CONSTRAINT explore_swipes_direction_ck CHECK (direction IN ('INTERESTED', 'NOT_FOR_ME')),
  CONSTRAINT explore_swipes_student_fk FOREIGN KEY (student_id) REFERENCES users (id),
  CONSTRAINT explore_swipes_career_fk FOREIGN KEY (career_id) REFERENCES careers (id)
);

CREATE TABLE explore_state (
  student_id           BIGINT PRIMARY KEY,
  unlocked_at          TIMESTAMP WITH TIME ZONE,
  last_swiped_career_id BIGINT,
  CONSTRAINT explore_state_student_fk FOREIGN KEY (student_id) REFERENCES users (id),
  CONSTRAINT explore_state_career_fk FOREIGN KEY (last_swiped_career_id) REFERENCES careers (id)
);

ALTER TABLE affinity_contributions DROP CONSTRAINT affinity_source_type_ck;
ALTER TABLE affinity_contributions ADD CONSTRAINT affinity_source_type_ck
  CHECK (source_type IN ('REFLECTION', 'INTAKE', 'ABANDON', 'SWIPE'));
