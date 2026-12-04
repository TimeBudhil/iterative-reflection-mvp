-- Seed explore cards for the 27 seeded careers (R12.1, D39). Hooks are written fresh; the video and
-- Occupational Outlook link of each card reuse the career's own seeded blocks (links hand-checked per D27).

INSERT INTO explore_cards (career_id, hook) SELECT id, 'Be the person who notices the small change that saves a patient. Would you like a job where every shift puts you right beside people at their most vulnerable?' FROM careers WHERE title = 'Registered Nurse';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Help someone take their first steps after an injury, then watch them run again. Recovery is slow, and you are the coach who makes it feel possible.' FROM careers WHERE title = 'Physical Therapist';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'The call comes in and you have minutes to turn chaos into a plan. Can you stay steady when everyone around you cannot?' FROM careers WHERE title = 'Paramedic';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Type a few lines and make something exist that did not exist a minute ago. Apps, games and tools all start with someone like you.' FROM careers WHERE title = 'Software Developer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Somewhere an attacker is probing a system, and you are the one who spots the trail. It is part puzzle, part detective work.' FROM careers WHERE title = 'Cybersecurity Analyst';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Hidden inside millions of numbers is an answer nobody has found yet. Your job is to dig it out and explain it to people.' FROM careers WHERE title = 'Data Scientist';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Every bridge, road and water pipe you rely on was designed by someone. Imagine pointing at a structure and saying you helped build it.' FROM careers WHERE title = 'Civil Engineer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Build a machine that sees, moves and decides on its own. It mixes code, electronics and a lot of tinkering.' FROM careers WHERE title = 'Robotics Engineer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Engines, gears, wind turbines and medical devices all need someone who understands how things move. You get to design what other people hold and ride.' FROM careers WHERE title = 'Mechanical Engineer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Without you, the lights, the outlets and the chargers do not work. You learn on the job, get paid while you train, and can often run your own business.' FROM careers WHERE title = 'Electrician';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Join two pieces of metal with a bright arc and the seam holds a skyscraper or a ship. It is hands-on work with a skill you can see.' FROM careers WHERE title = 'Welder';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Everyone needs clean water and working drains, and few people can fix them. You solve a new problem at every house you visit.' FROM careers WHERE title = 'Plumber';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Logos, posters and app screens all begin as a blank canvas. You decide how the world looks and feels.' FROM careers WHERE title = 'Graphic Designer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Dream up the rules, the levels and the moment a player says wow. Games are art, math and storytelling in one job.' FROM careers WHERE title = 'Video Game Designer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Ask the question nobody else asked and tell the story that matters. You learn something new about the world every week.' FROM careers WHERE title = 'Journalist';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Behind every business is someone who knows where the money really goes. Like spotting patterns and making numbers add up?' FROM careers WHERE title = 'Accountant';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Figure out why people choose one thing over another, then build a campaign that shows it. It blends creativity with real numbers.' FROM careers WHERE title = 'Marketing Manager';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Pick an idea, build it and answer only to yourself and your customers. The risk is real, and so is the pride.' FROM careers WHERE title = 'Small Business Owner';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'One good teacher can change how a teenager sees their future. You get to share what you love every day.' FROM careers WHERE title = 'High School Teacher';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Stand beside families in the hardest moments and help them find a way forward. It takes patience, and it matters deeply.' FROM careers WHERE title = 'Social Worker';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Help students work out their next steps when they feel stuck. You are the adult who listens first.' FROM careers WHERE title = 'School Counselor';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Study the ocean''s creatures, from tiny plankton to giant whales. Your office might be a boat, a reef or a lab by the sea.' FROM careers WHERE title = 'Marine Biologist';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Test the air, water and soil to find what is hurting a place and how to fix it. Your work protects communities and wildlife.' FROM careers WHERE title = 'Environmental Scientist';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Your patients cannot tell you what hurts, so you work it out for them. Animals and their owners count on your care.' FROM careers WHERE title = 'Veterinarian';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Argue a case, protect a client and make sense of the rules everyone else finds confusing. Words are your main tool.' FROM careers WHERE title = 'Lawyer';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Run toward the danger when everyone else runs away. The job is teamwork, fitness and courage, and no two days match.' FROM careers WHERE title = 'Firefighter';
INSERT INTO explore_cards (career_id, hook) SELECT id, 'Piece together clues from a crime scene until the story makes sense. It takes patience, careful listening and sharp judgment.' FROM careers WHERE title = 'Police Detective';

INSERT INTO explore_card_blocks (career_id, block_order, block_type, url, label)
SELECT c.id, 1, b.block_type, b.url, b.label FROM content_blocks b JOIN career_pages p ON p.id = b.page_id
JOIN careers c ON c.id = p.career_id JOIN explore_cards e ON e.career_id = c.id WHERE b.block_type = 'VIDEO_EMBED';

INSERT INTO explore_card_blocks (career_id, block_order, block_type, url, label)
SELECT c.id, 2, b.block_type, b.url, b.label FROM content_blocks b JOIN career_pages p ON p.id = b.page_id
JOIN careers c ON c.id = p.career_id JOIN explore_cards e ON e.career_id = c.id WHERE b.block_type = 'EXTERNAL_LINK';
