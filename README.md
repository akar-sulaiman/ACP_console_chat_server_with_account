# Console Chat Server with Accounts

A multi-client console chat application built with Java, TCP sockets, multithreading, JDBC and MariaDB. Developed as an Advanced Computer Programming final project.

## Features

- User registration and login
- Multiple clients connected simultaneously
- Joining and switching between chat rooms
- Real-time messaging
- Message history stored in MariaDB

## Requirements

- Java JDK 17 or newer
- MariaDB Server
- MariaDB JDBC driver
- GNU Make

## Setup

Clone the repository:

```bash
git clone https://github.com/akar-sulaiman/ACP_console_chat_server_with_account.git
cd ACP_console_chat_server_with_account
```

Create the database:

```bash
sudo mariadb < schema.sql
```

Create a MariaDB user with SELECT and INSERT permissions on `chatdb`, then configure your environment variables:

```bash
cp .env.example .env
```

Edit `.env` with your database credentials:

```env
DB_URL=jdbc:mariadb://localhost:3306/chatdb
DB_USER=your_database_username
DB_PASSWORD=your_database_password
```

Make sure the JDBC driver path in the `Makefile` matches your installation.

## Running the Application

Start the server:

```bash
make server
```

Open another terminal in the project directory and start a client:

```bash
make client
```

Repeat `make client` in additional terminals to connect more users.

## Commands

| Command | Description |
| --- | --- |
| `JOIN general` | Join a chat room |
| `MSG Hello` | Send a message to the current room |
| `HISTORY` | View the current room's message history |
| `QUIT` | Disconnect from the server |

Available rooms: `general`, `gaming`, `music`, `programming`, `movies`.

## Project Structure

```text
src/
├── Server.java
├── Client.java
├── ClientHandler.java
├── Manager.java
└── DatabaseOperationsHandler.java
Makefile
schema.sql
.env.example
.gitignore
```

## Technologies

Java · TCP Sockets · Multithreading · JDBC · MariaDB
