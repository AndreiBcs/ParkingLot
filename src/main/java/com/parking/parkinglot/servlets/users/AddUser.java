package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
@WebServlet(name = "AddUser", value = {"/AddUser", "/EditUser"})
public class AddUser extends HttpServlet {

    private static final List<String> GROUPS = Arrays.asList(
            "READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS", "INVOICING");

    @Inject
    UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/EditUser".equals(request.getServletPath())) {
            Long id = readId(request, response);
            if (id == null) {
                return;
            }
            UserDto user = usersBean.findById(id);
            if (user == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("editedUser", user);
            request.setAttribute("selectedGroups", usersBean.findGroups(user.getUsername()));
        }
        request.setAttribute("userGroups", GROUPS);
        request.getRequestDispatcher("/WEB-INF/pages/users/addUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String[] userGroups = request.getParameterValues("user_groups");
        if (userGroups == null) {
            userGroups = new String[0];
        }
        List<String> groups = Arrays.asList(userGroups);
        boolean editing = "/EditUser".equals(request.getServletPath());
        boolean emptyPassword = password == null || password.isEmpty();
        if (!new HashSet<>(GROUPS).containsAll(groups) ||
                (emptyPassword ? !editing : password.trim().isEmpty())) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if (editing) {
            Long id = readId(request, response);
            if (id == null) {
                return;
            }
            if (!usersBean.updateUser(id, username, email, password, groups)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } else {
            usersBean.createUser(username, email, password, groups);
        }
        response.sendRedirect(request.getContextPath() + "/Users");
    }

    private Long readId(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            return Long.valueOf(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }
}
