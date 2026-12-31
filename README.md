# Bomberman

A Bomberman-style game in Java with single-player and network multiplayer modes. It uses only the Java standard library: Swing for graphics and sockets for the network.

I wrote it in 2018 and hosted it on GitLab. The code here is unchanged from that version.

![Two players in a network game](docs/screenshot.png)

## Features

- Randomly generated boards of any size you choose
- Four types of enemies, three of which chase the player
- Power-ups and penalties hidden under breakable blocks
- Chain reactions between bombs
- Saving and loading in single-player mode
- Multiplayer games run by a central server
- Adding new enemy types to a running server from a compiled Java class

## How to play

Destroy every enemy, find the door hidden under a breakable block, and walk through it to reach the next level. In single-player mode you have three lives.

| Key | Action |
|---|---|
| Arrow keys | Move |
| `b` | Place a bomb, which explodes after 5 seconds |
| `e` | Explode your oldest bomb now (needs the bomb-control power-up) |
| `Ctrl+S` | Save (single-player) |
| `Ctrl+O` | Load (single-player) |

Power-ups appear as pink squares. They can raise or lower your bomb limit, blast range, speed or points, or let you explode bombs by hand.

| Event | Points |
|---|---|
| Break a block | +10 |
| Destroy an enemy | +100 |
| Blow up a player | +200 |
| Lose a life (single-player) | -400 |

## Run it

You need **Windows** and a Java Development Kit (JDK), version 8 or later. The image paths in the code use Windows separators, so the game does not start on macOS or Linux.

Compile from the project's main folder:

```
javac -encoding UTF-8 -sourcepath src -d out src/SinglePlayer/TestLab.java src/Multiplayer/Server/SocketTest.java src/Multiplayer/Client/ClientTest.java
```

Run the game from the same folder, so that it can find the images.

### Single-player

```
java -cp out SinglePlayer.TestLab
```

Enter the board's width (X) and height (Y) in cells, then click **new game**. Use at least 5 for each. A screen fits about 25 cells across, and the view does not scroll. To resume a saved game, click **continue**.

### Multiplayer

1. Start the server, which listens on port 8000:

   ```
   java -cp out Multiplayer.Server.SocketTest
   ```

2. Start a client for each player:

   ```
   java -cp out Multiplayer.Client.ClientTest
   ```

3. In each client, enter port `8000` and the server's IP address under **IP to Connect** (`127.0.0.1` on the same computer), then click **Connect**.
4. The first player clicks **New Game** and enters a one-word name, the board size and the maximum number of players.
5. The others click **Join**, then **Show Games**, select the game and click **Join The Game**.

Use the same screen resolution on the server and every client, because positions are sent in pixels.

## How it works

The server runs the multiplayer game. Clients send key presses, and the server updates the board about every 20 ms and sends the changes to every client. The client and server boards both extend the single-player `GameBoard`, so all modes share the same rules for movement, bombs and enemies.

| Folder | Contents |
|---|---|
| `src/Model` | Board, cells, bombs, players, enemies and power-ups |
| `src/View` | Drawing and keyboard input |
| `src/SinglePlayer` | Single-player windows and game loop |
| `src/Multiplayer/Server` | Server, network connections and shared game board |
| `src/Multiplayer/Client` | Client windows and network connection |
| `Image` | Sprites and textures |

## Known issues

- If a player leaves a multiplayer game, it freezes for the others.
- A bomb that is counting down when you save explodes as soon as you load.
- The ghost power-up, meant for passing through blocks, has no effect.
- The **Spectate** button does nothing.
- A server can only run one game at a time reliably.

## Credits

Some of the artwork comes from third-party sources and belongs to its owners.
