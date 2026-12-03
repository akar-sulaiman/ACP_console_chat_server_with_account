import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseOperationsHandler
{
    private final String url = System.getenv("DB_URL");
    private final String user = System.getenv("DB_USER");
    private final String password = System.getenv("DB_PASSWORD");

    public boolean authenticate(String username, String userPassword) throws SQLException
    {
        String sql = "SELECT password FROM users_info WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return userPassword.equals(rs.getString("password"));
                }
                return false;
            }
        }
    }

    public void register(String username, String userPassword) throws SQLException
    {
        String sql = "INSERT INTO users_info (username, password) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, username);
            pstmt.setString(2, userPassword);
            pstmt.executeUpdate();
        }
    }

    public boolean doesRoomExists(String room) throws SQLException
    {
        return getRoomName(room) != null;
    }

    public String getRoomName(String room) throws SQLException
    {
        String sql = "SELECT room_name FROM rooms WHERE room_name = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, room);

            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getString("room_name");
                }
                return null;
            }
        }
    }

    public boolean isRegistered(String username) throws SQLException
    {
        String sql = "SELECT id FROM users_info WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery())
            {
                return rs.next();
            }
        }
    }

    public int getUserID(String username) throws SQLException
    {
        String sql = "SELECT id FROM users_info WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt("id");
                }
                return -1;
            }
        }
    }

    public void saveLog(int userID, String room, String content) throws SQLException
    {
        String sql = """
            INSERT INTO messages (user_id, room_id, content)
            VALUES (?, (SELECT id FROM rooms WHERE room_name = ?), ?)
            """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, userID);
            pstmt.setString(2, room);
            pstmt.setString(3, content);
            pstmt.executeUpdate();
        }
    }

    public List<String> getHistory(String room) throws SQLException
    {
        List<String> history = new ArrayList<>();

        String sql = """
            SELECT users_info.username, messages.content
            FROM messages
            JOIN users_info ON messages.user_id = users_info.id
            JOIN rooms ON messages.room_id = rooms.id
            WHERE rooms.room_name = ?
            ORDER BY messages.id ASC
            """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setString(1, room);

            try (ResultSet rs = pstmt.executeQuery())
            {
                while (rs.next())
                {
                    String username = rs.getString("username");
                    String message = rs.getString("content");
                    history.add("[" + username + "] " + message);
                }
            }
        }

        return history;
    }
}

