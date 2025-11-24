package services;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import dao.UserDao;
import modules.User;
import utils.PasswordUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
public class UserService {
    private static final Logger logger = LogManager.getLogger(UserService.class);
    private final UserDao userDao = new UserDao();
    public UserService() {
    }
    public String handleRegistration(String json) {
        try {
            User user = parseJsonToUser(json);
            if (user.getPassword_hash() == null || user.getPassword_hash().isEmpty()) {
                return "{\"status\":\"error\",\"message\":\"Password is required\"}";
            }

            String dobStr = user.getDob();
            if (dobStr != null && !dobStr.isEmpty()) {
                try {
                    String[] parts = dobStr.split("-");
                    int year = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int day = Integer.parseInt(parts[2]);
                    LocalDate birthDate = LocalDate.of(year, month, day);
                    int age = Period.between(birthDate, LocalDate.now()).getYears();
                    user.setAge(age);
                    if (age < 18) {
                        return "{\"status\":\"error\",\"message\":\"You must be at least 18 years old to register.\"}";
                    }
                } catch (Exception e) {
                    logger.error(e);
                }
            }
            if ("MANAGER".equalsIgnoreCase(user.getRole())) {
                user.setStatus("ACTIVE");
                user.setHotel_id(0);
            }
            boolean isRegistered = userDao.registerUser(user);
            if (isRegistered) {
                return "{\"status\":\"success\",\"message\":\"Registration successful!\"}";
            } else {
                return "{\"status\":\"error\",\"message\":\"Registration failed! Email may already exist.\"}";
            }

        } catch (Exception e) {
            logger.error("Error in handleRegistration", e);
            return "{\"status\":\"error\",\"message\":\"Internal server error.\"}";
        }
    }

    public int createUserAdmin(User user) throws Exception {
        if (user.getPassword_hash() == null)
            throw new Exception("password_hash required");
        return userDao.saveUserAndGetId(user);
    }

    public boolean updateUser(User user) throws Exception {
        if (user.getUser_id() == null)
            throw new Exception("user_id is required");
        return userDao.updateUser(user);
    }

    public boolean deleteUser(int id) throws Exception {
        return userDao.deleteUser(id);
    }

    public boolean restoreUser(int id) throws Exception {
        return userDao.restoreUser(id);
    }

    public User getUserById(int id) throws Exception {
        return userDao.getUserById(id);
    }

    public List<User> getAllUsers() throws Exception {
        return userDao.getAllUsers();
    }

    public List<User> searchUsers(String keyword, int page, int pageSize) throws Exception {
        int offset = (page - 1) * pageSize;
        return userDao.searchUsers(keyword, offset, pageSize);
    }

    public User validateUser(String email, String password) throws Exception {
        User user = userDao.getUserByEmail(email);
        if (user != null && PasswordUtils.verifyPassword(password, user.getPassword_hash())) {
            return user;
        }
        return null;
    }
    
    public List<User> getManagers() throws Exception {
        return userDao.getManagers();
    }

    public boolean assignHotel(int managerId, int hotelId) throws Exception {
        return userDao.assignHotelToManager(managerId, hotelId);
    }
    public List<User> getUnassignedManagers() throws Exception {
        return userDao.getUnassignedManagers();
    }
    public String getManagerHotelName(int managerId) throws Exception {
        return userDao.getManagerHotelName(managerId);
    }


    private User parseJsonToUser(String json) {
        json = json.trim();
        if (json.startsWith("{"))
            json = json.substring(1);
        if (json.endsWith("}"))
            json = json.substring(0, json.length() - 1);

        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

        User user = new User();
        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length != 2)
                continue;
            String key = kv[0].trim().replace("\"", "");
            String value = kv[1].trim().replace("\"", "");

            switch (key) {
                case "full_name":
                    user.setFull_name(value);
                    break;
                case "email":
                    user.setEmail(value);
                    break;
                case "password":
                    user.setPassword_hash(PasswordUtils.hashPassword(value));
                    break;
                case "gender":
                    user.setGender(value);
                    break;
                case "govt_id_type":
                    user.setGovt_id_type(value);
                    break;
                case "govt_id_proof":
                case "govt_id_number":
                    user.setGovt_id_number(value);
                    break;
                case "date_of_birth":
                case "dob":
                    user.setDob(value);
                    break;
                case "role":
                    user.setRole(value);
                    break;
                case "phone_num":
                    user.setPhone_num(value);
                    break;
                case "address":
                    user.setAddress(value);
                    break;
                case "qualification":
                    user.setQualification(value);
                    break;
                case "experience":
                    try {
                        user.setExperience(Integer.parseInt(value));
                    } catch (Exception ignored) {
                    }
                    break;
                case "hotel_id":
                    try {
                        user.setHotel_id(Integer.parseInt(value));
                    } catch (Exception ignored) {
                    }
                    break;
            }
        }
        return user;
    }
}
