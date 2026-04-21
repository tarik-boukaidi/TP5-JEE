package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.*;

import models.User;
import services.UserMetier;
import services.UserMetierImpl;

public class UserController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserMetier userMetier = new UserMetierImpl();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) action = "login";

        switch (action) {

            case "login":
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                break;

            case "register":
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                break;

            case "logout":
                HttpSession session = request.getSession();
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login?action=login");
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "login";
        }

        switch (action) {

            // 🔐 LOGIN
            case "login":

                String username = request.getParameter("username");
                String password = request.getParameter("password");

                if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {

                    request.setAttribute("error", "Username et password sont obligatoires");
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    return;
                }

                User user = userMetier.authenticate(username, password);

                if (user == null) {
                    request.setAttribute("error", "Identifiants invalides");
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    return;
                }

                HttpSession session = request.getSession();
                session.setAttribute("userId", user.getId());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", user.getRole());

                response.sendRedirect(request.getContextPath() + "/produit?action=list");
                break;


            // 📝 REGISTER
            case "register":

                String email = request.getParameter("email");

                username = request.getParameter("username");
                password = request.getParameter("password");

                if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty() ||
                    email == null || email.trim().isEmpty()) {

                    request.setAttribute("error", "Tous les champs sont obligatoires");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                    return;
                }

                if (userMetier.usernameExists(username)) {
                    request.setAttribute("error", "Cet utilisateur existe déjà");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                    return;
                }

                if (userMetier.emailExists(email)) {
                    request.setAttribute("error", "Cet email est déjà utilisé");
                    request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                    return;
                }

                User newUser = new User(username, password, email, "USER");
                userMetier.register(newUser);

                request.setAttribute("success", "Inscription réussie! Vous pouvez maintenant vous connecter");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                break;
        }
    }
}
