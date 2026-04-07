# Learning Logs — Week 8 JSP Templating Tutorial

## DRY Refactoring with JSP Templates and Flash Messages

> **In Week 7, you added session management, authentication, and ownership checks.** Every page now shows the logged-in username with a working logout link. But look at the source code — the same `<head>`, `<header>`, `<nav>`, and `<footer>` blocks are **copied identically** across every JSP file. This tutorial extracts those into reusable templates and adds flash messages for success notifications.

---

## The Problem

The app works correctly from Week 7, but the codebase has significant duplication:

| What Works (from Week 7) | What's Duplicated / Missing |
|--------------------------|----------------------------|
| Session management, auth filter, ownership checks | `<head>` block (6 lines) copied in every JSP |
| User-scoped topics and entries | `<header>` block (11 lines) copied in every JSP |
| Cookies for "remember username" | `<nav>` block (7 lines) copied in every JSP |
| XSS protection with `<c:out>` | `<footer>` block (3 lines) copied in every JSP |
| Error messages on form validation | No success feedback after add/edit/delete (redirect loses request attributes) |

**The DRY problem:** If you need to change the logo, update a CSS link, or modify the logout button, you'd have to edit **every single JSP file**. With 4 pages now (and more coming), this is error-prone and wasteful.

**The flash message problem:** After adding a topic, the user is redirected to the list page with no feedback. Did it work? They have to check manually. Error messages work (via forward), but success messages don't survive the redirect.

---

## What's Already Done

Everything from Weeks 1-7 is provided complete:

| Category | Files | Status |
|----------|-------|--------|
| Session + Auth | `SessionUtil.java`, `AuthenticationFilter.java`, `LoginServlet.java`, `LogoutServlet.java` | Provided |
| User-scoped DAOs | `TopicDao`/`Impl`, `EntryDao`/`Impl`, `UserDao`/`Impl` | Provided |
| Ownership checks | `TopicServlet` (edit/delete), `EntryServlet` (top-level) | Provided |
| All JSPs | topic-list, topic-add-edit, entry-list, entry-add-edit, login, register | Provided |
| Cookies | `CookieUtil.java`, login cookie pre-fill | Provided |
| Security | parseInt try-catch, safe link rendering, `<c:out>` XSS protection | Provided |
| All other files | Entities, CSS, SQL, images, pom.xml, web.xml, error page | Provided |

---

## What You'll Build

7 TODOs across 7 files — extracting templates, refactoring topic pages, and adding flash messages:

| # | File | What You'll Build |
|---|------|-------------------|
| 1 | `SessionUtil.java` | Add `removeAttribute()` method for flash message cleanup |
| 2 | `head.jsp` | **NEW** — `<head>` template with dynamic title and CSS via `${param}` |
| 3 | `header.jsp` | **NEW** — header template with logo, session username, logout link |
| 4 | `nav.jsp` | **NEW** — nav template with 5 params, conditional back/add links |
| 5 | `topic-list.jsp` | Replace inline head/header/nav/footer with template includes + flash message display |
| 6 | `topic-add-edit.jsp` | Replace inline head/header/nav/footer with template includes |
| 7 | `TopicServlet.java` | Add flash messages: store in session before redirect, read+clear in doGet |

> **Note:** `footer.html` is provided complete (not a TODO). It demonstrates `<%@ include` directive usage — you'll include it from the JSP pages in TODOs 5-6.

---

## Architecture

### Template Inclusion Flow

```
topic-list.jsp
├── <jsp:include page="head.jsp">         ← runtime include (dynamic)
│     <jsp:param name="title" value="Learning Log | Topics" />
│     <jsp:param name="cssFile" value="topic-list" />
│
├── <jsp:include page="header.jsp" />     ← runtime include (session data)
│
├── <jsp:include page="nav.jsp">          ← runtime include (dynamic)
│     <jsp:param name="page_title" value="Topic Lists (${topics.size()})" />
│     <jsp:param name="add_title" value="+New Topic" />
│     ...
│
├── <main> ... page content ... </main>   ← unique per page
│
└── <%@ include file="footer.html" %>     ← compile-time include (static)
```

### `<jsp:include>` vs `<%@ include` — When to Use Which

| Feature | `<jsp:include page="...">` | `<%@ include file="..." %>` |
|---------|---------------------------|----------------------------|
| **Type** | Action tag (runtime) | Directive (compile-time) |
| **When** | Every request | Once at compilation |
| **Parameters** | Yes (`<jsp:param>`) | No |
| **Dynamic content** | Yes (JSP, EL, JSTL) | Pastes raw content |
| **Best for** | Templates with variables | Static HTML fragments |
| **We use for** | `head.jsp`, `header.jsp`, `nav.jsp` | `footer.html` |

### How `<jsp:param>` Reaches the Template

```
topic-list.jsp                              head.jsp
──────────────                              ────────
<jsp:include page="head.jsp">
  <jsp:param name="title"                   ${param.title}
    value="Learning Log | Topics" />  →     → "Learning Log | Topics"
  <jsp:param name="cssFile"                 ${param.cssFile}
    value="topic-list" />             →     → "topic-list"
</jsp:include>

Result in HTML output:
  <title>Learning Log | Topics</title>
  <link rel="stylesheet" href=".../static/css/topic-list.css" />
```

### Flash Message Flow

```
1. User adds a topic (POST /topic)
2. TopicServlet.doPost()
   → SessionUtil.setAttribute(request, "success", "Topic added successfully!")
   → response.sendRedirect("/topic")

3. Browser makes NEW GET request to /topic    ← request attributes are LOST here
4. TopicServlet.doGet()
   → reads "success" from SESSION
   → sets as REQUEST attribute
   → removes from SESSION (show only once)

5. Forward to topic-list.jsp
   → <c:if test="${not empty success}"> displays the green message

6. User refreshes the page
   → "success" already removed from session → message gone
```

**Why this pattern?** `request.setAttribute()` + `response.sendRedirect()` doesn't work because redirect creates a NEW request — all request attributes are lost. Session attributes survive the redirect because they're stored server-side. We then transfer from session to request scope before forwarding to the JSP.

---

## TODO Order Explained

The TODOs follow a bottom-up approach — utility first, then templates, then JSPs, then servlet:

```
TODO 1: SessionUtil ────────── Utility (removeAttribute — needed by TODO 7)
TODO 2: head.jsp ──────────── Template (needed by TODOs 5-6)
TODO 3: header.jsp ────────── Template (needed by TODOs 5-6)
TODO 4: nav.jsp ───────────── Template (needed by TODOs 5-6)
TODO 5: topic-list.jsp ────── Use templates + flash message display
TODO 6: topic-add-edit.jsp ── Use templates
TODO 7: TopicServlet.java ─── Set + read + clear flash messages (needs TODO 1)
```

**Why this order?**
- TODO 1: `removeAttribute()` must exist before TopicServlet can use it
- TODOs 2-4: Templates must exist before JSPs can include them
- TODOs 5-6: JSPs use the templates — you can test the visual result immediately
- TODO 7: Servlet adds the flash message logic — the payoff

---

## Template Parameters Reference

### Nav Parameters Per Page

| Page | back_title | back_href | page_title | add_title | add_href |
|------|-----------|-----------|------------|-----------|----------|
| topic-list.jsp | (empty) | (empty) | Topic Lists (${topics.size()}) | +New Topic | .../topic?action=new |
| topic-add-edit.jsp | Topics | .../topic | ${empty topic ? 'Add Topic' : 'Edit Topic'} | (empty) | (empty) |
| entry-list.jsp* | Topics | .../topic | Entries List (${entries.size()}) | +New Entry | .../entry?action=new&topicid=... |
| entry-add-edit.jsp* | Entries | .../entry?topicid=... | ${empty entry ? 'Add Entry' : 'Edit Entry'} | (empty) | (empty) |

*Entry pages are workshop scope — they keep their inline layout for now.

---

## Project Structure

```
learning-logs-web-jsp-template-tutorial/
├── README.md
├── pom.xml
├── sql/
│   ├── learninglog.sql                     (schema — unchanged)
│   └── seed.sql                            (2 test users, 8 topics, 16 entries)
├── references/
│   ├── 01-jsp-directives.md               (page, include, taglib directives)
│   ├── 02-jsp-action-tags.md              (jsp:include, jsp:param, jsp:useBean)
│   ├── 03-jsp-templates.md                (DRY pattern, include comparison, param flow)
│   └── 04-flash-messages.md               (session-based success notifications)
├── src/main/
│   ├── java/com/learninglogs/
│   │   ├── controller/
│   │   │   ├── TopicServlet.java          ← TODO 7: flash messages
│   │   │   ├── EntryServlet.java          (provided — unchanged)
│   │   │   ├── LoginServlet.java          (provided — unchanged)
│   │   │   ├── RegisterServlet.java       (provided — unchanged)
│   │   │   ├── LogoutServlet.java         (provided — unchanged)
│   │   │   └── filter/
│   │   │       └── AuthenticationFilter.java (provided)
│   │   ├── entity/
│   │   │   ├── Topic.java                 (provided)
│   │   │   ├── Entry.java                 (provided)
│   │   │   └── User.java                  (provided)
│   │   ├── dao/
│   │   │   ├── TopicDao.java              (provided)
│   │   │   ├── TopicDaoImpl.java          (provided)
│   │   │   ├── EntryDao.java              (provided)
│   │   │   ├── EntryDaoImpl.java          (provided)
│   │   │   ├── UserDao.java               (provided)
│   │   │   └── UserDaoImpl.java           (provided)
│   │   └── utils/
│   │       ├── SessionUtil.java           ← TODO 1: add removeAttribute()
│   │       ├── CookieUtil.java            (provided)
│   │       ├── DatabaseConnection.java    (provided)
│   │       ├── ValidationUtil.java        (provided)
│   │       └── PasswordUtil.java          (provided)
│   └── webapp/
│       ├── error404.jsp                   (provided)
│       ├── static/
│       │   ├── css/                       (all provided — no changes)
│       │   ├── images/book.png
│       │   └── js/.gitkeep
│       └── WEB-INF/
│           ├── templates/                 ← NEW folder
│           │   ├── head.jsp               ← TODO 2: dynamic <head>
│           │   ├── header.jsp             ← TODO 3: logo + username + logout
│           │   ├── nav.jsp                ← TODO 4: conditional nav links
│           │   └── footer.html            (provided — static footer)
│           ├── views/
│           │   ├── topic-list.jsp         ← TODO 5: use templates + flash message
│           │   ├── topic-add-edit.jsp     ← TODO 6: use templates
│           │   ├── entry-list.jsp         (provided — workshop scope)
│           │   ├── entry-add-edit.jsp     (provided — workshop scope)
│           │   ├── login.jsp              (provided)
│           │   └── register.jsp           (provided)
│           └── web.xml                    (provided)
```

---

## Test Users

Same test users from Week 7:

| Username | Password | Topics | Use Case |
|----------|----------|--------|----------|
| `testuser` | `Test@123` | Python, Web Development, Data Science, Machine Learning, Cybersecurity | Main test user |
| `demouser` | `Test@123` | Java, Databases, Cloud Computing | Test isolation |

---

## Getting Started

### 1. Set Up the Database
Open phpMyAdmin (`http://localhost/phpmyadmin`) and run:
1. `sql/learninglog.sql` — creates the schema
2. `sql/seed.sql` — adds sample data (2 users + topics + entries)

### 2. Build and Run
```bash
mvn clean package cargo:run
```

### 3. Access the App
Open `http://localhost:9090/learning-logs/topic`

**Before completing the TODOs:** Topic pages display with their original inline head/header/nav/footer. No flash messages after add/edit/delete.

**After completing all TODOs:** Topic pages use shared templates (visually identical, cleaner code). Flash messages appear after add/edit/delete and disappear on refresh. Entry pages still work with their inline layout (workshop scope).

---

## Test Cases

After completing all 7 TODOs, rebuild (`mvn clean package cargo:run`) and verify:

| # | Test | Expected Result |
|---|------|-----------------|
| 1 | Visit /topic after login | Topic list loads with templated header, nav, footer — looks identical to Week 7 |
| 2 | Check page title in browser tab | Shows "Learning Log \| Topics" (not generic "Learning Log") |
| 3 | Click "+New Topic" | Add form loads with templated header, nav shows "Add Topic", back link says "Topics" |
| 4 | Click "Edit" on a topic | Edit form loads, nav shows "Edit Topic", back link goes to /topic |
| 5 | Add a new topic "Test Topic" | Redirected to topic list, green flash message "Topic added successfully!" appears |
| 6 | Refresh the topic list page | Flash message is GONE (shown only once) |
| 7 | Edit a topic name | Redirected to topic list, flash message "Topic updated successfully!" |
| 8 | Delete a topic | Redirected to topic list, flash message "Topic deleted successfully!" |
| 9 | Submit add form with empty name | Error message "Topic name cannot be empty." on add/edit page (NOT a flash message — stays on same page via forward) |
| 10 | Check header on all topic pages | Username + working Logout link on every page (from header.jsp template) |
| 11 | View page source (Ctrl+U) | No `<!-- TODO -->` comments visible (JSP comments stripped from output) |
| 12 | Entry pages still work | Entry list + add/edit pages load normally (still using old inline layout — workshop scope) |
| 13 | Login/register pages unaffected | Login and register pages load with their own layout (not templated) |
| 14 | Logout from topic page | Confirm dialog → redirected to /login, session destroyed |
| 15 | Search topics | Search still works, results show with templated layout |

---

## Troubleshooting

| Problem | Cause | Fix |
|---------|-------|-----|
| Port 9090 in use | Another app using the port | `mvn clean package cargo:run -Dcargo.servlet.port=9191` |
| Database connection error | MySQL not running | Start XAMPP MySQL |
| `NullPointerException` in TopicServlet | Session user is null | Ensure you're logged in before testing |
| Template not found | Wrong path in `<jsp:include>` | Use absolute path: `page="/WEB-INF/templates/head.jsp"` |
| `${param.title}` shows blank | Missing `<jsp:param>` in including page | Check `<jsp:param name="title" value="...">` is inside the `<jsp:include>` body |
| Flash message appears on every page load | `removeAttribute` not called | Ensure doGet reads, sets, AND removes the session attribute |
| Flash message never appears | `setAttribute` not called in doPost | Add `SessionUtil.setAttribute(request, "success", "...")` before each redirect |
| Compilation error: removeAttribute | TODO 1 not done | Add the `removeAttribute()` method to `SessionUtil.java` |
| Footer not rendering | Wrong include syntax | Use `<%@ include file="/WEB-INF/templates/footer.html" %>` (directive, not action tag) |
| Nav back link always shows | `<c:if>` missing in nav.jsp | Check `<c:if test="${not empty param.back_title}">` wraps the back link |

*Informatics College Pokhara — Java Programming By Sandesh Hamal*
