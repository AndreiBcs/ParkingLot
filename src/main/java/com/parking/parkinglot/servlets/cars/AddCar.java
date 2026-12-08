package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.CarsBean;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
@WebServlet(name = "AddCar", value = "/AddCar")
public class AddCar extends HttpServlet {

    @Inject
    UsersBean usersBean;

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws
            ServletException, IOException {
        List<UserDto> users = usersBean.findAllUsers();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/WEB-INF/pages/cars/addCar.jsp").forward(req,resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        String licensePlate = req.getParameter("license_plate");
        String parkingSpot = req.getParameter("parking_spot");
        String ownerId = req.getParameter("owner_id");

        if (licensePlate == null || licensePlate.isBlank()
                || parkingSpot == null || parkingSpot.isBlank()
                || ownerId == null || ownerId.isBlank()) {

            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "All fields are required."
            );
            return;
        }

        Long userId;

        try {
            userId = Long.parseLong(ownerId);
        } catch (NumberFormatException e) {
            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid owner ID."
            );
            return;
        }

        carsBean.createCar(licensePlate, parkingSpot, userId);

        resp.sendRedirect(req.getContextPath() + "/Cars");
    }
}
