import java.io.*;
import java.net.Socket;
import java.util.*;

public class ClientHandler implements Runnable{
	private DatabaseOperationsHandler db;
	private Socket socket;
	private Manager manager;

	private BufferedReader in;
	private PrintWriter out;


	private String room;
	private String username;
	private int userID;

	public ClientHandler(Socket socket, Manager manager, DatabaseOperationsHandler db)
	{
		this.socket = socket;
		this.manager = manager;
		this.db = db;
	}

	@Override
	public void run()
	{
		try{
			in = new BufferedReader(
					new InputStreamReader(socket.getInputStream()));
			out = new PrintWriter(
					socket.getOutputStream(), true);

			send("enter username: ");
			username = in.readLine();

			if(!db.isRegistered(username))
			{
				send("enter a password");
				String password = in.readLine();

				db.register(username, password);
				send(username + " you are registered now");
			}else{
				int attempts = 0;
				String password;
				send("enter your password: ");

				while(attempts < 5)
				{
					password = in.readLine();

					if(db.authenticate(password))
					{
						send("Welcome in: [" + username + "]");
						break;
					}else{
						send("wrong password try again (attempts left: " + attempts + ")");
						attempts++;
					}
				}
			}
			userID = db.getUserID(username);

			send("To join a room type: JOIN [name of the room]");
			send("To send a message type: MSG [the massage you want to send]");
			send("To view the previous messages type: HISTORY");
			send("To get out of chat type: QUIT");

			String input;
			while((input = in.readLine()) != null){
				
				String newRoom = input.substring(5).trim();

				if(input.startsWith("JOIN "))
				{
					if(db.doesRoomExists(newRoom)){
						if(room != null){
							manager.leave(room, this);
						}
					}

					room = newRoom;
					manager.joinRoom(room, this);
				}

				else if(input.startsWith("MSG "))
					{
						if(room != null)
						{
							manager.broadcast(room,
									"[" + username + "] " + input.substring(4)
									);
							db.saveLog(userID, room, input.substring(4));
						}else{
							send("join a room first...");
						}
					}
				else if(input.startsWith("HISTORY"))
				{
					if(room != null && db.doesRoomExists(room))
					{
						for(String str : db.getHistory(room))
						{
							send(str);
						}
					}else{
						send("join a room first...");
					}
				}else if (input.equals("QUIT")) { break; }
			}
		}catch(Exception e){
			exceptionHandlingAndClosing();
		}
	}finally
	{
		if (room != null)
		{
			manager.leave(room, this);
		}

		exceptionHandlingAndClosing();
	}

	public synchronized void send(String message)
	{
		    out.println(message);
	}
	public void exceptionHandlingAndClosing()
	{
		try{
			socket.close();

		}catch(IOException e){
			e.printStackTrace();
		}
	}
}
