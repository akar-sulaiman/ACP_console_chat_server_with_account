import java.sql.*;
import java.util.*;
import java.util.concurrent.ExecutionException;


public class DatabaseOperationsHandler
{

	final private String url = System.getenv("URL");
	final private String user = System.getenv("USER");
	final private String password = System.getenv("PASSWORD");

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
			exceptionHandling();
		}
	}

	public boolean doesRoomExists(String room)
	{
		String sql = "SELECT room_name FROM rooms";

		try(Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement pstmt = conn.prepareStatement(sql))
		{
			ResultSet rs = pstmt.executeQuery();
			while(rs.next())
			{
				String room_name = rs.getString("room_name");
				if(room_name.equals(room))
				{
					return true;
				}else{
					return false;
				}
			}
		}catch(Exception e)
		{
			e.printStackTrace();
		}
		return false;
	}
	public boolean isRegistered(String username)
	{
		String sql = "SELECT username FROM users_info";
		try(Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement pstmt = conn.prepareStatement(sql))
		{
			ResultSet rs = pstmt.executeQuery();
			while(rs.next())
			{
				String UserName = rs.getString("username");
				if(UserName.equals(username))
				{
					return true;
				}else{ 
					return false; 
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}

		return false;
	}

	public List<String> getHistory(String room) throws SQLException {
		List<String> history = new ArrayList<>();

		String sql = """
			SELECT users.username, messages.content
			FROM messages
			JOIN users ON messages.user_id = users.id
			WHERE messages.room = ?
			ORDER BY messages.id ASC
			""";

		try(Connection conn = DriverManager.getConnection(url, user, password);
				PreparedStatement pstmt = conn.prepareStatement(sql))
		{
				pstmt.setString(1, room);

		try (ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				if(rs == null)
				{
					history.add("there is no previous chatting here");
				}
				String username = rs.getString("username");
				String message = rs.getString("content");

				history.add("(" + username + ") : " + message);
			}
		}
	}
		return history;
	}


	public void exceptionHandling()
	{

	}
}
