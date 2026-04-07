# Flash Messages — Session-Based Success Notifications

## The Problem: Request Attributes Don't Survive Redirects

In Week 4, you learned about **forward** vs **redirect** (see `07-forward-redirect-include.md` from that week). The key difference:

| | Forward | Redirect |
|---|---------|----------|
| **HTTP requests** | 1 (same request) | 2 (new request) |
| **URL changes** | No | Yes |
| **Request attributes** | Preserved | Lost |
| **Use case** | Show form with errors | After successful CRUD |

After a successful add/edit/delete, we **redirect** to the list page (PRG pattern — Post-Redirect-Get). This prevents form resubmission on browser refresh.

But there's a problem:

```java
// This DOESN'T work after redirect:
request.setAttribute("success", "Topic added successfully!");
response.sendRedirect(request.getContextPath() + "/topic");
// The redirect creates a NEW request — the "success" attribute is GONE
```

---

## The Solution: Flash Messages

Use the **session** as a bridge between the two requests:

```
Request 1 (POST)                    Request 2 (GET — after redirect)
────────────────                    ────────────────────────────────
1. Process form data                4. Read "success" from SESSION
2. Store "success" in SESSION       5. Set as REQUEST attribute
3. Redirect to /topic               6. Remove from SESSION
                                    7. Forward to JSP
                                    8. JSP displays message
                                    9. Next refresh — message gone
```

### Why This Works

- **Session attributes** live on the server, tied to the user's session (via JSESSIONID cookie)
- They survive across multiple requests — unlike request attributes
- By removing the attribute after reading it, the message only displays **once**

---

## Implementation

### Step 1: Store in Session (doPost — before redirect)

```java
// After successful add
SessionUtil.setAttribute(request, "success", "Topic added successfully!");
response.sendRedirect(request.getContextPath() + "/topic");
```

### Step 2: Read, Set, Remove (doGet — before forwarding)

```java
// At the top of doGet
String success = (String) SessionUtil.getAttribute(request, "success");
if (success != null) {
    request.setAttribute("success", success);
    SessionUtil.removeAttribute(request, "success");
}
```

### Step 3: Display in JSP

```jsp
<c:if test="${not empty success}">
  <p style="color: green; text-align: center; padding: 5px;">
    <c:out value="${success}" />
  </p>
</c:if>
```

---

## Why Three Steps?

You might wonder: why not read `${sessionScope.success}` directly in the JSP?

```jsp
<%-- This would work, BUT the message would persist until session expires --%>
<c:if test="${not empty sessionScope.success}">
  <c:out value="${sessionScope.success}" />
</c:if>
```

The problem is **cleanup**. If you read from session scope in the JSP, you'd need to remove it in the JSP too — mixing controller logic into the view. Our three-step approach keeps the logic in the servlet:

1. **doPost** stores it (before redirect)
2. **doGet** reads it, transfers to request scope, removes from session
3. **JSP** displays from request scope (clean separation)

---

## SessionUtil.removeAttribute()

This is the new method added in Week 8:

```java
public static void removeAttribute(HttpServletRequest request, String key) {
    HttpSession session = request.getSession(false);
    if (session != null) {
        session.removeAttribute(key);
    }
}
```

Same safety pattern as `getAttribute()` — `getSession(false)` never creates a new session. If there's no session, there's nothing to remove.

---

## Error Messages vs Flash Messages

These are two different patterns used for different situations:

| | Error Messages | Flash Messages |
|---|---------------|----------------|
| **When** | Validation fails | CRUD succeeds |
| **How** | `request.setAttribute` + `forward` | `session.setAttribute` + `redirect` |
| **Survives redirect?** | N/A (uses forward) | Yes (that's the point) |
| **Displayed on** | Same page (form) | List page (after redirect) |
| **Cleanup** | Automatic (request ends) | Manual (`removeAttribute`) |

```java
// Error: stay on form page (forward — same request)
request.setAttribute("error", "Topic name cannot be empty.");
request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
       .forward(request, response);

// Success: go to list page (redirect — new request)
SessionUtil.setAttribute(request, "success", "Topic added successfully!");
response.sendRedirect(request.getContextPath() + "/topic");
```

---

## Testing Flash Messages

1. Add a new topic — you should see "Topic added successfully!" in green
2. **Refresh the page** — the message should be **gone** (shown only once)
3. Edit a topic — "Topic updated successfully!"
4. Delete a topic — "Topic deleted successfully!"
5. Submit an empty topic name — error message appears on the form (NOT a flash message)
