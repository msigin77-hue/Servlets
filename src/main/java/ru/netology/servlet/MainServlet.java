package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;
import ru.netology.util.HttpConstants;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class MainServlet extends HttpServlet {
    private PostController controller;

    @Override
    public void init() {
        final var repository = new PostRepository();
        final var service = new PostService(repository);
        controller = new PostController(service);
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) {
        try {
            final var path = req.getRequestURI();
            final var method = req.getMethod();

            if (HttpConstants.METHOD_GET.equals(method)) {
                handleGetRequest(path, resp);
            } else if (HttpConstants.METHOD_POST.equals(method)) {
                handlePostRequest(path, req, resp);
            } else if (HttpConstants.METHOD_DELETE.equals(method)) {
                handleDeleteRequest(path, resp);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void handleGetRequest(String path, HttpServletResponse resp) throws Exception {
        if (HttpConstants.API_POSTS.equals(path)) {
            controller.all(resp);
        } else if (path.matches(HttpConstants.API_POSTS_PATTERN)) {
            final var id = extractIdFromPath(path);
            controller.getById(id, resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handlePostRequest(String path, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        if (HttpConstants.API_POSTS.equals(path)) {
            controller.save(req.getReader(), resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleDeleteRequest(String path, HttpServletResponse resp) throws Exception {
        if (path.matches(HttpConstants.API_POSTS_PATTERN)) {
            final var id = extractIdFromPath(path);
            controller.removeById(id, resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private long extractIdFromPath(String path) {
        return Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
    }
}