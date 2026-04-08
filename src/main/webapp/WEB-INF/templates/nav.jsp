<%-- ============================================================
     TODO 4: Create Nav Template
     ============================================================
     Build the <nav> section as a reusable template. This file
     will be included by every page via <jsp:include>.

     It needs the JSTL core taglib for <c:if> (conditional links).
     It receives 5 parameters from the including page:
       - ${param.back_title}  — text for back link (empty = hidden)
       - ${param.back_href}   — URL for back link
       - ${param.page_title}  — centre title text
       - ${param.add_title}   — text for add link (empty = hidden)
       - ${param.add_href}    — URL for add link

     Use <c:if test="${not empty param.back_title}"> to only show
     the back link when a title is provided. Same for the add link.

     The complete code:

     <%@ taglib prefix="c" uri="jakarta.tags.core" %>
     <nav class="navbar">
       <ul>
         <li>
           <c:if test="${not empty param.back_title}">
             <a href="${param.back_href}">&lt; Back (${param.back_title})</a>
           </c:if>
         </li>
         <li><p>${param.page_title}</p></li>
         <li>
           <c:if test="${not empty param.add_title}">
             <a href="${param.add_href}">${param.add_title}</a>
           </c:if>
         </li>
       </ul>
     </nav>

     ============================================================ --%>
