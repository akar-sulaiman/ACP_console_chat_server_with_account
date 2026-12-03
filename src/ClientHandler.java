import java.io.*;
import java.net.Socket;
import java.sql.SQLException;
import java.util.List;

public class ClientHandler implements Runnable
{
    private final DatabaseOperationsHandler db;
    private final Socket socket;
    private final Manager manager;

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
        try
        {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            send("Enter username:");
            username = in.readLine();

            if (username == null) return;
            username = username.trim();

            if (username.isEmpty())
            {
                send("Username cannot be empty.");
                return;
            }

            if (!db.isRegistered(username))
            {
                send("Create a password:");
                String password = in.readLine();

                if (password == null) return;
                if (password.isBlank())
                {
                    send("Password cannot be empty.");
                    return;
                }

                db.register(username, password);
                send(username + ", you are registered now.");
            }
            else
            {
                int attempts = 0;
                boolean authenticated = false;

                while (attempts < 5)
                {
                    send("Enter your password:");
                    String password = in.readLine();
                    if (password == null) return;

                    if (db.authenticate(username, password))
                    {
                        authenticated = true;
                        send("Welcome in: [" + username + "]");
                        break;
                    }

                    attempts++;
                    send("Wrong password. Attempts left: " + (5 - attempts));
                }

                if (!authenticated)
                {
                    send("Authentication failed.");
                    return;
                }
            }

            userID = db.getUserID(username);
            if (userID == -1)
            {
                send("Could not retrieve user ID.");
                return;
            }

            send("To join a room type: JOIN [name of the room]");
            send("Available rooms are: general, gaming, music, programming, movies");
            send("To send a message type: MSG [your message]");
            send("To view previous messages type: HISTORY");
            send("To get out of chat type: QUIT");

            String input;
            while ((input = in.readLine()) != null)
            {
                if (input.startsWith("JOIN "))
                {
                    String newRoom = input.substring(5).trim();
                    newRoom = db.getRoomName(newRoom);

                    if (newRoom == null)
                    {
                        send("Room does not exist.");
                        continue;
                    }

                    if (newRoom.equals(room))
                    {
                        send("You are already in " + room);
                        continue;
                    }

                    if (room != null)
                    {
                        manager.leave(room, this);
                        manager.broadcast(room, "[" + username + "] left the room.", this);
                    }

                    room = newRoom;
                    manager.joinRoom(room, this);
                    send("Joined " + room);
                    manager.broadcast(room, "[" + username + "] joined the room.", this);
                }
                else if (input.startsWith("MSG "))
                {
                    if (room == null)
                    {
                        send("Join a room first...");
                        continue;
                    }

                    String message = input.substring(4);
                    if (message.isBlank())
                    {
                        send("Message cannot be empty.");
                        continue;
                    }

                    db.saveLog(userID, room, message);
                    manager.broadcast(room, "[" + username + "] " + message, this);
                }
                else if (input.equals("HISTORY"))
                {
                    if (room == null)
                    {
                        send("Join a room first...");
                        continue;
                    }

                    List<String> history = db.getHistory(room);
                    if (history.isEmpty())
                    {
                        send("There is no previous chatting here.");
                    }
                    else
                    {
                        for (String str : history)
                        {
                            send(str);
                        }
                    }
                }
                else if (input.equals("QUIT"))
                {
                    break;
                }
                else
                {
                    send("Unknown command.");
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            if (out != null) send("Database error. Closing connection.");
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        finally
        {
            try
            {
                if (room != null)
                {
                    manager.leave(room, this);
                    manager.broadcast(room, "[" + username + "] disconnected", this);
                }
            }
            finally
            {
                exceptionHandlingAndClosing();
            }
        }
    }

    public synchronized void send(String message)
    {
        out.println(message);
    }

    public void exceptionHandlingAndClosing()
    {
        try
        {
            socket.close();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}

