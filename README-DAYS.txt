MinuteKeeper (Spring Boot + Kotlin + Thymeleaf) - DAY 1 + 2 + 3
=======================================================

RUN (IntelliJ):
  1. Open the folder "Minutekeeper" as a Maven project (File > Open > pom.xml > Open as Project).
  2. Wait until Maven finishes downloading (bottom right progress bar).
  3. Open MinutekeeperApplication.kt and press the green Run arrow.
  4. Browser: http://localhost:8080   (you are sent to /meetings)

RUN (terminal):   ./mvnw spring-boot:run        (Windows: mvnw.cmd spring-boot:run)

WHAT CHANGED IN YOUR GENERATED PROJECT
  pom.xml  + spring-boot-starter-data-jpa   (database access; "Rest Repositories" needs it)
           + spring-boot-starter-validation (form validation)
           + h2 database                    (file database, nothing to install)
           + Kotlin "jpa" plugin            (lets Kotlin classes work as JPA entities)
  DATABASE = H2 (default). A file database - nothing to install, no password.
    It creates the folder ./data/ in your project. Data stays after restart.
    Want PostgreSQL later? Edit application-postgres.properties and run with
    --spring.profiles.active=postgres

MVC MAP
  Model       model/Meeting.kt  (table)      dto/MeetingForm.kt (form + validation)
  View        templates/meetings/*.html + templates/fragments/layout.html
  Controller  controller/MeetingController.kt, HomeController.kt
  Service     service/MeetingService.kt      (logic)
  Repository  repository/MeetingRepository.kt (database)
  Config      config/SecurityConfig.kt (temporary: everything open until Day 3)

INTERACTIVE THINGS DONE
  - Bootstrap design + Bootstrap Icons + own app icon (static/favicon.svg)
  - Live search box on the meeting list
  - Delete confirmation pop-up
  - Green success message that disappears
  - Red validation messages in the form
  (Bootstrap/Icons load from the internet (CDN) - you need internet in the browser.)

DAY 2 (NEW): ACTION ITEMS
  model/ActionItem.kt, Status.kt      table "action_items" (many tasks -> one meeting)
  dto/ActionItemForm.kt               validation of the "Add task" form
  dto/TaskUpdate.kt                   JSON sent back to JavaScript (+ TaskStats numbers)
  repository/ActionItemRepository.kt
  service/ActionItemService.kt        add, change status, delete, statistics
  controller/ActionController.kt      pages: /actions and "Add task" form
  controller/ActionAjaxController.kt  AJAX (JSON): /actions/{id}/status and /actions/{id}/delete
  templates/actions/list.html         all tasks + number cards + filter buttons
  templates/fragments/tasks.html      one task row, reused on 2 pages
  templates/meetings/detail.html      now has the task list + "Add task" pop-up
  static/js/app.js                    fetch() calls with the CSRF token, filter, live counters

  TRY IT
   1. Create a meeting, open it, press "Add task" (the "Who" box suggests the attendees).
   2. Press To do / In progress / Done on a task: the badge changes WITHOUT page reload.
   3. Set a deadline in the past: a red "Overdue" badge appears.
   4. Menu "Action items": number cards change live, filter buttons work.
   5. Delete a meeting: its tasks are deleted too.

DAY 3 (NEW): SPRING SECURITY - LOGIN, ROLES, ERROR HANDLING
  FIRST LOGIN:  username = admin   password = admin123   (created automatically on first start)

  model/AppUser.kt, Role.kt            table "app_users"; password saved as BCrypt hash
  repository/AppUserRepository.kt
  service/AppUserDetailsService.kt     Spring Security asks it: "who is this username?"
  service/UserService.kt               register, change role, delete (with rules)
  config/SecurityConfig.kt             WHO MAY OPEN WHAT + login/logout + BCrypt bean
  config/CustomAuthenticationEntryPoint.kt   ERROR 401 (not logged in)
  config/CustomAccessDeniedHandler.kt        ERROR 403 (not allowed) - page or JSON
  config/CurrentUser.kt, GlobalModelAttributes.kt   current user + isAdmin in every page
  config/DataInitializer.kt            creates the first admin
  controller/AuthController.kt         /login page, /register page + validation
  controller/AdminController.kt        /admin/users (list, make admin/member, delete)
  templates/auth/login.html, register.html, admin/users.html
  templates/error/403.html, 404.html, error.html   shown by Spring Boot automatically

  RULES
    not logged in   -> everything redirects to /login (AJAX gets 401 JSON)
    MEMBER          -> create meetings/tasks, change task status, edit OWN meetings
    ADMIN           -> + edit any meeting, delete meetings, delete tasks, manage users
    new accounts    -> always MEMBER (an admin can promote them)
    safety rules    -> cannot delete/demote yourself, always at least one admin

  TRY IT
    1. Open the site -> you land on the login page. Log in as admin / admin123.
    2. Menu "Users": you see yourself. Log out (button top right).
    3. Register a new account "anna" -> log in as anna. There is no "Users" menu.
    4. Anna creates a meeting. Anna has no Delete buttons (admin only).
    5. Type  http://localhost:8080/admin/users  as anna -> 403 page.
    6. Type  http://localhost:8080/meetings/9999  -> 404 page.
    7. Log in as admin, open "Users", press "Make admin" for anna.
    8. Old meetings (created before Day 3) have no creator: only admin can edit them.

  NOTE: data from Day 2 stays. The database gets the new table + column by itself.

DAY 3b (NEW): WHO CAN SEE A MEETING
  The "Attendee e-mails" box now decides who sees the meeting:
    - a user whose ACCOUNT e-mail is in the box (user "anna" registered with anna@mail.com)
    - everybody, if the box contains the word  all
    - the creator and every admin always see it
  Everybody else gets 404 (they cannot even tell that the meeting exists).
  This also hides the tasks of meetings you cannot see (Action items page, numbers, status buttons).

  Changed files: model/Meeting.kt, service/MeetingService.kt, service/ActionItemService.kt,
                 controller/MeetingController.kt, templates/meetings/form|list|detail.html

  TRY IT
    1. Admin: create meeting with attendee  anna@mail.com
    2. Register user "anna" with e-mail anna@mail.com -> she sees it. Another user does not.
    3. Admin: create meeting with attendee  all  -> everybody sees it (globe icon).
  Dummy SQL data uses e-mails like anna@mail.com, tom@mail.com ... register with these e-mails to see them.
  Make a dummy meeting public:  UPDATE meetings SET attendee_emails = 'all' WHERE title = 'Team Lunch Planning';

DAY 4 (NEW): DASHBOARD + REST API + API LOGIN + JSON ERRORS
  Your application.properties (H2 console, sunny/sunny, AUTO_SERVER) is kept EXACTLY as you sent it.
  pom.xml: no change needed.

  DASHBOARD  (page after login: /dashboard)
    ADMIN  : numbers + chart for ALL tasks, overdue tasks of everybody, user numbers, all meetings
    MEMBER : only his/her part -> meetings that list his/her e-mail, "all" or created by him/her,
             and only the tasks given to him/her (the "Who" box = his username or e-mail)

  REST API  -> see API-GUIDE.txt (Postman / curl examples)
    controller/api/MeetingApiController.kt, TaskApiController.kt, DashboardApiController.kt
    controller/api/ApiExceptionHandler.kt   every API error as the same JSON
    dto/ApiDtos.kt                          JSON objects (MeetingDto, TaskDto, ApiError ...)

  API LOGIN
    config/SecurityConfig.kt now has TWO chains:
      api chain (/api...) : HTTP Basic, no session, no CSRF, JSON 401/403
      web chain           : login form, session, CSRF, HTML error pages
    config/ApiAuthenticationEntryPoint.kt (401 JSON), ApiAccessDeniedHandler.kt (403 JSON), ApiJson.kt

  H2 CONSOLE  /h2-console is now allowed for ADMIN only (log in on the website first),
    CSRF is switched off for it and frames are allowed, otherwise the console would not open.

  Other changes: CurrentUserService, DashboardService, MeetingService.getEditable,
    ActionItemService.findMine/statsOf, home + login now go to /dashboard.

  TRY IT
    1. Login as admin -> Dashboard shows everything + Users card.
    2. Register "anna" with e-mail anna@mail.com -> Dashboard shows only her part.
    3. Postman: GET /api/dashboard with Basic Auth admin, then with anna -> different numbers.
    4. Anna: DELETE /api/meetings/1 -> 403 JSON.  GET /api/meetings/99 -> 404 JSON.
    5. POST /api/meetings with an empty title -> 400 JSON with fieldErrors.
    6. No Authorization header -> 401 JSON.

PLAN
  Day 5  Notifications (bell icon + scheduled reminders), "Email minutes" button
  Day 6  Dashboard, SOAP (only if your teacher needs it), tests, polish
