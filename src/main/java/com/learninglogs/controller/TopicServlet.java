package com.learninglogs.controller;

import com.learninglogs.dao.TopicDao;
import com.learninglogs.dao.TopicDaoImpl;
import com.learninglogs.entity.Topic;
import com.learninglogs.entity.User;
import com.learninglogs.utils.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;

/**
 * TopicServlet — handles all topic-related HTTP requests.
 *
 * URL: /topic
 *
 * GET actions:
 *   (default)      -> list user's topics -> topic-list.jsp
 *   ?action=new    -> show add form      -> topic-add-edit.jsp
 *   ?action=edit   -> show edit form     -> topic-add-edit.jsp (pre-filled)
 *   ?action=search -> search user's topics -> topic-list.jsp (filtered)
 *
 * POST actions:
 *   action=add     -> insert new topic  -> redirect to /topic
 *   action=edit    -> update topic      -> redirect to /topic
 *   action=delete  -> delete topic      -> redirect to /topic
 *
 * Complete from Week 7 — uses session userId for all operations,
 * ownership checks on edit/delete.
 */
@WebServlet("/topic")
public class TopicServlet extends HttpServlet {

    private final TopicDao topicDao = new TopicDaoImpl();

    // ============================================================
    // TODO 7: Add Flash Messages
    // ============================================================
    // Flash messages display a one-time success notification after
    // a redirect. Two parts:
    //
    // PART A — Read + clear flash message in doGet:
    //   After the User user = ... line, add:
    //
    //   String success = (String) SessionUtil.getAttribute(request, "success");
    //   if (success != null) {
    //       request.setAttribute("success", success);
    //       SessionUtil.removeAttribute(request, "success");
    //   }
    //
    //   This reads the flash message from the SESSION (set by doPost),
    //   transfers it to REQUEST scope (for the JSP), then removes it
    //   from the SESSION so it only displays once.
    //
    // PART B — Set flash message before each redirect in doPost:
    //   Before the redirect after successful add:
    //     SessionUtil.setAttribute(request, "success", "Topic added successfully!");
    //
    //   Before the redirect after successful edit:
    //     SessionUtil.setAttribute(request, "success", "Topic updated successfully!");
    //
    //   Before the redirect after successful delete:
    //     SessionUtil.setAttribute(request, "success", "Topic deleted successfully!");
    //
    //   Do NOT set flash messages on validation errors — those use
    //   request.setAttribute("error", ...) + forward (same request).
    // ============================================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        User user = (User) SessionUtil.getAttribute(request, "user");

        if (action == null) {
            ArrayList<Topic> topics = topicDao.fetchAllTopicsByUserId(user.getId());
            request.setAttribute("topics", topics);
            request.getRequestDispatcher("/WEB-INF/views/topic-list.jsp")
                   .forward(request, response);
        }
        else if ("new".equals(action)) {
            request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
                   .forward(request, response);
        }
        else if ("edit".equals(action)) {
            int topicId;
            try {
                topicId = Integer.parseInt(request.getParameter("topicid"));
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            // Ownership check — prevent editing another user's topic via URL manipulation
            if (!topicDao.checkUserForTopic(user.getId(), topicId)) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            Topic topic = topicDao.findTopicById(topicId);
            request.setAttribute("topic", topic);
            request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
                   .forward(request, response);
        }
        else if ("search".equals(action)) {
            String keyword = request.getParameter("search");
            ArrayList<Topic> topics;
            if (keyword == null || keyword.trim().isEmpty()) {
                topics = topicDao.fetchAllTopicsByUserId(user.getId());
            } else {
                topics = topicDao.searchTopicsByUserId(user.getId(), keyword.trim());
            }
            request.setAttribute("topics", topics);
            request.setAttribute("searchKeyword", keyword);
            request.getRequestDispatcher("/WEB-INF/views/topic-list.jsp")
                   .forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            String topicName = request.getParameter("topic");

            if (topicName == null || topicName.trim().isEmpty()) {
                request.setAttribute("error", "Topic name cannot be empty.");
                request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
                       .forward(request, response);
                return;
            }

            Topic newTopic = new Topic(topicName.trim());
            User user = (User) SessionUtil.getAttribute(request, "user");
            newTopic.setUserId(user.getId());
            boolean success = topicDao.insertTopic(newTopic);

            if (!success) {
                request.setAttribute("error", "Topic already exists.");
                request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
                       .forward(request, response);
                return;
            }

            response.sendRedirect(request.getContextPath() + "/topic");
        }
        else if ("edit".equals(action)) {
            int topicId;
            try {
                topicId = Integer.parseInt(request.getParameter("topicid"));
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            User user = (User) SessionUtil.getAttribute(request, "user");
            // Ownership check — prevent editing another user's topic via URL manipulation
            if (!topicDao.checkUserForTopic(user.getId(), topicId)) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            String topicName = request.getParameter("topic");

            if (topicName == null || topicName.trim().isEmpty()) {
                request.setAttribute("error", "Topic name cannot be empty.");
                Topic topic = topicDao.findTopicById(topicId);
                request.setAttribute("topic", topic);
                request.getRequestDispatcher("/WEB-INF/views/topic-add-edit.jsp")
                       .forward(request, response);
                return;
            }

            Topic topic = new Topic(topicName.trim());
            topic.setId(topicId);
            topicDao.updateTopic(topic);
            response.sendRedirect(request.getContextPath() + "/topic");
        }
        else if ("delete".equals(action)) {
            int topicId;
            try {
                topicId = Integer.parseInt(request.getParameter("topicid"));
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            User user = (User) SessionUtil.getAttribute(request, "user");
            // Ownership check — prevent deleting another user's topic via URL manipulation
            if (!topicDao.checkUserForTopic(user.getId(), topicId)) {
                response.sendRedirect(request.getContextPath() + "/topic");
                return;
            }
            topicDao.deleteTopic(topicId);
            response.sendRedirect(request.getContextPath() + "/topic");
        }
    }
}
