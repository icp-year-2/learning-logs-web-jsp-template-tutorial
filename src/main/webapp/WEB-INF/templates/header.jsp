<%-- ============================================================
     TODO 3: Create Header Template
     ============================================================
     Build the <header> section as a reusable template. This file
     will be included by every page via <jsp:include>.

     It needs the JSTL core taglib for <c:out> (XSS protection).
     No parameters needed — it reads the username directly from
     the session via ${sessionScope.user.username}.

     Include:
       - Logo with link to /topic
       - "Learning Log" text
       - Username from session (use <c:out> for XSS safety)
       - Logout link with confirm dialog

     The complete code:

     <%@ taglib prefix="c" uri="jakarta.tags.core" %>
     <header class="header">
       <div class="logo">
         <a href="${pageContext.request.contextPath}/topic" style="text-decoration: none">
           <img src="${pageContext.request.contextPath}/static/images/book.png" alt="LL" />
         </a>
         <h3>Learning Log</h3>
       </div>
       <div class="usersession">
         <h3><c:out value="${sessionScope.user.username}" /></h3>
         <a href="${pageContext.request.contextPath}/logout" class="logout"
            onclick="return confirm('Are you sure you want to logout?');">Logout</a>
       </div>
     </header>

     ============================================================ --%>
