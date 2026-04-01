package service;

import dao.UserDAO;
import model.User;
import java.util.List;

public class UserService {
    private UserDAO userDAO = new UserDAO();

    public boolean registerUser(User user) {
        return userDAO.register(user);
    }

    public User loginUser(String username, String password) {
        return userDAO.login(username, password);
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public boolean updateUser(User user) {
        return userDAO.update(user);
    }

    public boolean lockUser(int userId) {
        return userDAO.lockUser(userId);
    }
    public boolean isUsernameExists(String username) {return userDAO.isUsernameExists(username);
    }
    public boolean isPhoneExists(String phone) {
        return userDAO.isPhoneExists(phone);
    }

    public boolean isPhoneExistsExceptUser(String phone, int userId) {
        return userDAO.isPhoneExistsExceptUser(phone, userId);
    }
}