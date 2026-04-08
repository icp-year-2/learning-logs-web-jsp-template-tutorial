<%-- ============================================================
     TODO 2: Create Head Template
     ============================================================
     Build the <head> section as a reusable template. This file
     will be included by every page via <jsp:include>.

     It receives two parameters from the including page:
       - ${param.title}   — the page title for the browser tab
       - ${param.cssFile}  — the page-specific CSS filename (without .css)

     No taglib directive needed — only EL expressions are used.

     The complete code:

     <head>
       <meta charset="UTF-8" />
       <meta name="viewport" content="width=device-width, initial-scale=1.0" />
       <title>${param.title}</title>
       <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css" />
       <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/${param.cssFile}.css" />
     </head>

     ============================================================ --%>
