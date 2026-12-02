import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable{
	private DatabaseOperationsHandler db;
	private Socket socket;
	private Manager manager;

	private BufferedReader in;
	private PrintWriter out;


	private String room;
	private String username;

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

			out.println("enter username: ");
			username = in.readLine();

			String input;

			while((input = in.readLine()) != null){
				if(input.startsWith("JOIN "))
				{
					if(!manager.get(room)){
						manager.leave(room, this);
					}

					room = input.substring(5);

					manager.joinRoom(room, this);

					if(input.startsWith("MSG "))
					{
						if(room != null)
						{
							manager.broadcast(room,
									"[" + username + "] " + input.substring(4)
									);
						}else{
							send("join a room first...");
						}
					}
				}else if (input.equals("QUIT")) { break; }
		}
		}catch(Exception e){
			exceptionHandlingAndClosing();
		}
	}
	  public synchronized void send(String message) {
		    out.println(message);
	    }
	public void exceptionHandlingAndClosing()
	{
		try{
		socket.close();

		out.close();
		in.close();
		}catch(IOException e)
		{
			e.printStackTrace();
		}
	}
}
