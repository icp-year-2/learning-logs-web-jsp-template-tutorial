# JSP Directives

## Overview

JSP directives give instructions to the JSP container about how to process the page. They don't produce output — they configure the page at translation time (when the JSP is compiled into a servlet).

There are three types:
1. **Page directive** — `<%@ page ... %>`
2. **Include directive** — `<%@ include file="..." %>`
3. **Taglib directive** — `<%@ taglib ... %>`

---

## 1. Page Directive

Configures the JSP page itself. You've been using this since Week 4:

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
```

Common attributes:

| Attribute | Purpose | Example |
|-----------|---------|---------|
| `contentType` | MIME type + encoding | `text/html;charset=UTF-8` |
| `language` | Scripting language | `java` |
| `import` | Java imports (like import in .java) | `java.util.ArrayList` |
| `errorPage` | Redirect to error page on exception | `errorPage="/error.jsp"` |
| `isErrorPage` | Marks this page as an error handler | `isErrorPage="true"` |

**Note:** You rarely need `import` because EL and JSTL handle most logic without Java code in JSPs.

---

## 2. Include Directive (Compile-Time Include)

Pastes the content of another file into the JSP **at compile time**:

```jsp
<%@ include file="/WEB-INF/templates/footer.html" %>
```

**How it works:**
- The container reads `footer.html` and inserts its content directly into the JSP source
- This happens **once** — when the JSP is first compiled into a servlet
- The included file becomes part of the same servlet class
- Changes to the included file may require recompilation of the JSP

**Best for:** Static content that doesn't change between requests — like a footer.

**In our project:** We use `<%@ include` for `footer.html` because it's pure static HTML with no dynamic content.

### Syntax Details

```jsp
<%@ include file="relative/path" %>
```

- Path can be **page-relative** (`file="footer.html"`) or **context-relative** (`file="/WEB-INF/templates/footer.html"`)
- The file can be HTML, JSP, or any text file
- The included content shares the same page scope as the including JSP

---

## 3. Taglib Directive

Declares a tag library for use in the JSP. You've been using this since Week 4:

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
```

| Prefix | Library | Common Tags |
|--------|---------|-------------|
| `c` | Core | `c:forEach`, `c:if`, `c:choose`, `c:out`, `c:set` |
| `fmt` | Formatting | `fmt:formatDate`, `fmt:parseDate` |
| `fn` | Functions | `fn:startsWith`, `fn:escapeXml`, `fn:length` |

**Important:** We use `jakarta.tags.core` (Jakarta EE / JSTL 3.0), not the old `http://java.sun.com/jsp/jstl/core` (Java EE / JSTL 1.2).

---

## Directives vs Action Tags

| Feature | Directive (`<%@ ... %>`) | Action Tag (`<jsp:... >`) |
|---------|--------------------------|---------------------------|
| When processed | Compile time (translation) | Runtime (every request) |
| Output | None (configuration only) | May produce output |
| Include behaviour | Pastes file content | Includes page output |
| Parameters | Not supported | Supported (`<jsp:param>`) |

See `02-jsp-action-tags.md` for action tag details and `03-jsp-templates.md` for a comparison of both include approaches.
