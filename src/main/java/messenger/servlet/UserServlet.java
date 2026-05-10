package messenger.servlet;

import tools.jackson.databind.ObjectMapper;
import messenger.dao.UserDao;
import messenger.dto.AuthDto;
import messenger.model.User;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class UserServlet extends HttpServlet {
    private final UserDao userDao = UserDao.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        AuthDto dto = mapper.readValue(req.getInputStream(), AuthDto.class);

        if (dto.username == null || dto.username.isBlank() || dto.password == null || dto.password.isBlank()) {
            resp.setStatus(422); // Unprocessable Entity
            return;
        }

        User user = new User();
        user.setUsername(dto.username);
        user.setPassword(dto.password);

        boolean saved = userDao.saveUser(user);
        if (saved) {
            resp.setStatus(201); // Created
        } else {
            resp.setStatus(409); // Conflict (Username exists)
        }
    }
}
