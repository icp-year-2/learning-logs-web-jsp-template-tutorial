<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">

<%-- ============================================================
     TODO 5: Refactor topic-list.jsp to Use Templates
     ============================================================
     Replace the inline <head>, <header>, <nav>, and <footer>
     sections with template includes. Also add flash message display.

     1. Replace <head> (lines 52-58) with:

     <jsp:include page="/WEB-INF/templates/head.jsp">
       <jsp:param name="title" value="Learning Log | Topics" />
       <jsp:param name="cssFile" value="topic-list" />
     </jsp:include>

     2. Replace <header> (lines 63-75) with:

     <jsp:include page="/WEB-INF/templates/header.jsp" />

     3. Replace <nav> (lines 77-83) with:

     <jsp:include page="/WEB-INF/templates/nav.jsp">
       <jsp:param name="back_title" value="" />
       <jsp:param name="back_href" value="" />
       <jsp:param name="page_title" value="Topic Lists (${topics.size()})" />
       <jsp:param name="add_title" value="+New Topic" />
       <jsp:param name="add_href" value="${pageContext.request.contextPath}/topic?action=new" />
     </jsp:include>

     4. Add flash message display at the top of <main> (line 85), before
        the search div:

     <c:if test="${not empty success}">
       <p style="color: green; text-align: center; padding: 5px;">
         <c:out value="${success}" />
       </p>
     </c:if>

     5. Replace <footer> (lines 117-119) with:

     <%@ include file="/WEB-INF/templates/footer.html" %>

     NOTE: <jsp:include> is a runtime action tag (for dynamic
     templates with params). <%@ include is a compile-time
     directive (for static content like footer.html).
     ============================================================ --%>

  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Learning Log</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topic-list.css" />
  </head>

  <body>
    <div class="page">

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

      <nav class="navbar">
        <ul>
          <li></li>
          <li><p>Topic Lists (${topics.size()})</p></li>
          <li><a href="${pageContext.request.contextPath}/topic?action=new">+New Topic</a></li>
        </ul>
      </nav>

      <main class="content">
        <div class="search">
          <form action="${pageContext.request.contextPath}/topic" method="get">
            <input type="hidden" name="action" value="search" />
            <label for="search">Topic: </label>
            <input type="text" name="search" placeholder="Search..." value="<c:out value='${searchKeyword}' default='' />" />
            <button type="submit">SEARCH</button>
          </form>
        </div>
        <div class="topicContainer">
          <ul>
            <c:forEach var="topic" items="${topics}" varStatus="status">
              <li class="topicItem">
                <a class="topic" href="${pageContext.request.contextPath}/entry?topicid=${topic.id}">${status.count}. <c:out value="${topic.name}" /></a>
                <span class="date">
                  <fmt:formatDate value="${topic.createdAt}" pattern="MMM d, yyyy" />
                </span>
                <a class="edit" href="${pageContext.request.contextPath}/topic?action=edit&topicid=${topic.id}">Edit</a>
                <form action="${pageContext.request.contextPath}/topic" method="post">
                  <input type="hidden" name="action" value="delete" />
                  <input type="hidden" name="topicid" value="${topic.id}" />
                  <button class="submit" type="submit"
                    onclick="return confirm('Are you sure you want to delete?');">
                    Delete
                  </button>
                </form>
              </li>
            </c:forEach>
          </ul>
        </div>
      </main>

      <footer class="footer">
        <h3>&copy; Learning Logs</h3>
      </footer>

    </div>
  </body>
</html>
