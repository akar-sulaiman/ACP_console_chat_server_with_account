import java.util.*;
import java.io.*;
import java.net.*;

public class Server{

	private ServerSocket ss;
	private Manager manager = new Manager();
	private DatabaseOperationsHandler db = new DatabaseOperationsHandler();
	public Server(ServerSocket ss)
	{
		this.ss = ss;
	}

	public void server_start()
	{
		try
		{
			while(!ss.isClosed())
			{
				Socket socket = ss.accept();
				System.out.println("A new Client has connected...");
				ClientHandler clienthandler = new ClientHandler(socket, manager, db);

				Thread thread = new Thread(clienthandler);
				thread.start();
			}
		}catch(Exception e)
		{
			System.out.println("erorr occured: " + e);
		}
	}
	public void catched_exception()
	{
		try
		{
			if(ss != null)
			{
				ss.close();
			}
		}catch(IOException oo){
			oo.printStackTrace();
		}
	}

	public static void main(String[] args)
	{
		try{
			ServerSocket ss = new ServerSocket(3303);
			Server server = new Server(ss);
			server.server_start();
		}catch(Exception e){
			e.printStackTrace();
		}
	}
}
