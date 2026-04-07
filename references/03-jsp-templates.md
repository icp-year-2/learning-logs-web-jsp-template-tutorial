# JSP Templates — DRY Refactoring with Includes

## The Problem: Duplicated Code

Before templating, every JSP page had its own copy of:
- `<head>` — meta tags, title, CSS links
- `<header>` — logo, username, logout link
- `<nav>` — back link, page title, add link
- `<footer>` — copyright

If you need to change the logo or add a new CSS file, you'd have to edit **every single page**. This violates the DRY principle (Don't Repeat Yourself).

---

## The Solution: Template Files

Extract shared sections into reusable template files in `WEB-INF/templates/`:

```
WEB-INF/templates/
├── head.jsp       ← <head> with dynamic title and CSS
├── header.jsp     ← logo + username + logout
├── nav.jsp        ← back link + page title + add link
└── footer.html    ← static copyright
```

Each page includes these templates instead of duplicating the code:

```jsp
<%-- Before: 13 lines of <head> code --%>
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Learning Log</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topic-list.css" />
</head>

<%-- After: 4 lines --%>
<jsp:include page="/WEB-INF/templates/head.jsp">
  <jsp:param name="title" value="Learning Log | Topics" />
  <jsp:param name="cssFile" value="topic-list" />
</jsp:include>
```

---

## Two Include Approaches

JSP provides two ways to include content. We use **both** in this project:

| Feature | `<%@ include file="..." %>` | `<jsp:include page="...">` |
|---------|----------------------------|---------------------------|
| **Type** | Directive (compile-time) | Action tag (runtime) |
| **When** | JSP is compiled into servlet | Every request |
| **How** | Pastes source code into page | Processes included page, inserts output |
| **Parameters** | Not supported | Supported via `<jsp:param>` |
| **Separate servlet** | No — same servlet | Yes — included page is separate |
| **Best for** | Static content (HTML) | Dynamic content (JSP with params) |
| **Our use** | `footer.html` | `head.jsp`, `header.jsp`, `nav.jsp` |

### Why Two Approaches?

- **footer.html** is pure static HTML — no parameters, no dynamic content. `<%@ include` is simpler and more efficient (no runtime overhead).
- **head.jsp, header.jsp, nav.jsp** need parameters (`title`, `cssFile`, nav links) or access session data. `<jsp:include>` supports `<jsp:param>` for passing these values.

---

## How `${param.xyz}` Works in Templates

When you write:

```jsp
<jsp:include page="/WEB-INF/templates/head.jsp">
  <jsp:param name="title" value="Learning Log | Topics" />
</jsp:include>
```

The flow is:

```
topic-list.jsp                          head.jsp
─────────────                          ────────
1. Evaluate value:                     3. ${param.title} reads
   "Learning Log | Topics"               from request params
                                          → "Learning Log | Topics"
2. Add to request params:
   param.title = "Learning Log | Topics"  4. Output:
                                          <title>Learning Log | Topics</title>
```

**Key point:** `<jsp:param>` adds temporary request parameters that exist only during the include. They don't affect the parent page's parameters.

### EL in Parameter Values

The `value` attribute is evaluated in the **including page's** context:

```jsp
<%-- topics is a request attribute set by TopicServlet --%>
<jsp:param name="page_title" value="Topic Lists (${topics.size()})" />

<%-- topic is a request attribute — empty for add, non-empty for edit --%>
<jsp:param name="page_title" value="${empty topic ? 'Add Topic' : 'Edit Topic'}" />

<%-- pageContext is always available --%>
<jsp:param name="add_href" value="${pageContext.request.contextPath}/topic?action=new" />
```

---

## Template Parameters Reference

### head.jsp

| Parameter | Purpose | Example |
|-----------|---------|---------|
| `title` | Browser tab title | `"Learning Log \| Topics"` |
| `cssFile` | Page-specific CSS filename (without .css) | `"topic-list"` |

### header.jsp

No parameters — reads `${sessionScope.user.username}` directly from the session. The session is shared across all includes.

### nav.jsp

| Parameter | Purpose | Example |
|-----------|---------|---------|
| `back_title` | Text for back link (empty = hidden) | `"Topics"` or `""` |
| `back_href` | URL for back link | `"${pageContext.request.contextPath}/topic"` |
| `page_title` | Centre title | `"Topic Lists (${topics.size()})"` |
| `add_title` | Text for add link (empty = hidden) | `"+New Topic"` or `""` |
| `add_href` | URL for add link | `"${pageContext.request.contextPath}/topic?action=new"` |

### footer.html

No parameters — static HTML included via `<%@ include`.

---

## Before and After Comparison

### Before (Week 7 — duplicated across every page)

```jsp
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Learning Log</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topic-list.css" />
</head>
...
<header class="header">
  <div class="logo">...</div>
  <div class="usersession">
    <h3><c:out value="${sessionScope.user.username}" /></h3>
    <a href="..." onclick="return confirm(...);">Logout</a>
  </div>
</header>
...
<nav class="navbar">
  <ul>
    <li></li>
    <li><p>Topic Lists (${topics.size()})</p></li>
    <li><a href="...">+New Topic</a></li>
  </ul>
</nav>
...
<footer class="footer">
  <h3>&copy; Learning Logs</h3>
</footer>
```

### After (Week 8 — template includes)

```jsp
<jsp:include page="/WEB-INF/templates/head.jsp">
  <jsp:param name="title" value="Learning Log | Topics" />
  <jsp:param name="cssFile" value="topic-list" />
</jsp:include>
...
<jsp:include page="/WEB-INF/templates/header.jsp" />
...
<jsp:include page="/WEB-INF/templates/nav.jsp">
  <jsp:param name="back_title" value="" />
  <jsp:param name="back_href" value="" />
  <jsp:param name="page_title" value="Topic Lists (${topics.size()})" />
  <jsp:param name="add_title" value="+New Topic" />
  <jsp:param name="add_href" value="${pageContext.request.contextPath}/topic?action=new" />
</jsp:include>
...
<%@ include file="/WEB-INF/templates/footer.html" %>
```

**Benefits:**
- Change the header once → all pages update
- Each page only specifies what's unique (title, CSS, nav links)
- Smaller, more readable JSP files
