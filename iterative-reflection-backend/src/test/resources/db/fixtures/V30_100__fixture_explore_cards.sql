-- TEST-ONLY: explore cards for the active fixture careers (R12.1), so the fixture catalog stays valid.
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Alpha is for puzzle lovers.' FROM careers WHERE title = 'Fixture Career Alpha';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Beta is for people people.' FROM careers WHERE title = 'Fixture Career Beta';
