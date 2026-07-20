
<h1 align="center">
    <a href="https://www.craniocreations.it/prodotto/galaxy-trucker"> <img src="GalaxyTrucker/src/main/resources/cardboard/backGroundStart.jpg" alt="logo" width="250"/></a>
    <br>
    Galaxy Trucker
    <br>
</h1>
<h4 align="center">Software Engineering Project for Politecnico di Milano 2024 - 2025</h4>
<p align="center">
    @Daniela Hu •
    @Emiliano Liao •
    @Fukang Luo •
    @Simone Pan
</p>

## 🚀 About the project

Digital implementation of the board
game <a href="https://www.craniocreations.it/prodotto/galaxy-trucker"> Galaxy Trucker </a> by <a href="https://www.craniocreations.it/"> Cranio Creations </a>. <br>

This project features a single-server architecture that can handle **multiple games** at the same time.

Each game can contain **2 to 4** players (clients).

All players can play through a Text-based User Interface (**TUI**) or a Graphical User Interface (**GUI**). <br>

This project implements several Design Patterns from software engineering principles, and it is in fact based on the **MVC** Pattern (Model-View-Controller). <br>

## 📋 Implemented Features

Apart from the basic rules of the game, we implemented a set of further features, including 3 out of 4 advanced
features:

| Feature                         | Implemented |
|:--------------------------------|:-----------:|
| Complete rules                  |     ✅      |
| TUI                             |     ✅      |
| GUI                             |     ✅      |
| Socket                          |     ✅      |
| RMI                             |     ✅      |
| Multiple Games                  |     ✅      |
| Newbie game                     |     ✅      |
| Client Disconnection Resilience |     ❎      |
| Server Persistance              |     ❎      |


## 📋 Coverage tests

| Classes                         |  Coverage   |
|:--------------------------------|:-----------:|
| Game                            |     100%    |
| Deck                            |     100%    |
| ComponentSet                    |     100%    |
| Cannon Fire                     |     100%    |
| Shipboard                       |     87%     |
| Meteor                          |     85%     |
| Player                          |     76%     |
| Components Visitors             |     76%     |
| Game controller                 |     66%     |

## ✨ Features

- 🎮 **Multiple Interfaces**: Supports both Graphical User Interface (GUI) and Text User Interface (TUI)
- 🌐 **Network Multiplayer**: Supports both RMI and Socket connection methods
- 🛸 **Ship Building System**: Customize spaceships using various components (engines, cannons, batteries, storage, etc.)
- 🎯 **Adventure Card System**: Random events add strategy and unpredictability to gameplay
- 👥 **Multiplayer Competition**: Supports 2-4 players simultaneously
- 🏆 **Scoring System**: Earn points by completing missions and collecting goods

## 🎯 Gameplay

### Game Phases
1. **Construction Phase**: Players simultaneously build their spaceships by installing various components
2. **Check Phase**: Validate ship connectivity and integrity
3. **Travel Phase**: Navigate through space and encounter various adventure events

## 🛠️ Tech Stack

- **Language**: Java 21
- **UI**: JavaFX (GUI) / Console (TUI)
- **Network**: RMI + Socket
- **Build Tool**: Maven
- **Architecture**: MVC Pattern, Client-Server Architecture

## 📦 Installation & Setup

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Build Project

```bash
# Clone the repository
git clone <repository-url>
cd ing-sw-2025-Hu-Liao-Luo-PanFinal/GalaxyTrucker

# Compile and package
mvn clean package
```

After building, three executable JAR files will be generated in the `target/` directory:
- `GalaxyTrucker-server.jar` - Game server
- `GalaxyTrucker-client.jar` - GUI client
- `GalaxyTrucker-tui.jar` - TUI client

### Running the Game

#### 1. Start the Server
```bash
java -jar target/GalaxyTrucker-server.jar
# Or specify IP address
java -jar target/GalaxyTrucker-server.jar -i <server-ip>
```

#### 2. Start the Client

**GUI Version (Recommended):**
```bash
java -jar target/GalaxyTrucker-client.jar
```

**TUI Version:**
```bash
java -jar target/GalaxyTrucker-tui.jar
```

## 🎮 Game Guide

### Connecting to Server
1. Choose connection method (RMI or Socket)
2. Enter server IP address (use `localhost` for local testing)
3. Select to join existing lobby or create new lobby

### Building Your Spaceship
- Select components from the component pool
- Place components on the ship grid
- Ensure all components are properly connected
- Manage battery power and ship balance

### Space Navigation
- Draw adventure cards
- Make choices based on card effects
- Manage resources and handle crises
- Collect goods to earn points

## 🏗️ Project Structure

```
GalaxyTrucker/
├── src/main/java/it/polimi/ingsw/
│   ├── controller/          # Game logic control
│   ├── model/              # Game data models
│   ├── view/               # User interfaces
│   │   ├── gui/           # Graphical interface
│   │   └── tui/           # Text interface
│   ├── network/           # Network communication
│   └── message/           # Message system
├── src/main/resources/    # Game resource files
└── target/               # Build output
```

## 🎨 Interface Preview

- **GUI Interface**: Modern JavaFX graphical interface with intuitive drag-and-drop operations
- **TUI Interface**: Classic command-line interface, lightweight and efficient

## 🤝 Multiplayer Gaming

- Supports 2-4 players
- Real-time game state synchronization
- Lobby system for managing multiple games
- Reconnection mechanism for network interruptions

## 🚀 Getting Started

1. **Start Server**: Run the server JAR file
2. **Launch Client**: Choose between GUI or TUI client
3. **Connect**: Enter server IP and connection method
4. **Create/Join Lobby**: Set up or join a game room
5. **Build Ship**: Design your spaceship during construction phase
6. **Adventure**: Navigate space and handle random events
7. **Win**: Earn the most points to become the ultimate Galaxy Trucker!

## 📄 License

This project is for educational and research purposes only.

---

🌟 **Enjoy your space adventure journey!** 🌟
