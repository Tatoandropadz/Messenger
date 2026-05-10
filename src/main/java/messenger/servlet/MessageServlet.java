package messenger.servlet;


import tools.jackson.databind.ObjectMapper;
import messenger.dao.MessageDao;
import messenger.dao.UserDao;
import messenger.dto.MessageDto;
import messenger.model.Message;
import messenger.model.User;
import messenger.validator.MessageValidator;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class MessageServlet extends HttpServlet {
    private final UserDao userDao = UserDao.getInstance();
    private final MessageDao messageDao = MessageDao.getInstance();
    private final MessageValidator validator = MessageValidator.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    // GET /message -> Read Messages
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        User user = userDao.findByUsername(username);

        if (user == null || !user.getPassword().equals(password)) {
            resp.setStatus(401); // Unauthorized
            return;
        }

        List<String> messages = messageDao.getMessagesForUser(user.getId());

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(mapper.writeValueAsString(messages));
    }

    // POST /message -> Send Message
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        MessageDto dto = mapper.readValue(req.getInputStream(), MessageDto.class);

        if (dto.username == null || dto.username.isBlank() || !validator.isValid(dto.message)) {
            resp.setStatus(422);
            return;
        }

        User recipient = userDao.findByUsername(dto.username);
        if (recipient == null) {
            resp.setStatus(404);
            return;
        }

        Message msg = new Message();
        msg.setText(dto.message);
        msg.setRecipient(recipient);
        messageDao.saveMessage(msg);

        resp.setStatus(200);
    }
}
