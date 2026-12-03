import java.util.*;
import java.util.concurrent.*;

public class Manager
{
    private final Map<String, Set<ClientHandler>> rooms
        = new ConcurrentHashMap<>();

    public void joinRoom(String room, ClientHandler client)
    {
        rooms.putIfAbsent(room, ConcurrentHashMap.newKeySet());

        Set<ClientHandler> members = rooms.get(room);

        members.add(client);
    }

    public void leave(String room, ClientHandler client)
    {
        if (room == null)
        {
            return;
        }

        Set<ClientHandler> members = rooms.get(room);

        if (members != null)
        {
            members.remove(client);
        }
    }

    public void broadcast(String room, String message, ClientHandler sender)
    {
        Set<ClientHandler> members = rooms.get(room);

        if (members != null)
        {
            for (ClientHandler client : members)
            {
                if(client != sender)
                client.send(message);
            }
        }
    }
}
