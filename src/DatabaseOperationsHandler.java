import java.lang.classfile.CodeBuilder.CatchBuilder;
import java.sql.*;
import java.util.*;


public class DatabaseOperationsHandler
{

	final private String url = System.getenv("DB_URL");
	final private String user = System.getenv("DB_USER");
	final private String password = System.getenv("DB_PASSWORD");


	public boolean authenticate(String username,String userPassword)
	{
		String sql = "SELECT password FROM users_info WHERE username = ?";

		try(Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement pstmt = conn.prepareStatement(sql))
		{
			pstmt.setString(1, username);
			try(ResultSet rs = pstmt.executeQuery())
			{
				return rs.next();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		return false;
	}

	public void register(String username, String userPassword)
	{
		String sql = "INSERT INTO users_info (username, password) VALUES (?, ?)";

		try(Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement pstmt = conn.prepareStatement(sql))
		{
			pstmt.setString(1, username); 
			pstmt.setString(2, userPassword);

			pstmt.executeQuery();
		}catch(Exception e)
		{
			e.printStackTrace();
		}
	}

	public boolean doesRoomExists(String room)
	{
		String sql = "SELECT room_name FROM rooms WHERE room_name = ?";

		try(Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement pstmt = conn.prepareStatement(sql))
		{
			pstmt.setString(1, room);

			try(ResultSet rs = pstmt.executeQuery())
			{
				return rs.next();
			}
			
		}catch(Exception e)
		{
			e.printStackTrace();
		}
		return false;
	}

	public boolean isRegistered(String username)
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
		}catch(Exception e){
			e.printStackTrace();
		}
		return false;
	}

	public int getUserID(String username)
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
			}

		}catch(Exception e){
			e.printStackTrace();
		}
		return -1;
}

	public void saveLog(int userID, String room, String content)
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
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public List<String> getHistory(String room){
		List<String> history = new ArrayList<>();

		String sql = """
			SELECT users_info.username, messages.content
			FROM messages
			JOIN users_info ON messages.user_id = users_info.id
			JOIN rooms ON messages.room_id = rooms.id
			WHERE rooms.room_name = ?
			ORDER BY messages.id ASC
			""";

		try(Connection conn = DriverManager.getConnection(url, user, password);
				PreparedStatement pstmt = conn.prepareStatement(sql))
		{
				pstmt.setString(1, room);

		try (ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				if(history.isEmpty())
				{
					history.add("there is no previous chatting here");
				}
				String username = rs.getString("username");
				String message = rs.getString("content");

				history.add("(" + username + ") : " + message);
			}
		}
	}catch(Exception e){
		e.printStackTrace();
	}
		return history;
	}
}
