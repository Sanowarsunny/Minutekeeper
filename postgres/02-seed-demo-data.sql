-- =====================================================================
-- MinuteKeeper - PostgreSQL demo data (run AFTER 01-schema.sql)
-- Logins:  admin / admin123    all other users / password123    (david is a 2nd admin)
-- =====================================================================

INSERT INTO app_users (username, email, password, role, created_at, full_name) VALUES
  ('admin', 'admin@example.com', '$2a$10$3TbX8nn6.P7AooHESBNiW.o3VjDoyN9yn6FZjsswF3U9qY6BNhTWm', 'ADMIN', CURRENT_DATE, 'Administrator'),
  ('anna', 'anna@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('tom', 'tom@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('sara', 'sara@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('john', 'john@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('lisa', 'lisa@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('mike', 'mike@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('emma', 'emma@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('nina', 'nina@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('omar', 'omar@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'MEMBER', CURRENT_DATE, NULL),
  ('david', 'david@mail.com', '$2a$10$YREe3hBuv8zPAzLUxVxO9.NyU/uM0Flth9RphIb4CTa9NBGutMcBC', 'ADMIN', CURRENT_DATE, NULL);

INSERT INTO meetings (title, meeting_date, attendee_emails, notes, decisions, created_by) VALUES
  ('Anna and Tom One-on-One', CURRENT_DATE - 3, 'anna@mail.com, tom@mail.com', 'Talked about workload and the next project role.', 'Tom takes over the API part from next week.', 'anna'),
  ('Frontend Team Standup', CURRENT_DATE, 'sara@mail.com, john@mail.com, lisa@mail.com', 'Each person shared progress and blockers. Lisa needs the final icons.', 'Daily standup stays at 9:30.', 'sara'),
  ('Backend Code Review', CURRENT_DATE + 2, 'john@mail.com, mike@mail.com', 'Review of the login and role code. Check error handling.', '', 'john'),
  ('Marketing Plan Q1', CURRENT_DATE + 4, 'emma@mail.com, nina@mail.com, omar@mail.com', 'Ideas for the spring campaign. Budget and channels.', '', 'emma'),
  ('Private HR Discussion', CURRENT_DATE + 1, 'david@mail.com', 'Confidential topics. Only the admin should see this meeting.', '', 'david'),
  ('Mike Performance Review', CURRENT_DATE + 6, 'mike@mail.com', 'Yearly review. Goals, feedback and training wishes.', '', 'david'),
  ('Company All-Hands', CURRENT_DATE + 5, 'all', 'Yearly results, new goals and a question round for everybody.', '', 'david'),
  ('Holiday Schedule Announcement', CURRENT_DATE - 4, 'all', 'Office closes from 24 December to 2 January.', 'Everybody plans leave by the end of the week.', 'admin'),
  ('New Office Rules', CURRENT_DATE - 1, 'all', 'Desk sharing, quiet hours and the new meeting room booking.', 'Rules start on the first of next month.', 'david'),
  ('Training Day Spring Boot', CURRENT_DATE + 9, 'all', 'Open training for everybody who wants to learn Spring Boot.', '', 'admin');

INSERT INTO action_items (description, assignee, deadline, status, meeting_id) VALUES
  ('Prepare one-on-one notes', 'anna@mail.com', CURRENT_DATE - 1, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Anna and Tom One-on-One')),
  ('Hand over API documentation', 'tom', CURRENT_DATE + 4, 'IN_PROGRESS', (SELECT MIN(id) FROM meetings WHERE title = 'Anna and Tom One-on-One')),
  ('Fix layout bug on dashboard', 'sara@mail.com', CURRENT_DATE + 1, 'IN_PROGRESS', (SELECT MIN(id) FROM meetings WHERE title = 'Frontend Team Standup')),
  ('Deliver final icons', 'lisa@mail.com', CURRENT_DATE - 2, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Frontend Team Standup')),
  ('Update the login page text', 'john', CURRENT_DATE + 3, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Frontend Team Standup')),
  ('Review login code', 'mike@mail.com', CURRENT_DATE + 1, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Backend Code Review')),
  ('Write unit tests for roles', 'john@mail.com', CURRENT_DATE + 5, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Backend Code Review')),
  ('Draft the spring campaign', 'emma@mail.com', CURRENT_DATE + 6, 'IN_PROGRESS', (SELECT MIN(id) FROM meetings WHERE title = 'Marketing Plan Q1')),
  ('Collect competitor prices', 'nina', CURRENT_DATE - 3, 'DONE', (SELECT MIN(id) FROM meetings WHERE title = 'Marketing Plan Q1')),
  ('Book the big meeting room', 'omar@mail.com', CURRENT_DATE + 3, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Company All-Hands')),
  ('Send holiday calendar to all', 'david@mail.com', CURRENT_DATE - 2, 'DONE', (SELECT MIN(id) FROM meetings WHERE title = 'Holiday Schedule Announcement')),
  ('Print the new office rules', 'admin', CURRENT_DATE - 1, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'New Office Rules')),
  ('Prepare training slides', 'anna@mail.com', CURRENT_DATE + 7, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Training Day Spring Boot')),
  ('Set up the training laptops', 'tom@mail.com', CURRENT_DATE + 8, 'IN_PROGRESS', (SELECT MIN(id) FROM meetings WHERE title = 'Training Day Spring Boot')),
  ('Collect goals for the review', 'david', CURRENT_DATE + 5, 'TODO', (SELECT MIN(id) FROM meetings WHERE title = 'Mike Performance Review'));
