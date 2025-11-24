package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import config.DBConnection;
import modules.User;
import utils.PasswordUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class UserDao {
    private static final Logger logger = LogManager.getLogger(UserDao.class);

    public UserDao() {
    }
    public boolean registerUser(User u){
        String query = "INSERT INTO [hbs].[M_D_USERS] (full_name,email,password_hash,gender,govt_id_type,govt_id_number,role,dob,age,address,hotel_id,status,phone_num,qualification,year_of_experience,created_at) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,GETDATE())";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, u.getFull_name());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword_hash());
            ps.setString(4, u.getGender());
            ps.setString(5, u.getGovt_id_type());
            ps.setString(6, u.getGovt_id_number());
            ps.setString(7, u.getRole());
            ps.setString(8, u.getDob());
            ps.setObject(9, u.getAge() == null ? null : u.getAge(), Types.INTEGER);
            ps.setString(10, u.getAddress());
            if (u.getHotel_id() == null || u.getHotel_id() == 0)
                ps.setNull(11, Types.INTEGER);
            else
                ps.setInt(11, u.getHotel_id());
            ps.setString(12, u.getStatus());
            ps.setString(13, u.getPhone_num());
            ps.setString(14, u.getQualification());
            ps.setObject(15, u.getExperience() == null ? null : u.getExperience(), Types.INTEGER);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            logger.error("Error in registerUser", e);
            return false;
        }
    }

    public int saveUserAndGetId(User u) {
        String query = "INSERT INTO [hbs].[M_D_USERS] (full_name,email,password_hash,gender,govt_id_type,govt_id_number,role,dob,age,address,hotel_id,status,phone_num,qualification,year_of_experience,created_at) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,GETDATE())";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getFull_name());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword_hash());
            ps.setString(4, u.getGender());
            ps.setString(5, u.getGovt_id_type());
            ps.setString(6, u.getGovt_id_number());
            ps.setString(7, u.getRole());
            ps.setString(8, u.getDob());
            ps.setObject(9, u.getAge() == null ? null : u.getAge(), Types.INTEGER);
            ps.setString(10, u.getAddress());
            if (u.getHotel_id() == null || u.getHotel_id() == 0)
                ps.setNull(11, Types.INTEGER);
            else
                ps.setInt(11, u.getHotel_id());
            ps.setString(12, u.getStatus());
            ps.setString(13, u.getPhone_num());
            ps.setString(14, u.getQualification());
            ps.setObject(15, u.getExperience() == null ? null : u.getExperience(), Types.INTEGER);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next())
                    return rs.getInt(1);
            }
            return -1;

        } catch (Exception e) {
            logger.error("Error in saveUserAndGetId", e);
            return -1;
        }
    }

    public String checkUser(String email, String password) {
        String role = null;

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT password_hash, role FROM [hbs].[M_D_USERS] WHERE email=? AND is_deleted = 0")) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (PasswordUtils.verifyPassword(password, storedHash)) {
                    role = rs.getString("role");
                }
            }

        } catch (Exception e) {
            logger.error("Error in checkUser", e);
        }

        return role; 
    }

    public User getUserByEmail(String email) throws Exception {
        String sql = "SELECT user_id, email, password_hash, role FROM [hbs].[M_D_USERS] WITH(NOLOCK) WHERE email=? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUser_id(rs.getInt("user_id"));
                user.setEmail(rs.getString("email"));
                user.setPassword_hash(rs.getString("password_hash"));
                user.setRole(rs.getString("role"));
                return user;
            }
        }
        return null;
    }
    public User getUserById(int id) {
        String sql = "SELECT * FROM [hbs].[M_D_USERS] WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapResultSetToUser(rs);
        } catch (Exception e) {
            logger.error("Error in getUserById", e);
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM [hbs].[M_D_USERS] ORDER BY user_id DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next())
                list.add(mapResultSetToUser(rs));
        } catch (Exception e) {
            logger.error("Error in getAllUsers", e);
        }
        return list;
    }

    public List<User> searchUsers(String keyword, int offset, int limit) {
        List<User> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        sb.append(
                "SELECT * FROM [hbs].[M_D_USERS] WHERE is_deleted = 0 AND (full_name LIKE ? OR email LIKE ? OR phone_num LIKE ?)");
        sb.append(" ORDER BY user_id DESC");
        if (limit > 0) {
            sb.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        }
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sb.toString())) {

            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (limit > 0) {
                ps.setInt(4, offset);
                ps.setInt(5, limit);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapResultSetToUser(rs));
        } catch (Exception e) {
            logger.error("Error in searchUsers", e);
        }
        return list;
    }

    public boolean updateUser(User u) {
        String sql = "UPDATE [hbs].[M_D_USERS] SET full_name=?, gender=?, govt_id_type=?, govt_id_number=?, role=?, dob=?, age=?, address=?, hotel_id=?, status=?, phone_num=?, qualification=?, year_of_experience=?, updated_at=GETDATE() WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, u.getFull_name());
            ps.setString(2, u.getGender());
            ps.setString(3, u.getGovt_id_type());
            ps.setString(4, u.getGovt_id_number());
            ps.setString(5, u.getRole());
            ps.setString(6, u.getDob());
            ps.setObject(7, u.getAge() == null ? null : u.getAge(), Types.INTEGER);
            ps.setString(8, u.getAddress());
            if (u.getHotel_id() == null || u.getHotel_id() == 0)
                ps.setNull(9, Types.INTEGER);
            else
                ps.setInt(9, u.getHotel_id());
            ps.setString(10, u.getStatus());
            ps.setString(11, u.getPhone_num());
            ps.setString(12, u.getQualification());
            ps.setObject(13, u.getExperience() == null ? null : u.getExperience(), Types.INTEGER);
            ps.setInt(14, u.getUser_id());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            logger.error("Error in updateUser", e);
            return false;
        }
    }

    public boolean deleteUser(int id) {
        String sql = "UPDATE [hbs].[M_D_USERS] SET is_deleted = 1, updated_at = GETDATE() WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            logger.error("Error in deleteUser", e);
            return false;
        }
    }

    public boolean restoreUser(int id) {
        String sql = "UPDATE [hbs].[M_D_USERS] SET is_deleted = 0, updated_at = GETDATE() WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            logger.error("Error in restoreUser", e);
            return false;
        }
    }

    private User mapResultSetToUser(ResultSet rs) {
        try {
            User u = new User();
            u.setUser_id(getIntSafe(rs, "user_id"));
            u.setFull_name(rs.getString("full_name"));
            u.setEmail(rs.getString("email"));
            u.setPassword_hash(rs.getString("password_hash"));
            u.setGender(rs.getString("gender"));
            u.setGovt_id_type(rs.getString("govt_id_type"));
            u.setGovt_id_number(rs.getString("govt_id_number"));
            u.setRole(rs.getString("role"));
            u.setDob(rs.getString("dob"));
            u.setAge(getIntSafe(rs, "age"));
            u.setAddress(rs.getString("address"));
            u.setHotel_id(getIntSafe(rs, "hotel_id"));
            u.setStatus(rs.getString("status"));
            u.setPhone_num(rs.getString("phone_num"));
            u.setQualification(rs.getString("qualification"));
            u.setExperience(getIntSafe(rs, "year_of_experience"));
            u.setIs_deleted(rs.getBoolean("is_deleted"));
            u.setCreated_at(rs.getTimestamp("created_at"));
            u.setUpdated_at(rs.getTimestamp("updated_at"));
            return u;
        } catch (Exception e) {
            logger.error("Error mapping User", e);
            return null;
        }
    }

    private Integer getIntSafe(ResultSet rs, String col) {
        try {
            int v = rs.getInt(col);
            if (rs.wasNull())
                return null;
            return v;
        } catch (Exception e) {
            return null;
        }
    }
  
    private User mapUser(ResultSet rs) throws Exception {
        User u = new User();
        u.setUser_id(rs.getInt("user_id"));
        u.setFull_name(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPassword_hash(rs.getString("password_hash"));
        u.setGender(rs.getString("gender"));
        u.setGovt_id_type(rs.getString("govt_id_type"));
        u.setGovt_id_number(rs.getString("govt_id_number"));
        u.setRole(rs.getString("role"));
        java.sql.Date dob = rs.getDate("dob");
        u.setDob(dob != null ? dob.toString() : null);
        u.setAge((Integer) rs.getObject("age")); 
        u.setAddress(rs.getString("address"));
        u.setHotel_id((Integer) rs.getObject("hotel_id")); 
        u.setStatus(rs.getString("status"));
        u.setPhone_num(rs.getString("phone_num"));
        u.setQualification(rs.getString("qualification"));
        u.setExperience((Integer) rs.getObject("year_of_experience")); 
        u.setIs_deleted(rs.getBoolean("is_deleted"));
        u.setCreated_at(rs.getTimestamp("created_at"));
        u.setUpdated_at(rs.getTimestamp("updated_at"));
        return u;
    }
    public List<User> getManagers() throws Exception {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM hbs.M_D_USERS WHERE UPPER(role)='MANAGER' AND is_deleted=0 ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapUser(rs));
        }
        return list;
    }

    public boolean assignHotelToManager(int managerId, int hotelId) throws Exception {
        String sql = "UPDATE hbs.M_D_USERS SET hotel_id=?, updated_at=GETDATE() " +
                     "WHERE user_id=? AND UPPER(role)='MANAGER' AND is_deleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setInt(2, managerId);
            return ps.executeUpdate() > 0;
        }
    }
    public List<User> getUnassignedManagers() throws Exception {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM hbs.M_D_USERS WHERE UPPER(role)='MANAGER' AND is_deleted = 0 AND (hotel_id IS NULL OR hotel_id = 0) ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapUser(rs));
        }
        return list;
    }
    public String getManagerHotelName(int managerId) throws Exception {
        String sql = "SELECT h.hotel_name FROM hbs.M_D_USERS u INNER JOIN hbs.M_D_HOTELS h ON u.hotel_id = h.hotel_id WHERE u.user_id=? AND u.is_deleted=0";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, managerId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) return rs.getString(1);
        }
        return null;
    }


}
