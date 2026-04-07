# JSP Action Tags

## Overview

JSP action tags are XML-based tags that perform actions at **runtime** (every request). Unlike directives (compile-time), action tags execute when the page is requested.

The main action tags:

| Tag | Purpose | Used in Our Project? |
|-----|---------|---------------------|
| `<jsp:include>` | Include another page's output at runtime | Yes — templates |
| `<jsp:param>` | Pass parameters to included page | Yes — with `<jsp:include>` |
| `<jsp:forward>` | Forward request to another page | No — servlets handle forwarding |
| `<jsp:useBean>` | Create/find a JavaBean | No — legacy, we use EL |
| `<jsp:setProperty>` | Set bean properties | No — legacy, we use EL |
| `<jsp:getProperty>` | Get bean properties | No — legacy, we use EL |

---

## `<jsp:include>` — Runtime Include

Includes the **output** of another JSP at request time:

```jsp
<jsp:include page="/WEB-INF/templates/header.jsp" />
```

**How it works:**
1. The container processes the current JSP until it hits `<jsp:include>`
2. It processes the included JSP as a separate request
3. The output of the included JSP is inserted into the response
4. Processing continues with the rest of the current JSP

**Key difference from `<%@ include`:**
- `<%@ include` pastes source code at compile time (one servlet)
- `<jsp:include>` includes output at runtime (separate processing)

### With Parameters

```jsp
<jsp:include page="/WEB-INF/templates/head.jsp">
  <jsp:param name="title" value="Learning Log | Topics" />
  <jsp:param name="cssFile" value="topic-list" />
</jsp:include>
```

The included page accesses these via `${param.title}` and `${param.cssFile}`.

### Self-Closing vs Body

```jsp
<%-- No parameters — self-closing --%>
<jsp:include page="/WEB-INF/templates/header.jsp" />

<%-- With parameters — needs body --%>
<jsp:include page="/WEB-INF/templates/nav.jsp">
  <jsp:param name="page_title" value="Topic Lists" />
</jsp:include>
```

---

## `<jsp:param>` — Pass Parameters

Passes name-value pairs to `<jsp:include>` or `<jsp:forward>`:

```jsp
<jsp:param name="title" value="Learning Log | Topics" />
```

**In the included page**, access the parameter with:
```jsp
${param.title}
```

**Important:** `${param.xyz}` in the included page reads from the request parameters — `<jsp:param>` adds to the request parameter map for the duration of the include.

### EL Expressions in Values

The `value` attribute can contain EL expressions:

```jsp
<jsp:param name="page_title" value="Topic Lists (${topics.size()})" />
<jsp:param name="page_title" value="${empty topic ? 'Add Topic' : 'Edit Topic'}" />
<jsp:param name="add_href" value="${pageContext.request.contextPath}/topic?action=new" />
```

EL is evaluated in the **including page's** context, so `${topics}`, `${topic}`, and `${pageContext}` all resolve correctly.

---

## `<jsp:useBean>` — Legacy Pattern

Creates or finds a JavaBean in a specified scope:

```jsp
<jsp:useBean id="user" class="com.learninglogs.entity.User" scope="session" />
<jsp:getProperty name="user" property="username" />
```

**We don't use this.** EL does the same thing more cleanly:

```jsp
${sessionScope.user.username}
```

`<jsp:useBean>` was the standard approach before EL and JSTL existed. You may see it in older tutorials and the lecturer's slides, but modern JSP development uses EL expressions instead.

---

## Summary: What We Use

| Action Tag | Where | Why |
|-----------|-------|-----|
| `<jsp:include>` | topic-list.jsp, topic-add-edit.jsp | Include dynamic templates (head, header, nav) |
| `<jsp:param>` | Inside `<jsp:include>` | Pass page-specific values (title, CSS file, nav links) |

See `03-jsp-templates.md` for how these action tags combine with directives to create a template system.
