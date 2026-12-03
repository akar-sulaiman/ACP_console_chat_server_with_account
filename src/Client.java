import java.util.*;
import java.io.*;
import java.net.*;

public class Client
{
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private BufferedReader keyboard;

    public Client(Socket socket)
    {
        this.socket = socket;
    }

    public void client_start()
    {
        try
        {
            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(), true);

            keyboard = new BufferedReader(
                    new InputStreamReader(System.in));

            Thread thread = new Thread(() -> sendMessage());

            thread.setDaemon(true);
            thread.start();

            receiveMessage();

        }catch(Exception e)
        {
            System.out.println("error occurred: " + e);
        }
        finally
        {
            catched_exception();
        }
    }

    public void sendMessage()
    {
        try
        {
            String message;

            while(!socket.isClosed() &&
                    (message = keyboard.readLine()) != null)
            {
                out.println(message);

                if(message.equals("QUIT"))
                {
                    break;
                }
            }

            socket.shutdownOutput();

        }catch(IOException e)
        {
            catched_exception();
        }
    }

    public void receiveMessage() throws IOException
    {
        String message;

        while((message = in.readLine()) != null)
        {
            System.out.println(message);
        }
    }

    public void catched_exception()
    {
        try
        {
            if(socket != null && !socket.isClosed())
            {
                socket.close();
            }

        }catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException
    {
        Socket socket = new Socket("localhost", 3303);

        Client client = new Client(socket);

        client.client_start();
    }
}
