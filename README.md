# PathFinder

![PathFinder program in action](docs/screenshots/program.png)

A JavaFX application for creating, visualizing, and navigating graphs
on a map interface.<br />

The application allows users to place locations, connect them with
paths, and calculate routes between nodes using graph-based
pathfinding logic.<br />

## Features

- Interactive JavaFX GUI
- Add and visualize places/nodes on a map
- Connect locations with paths
- Graph-based navigation system
- Route/pathfinding functionality
- Visual node selection and highlighting
- Save/load graph data
- Object-oriented architecture

## Example Functionality

Users can:

- Create places on a map
- Connect places with edges/routes
- Select start and destination nodes
- Find and display paths between locations
- Interact with the graph visually

## How to Compile and Run

### Requirements

- Java JDK 21 or newer
- JavaFX installed

### Compile

```bash
javac \
--module-path /usr/lib/jvm/openjfx \
--add-modules javafx.controls,javafx.fxml,javafx.swing \
src/*.java
```

### Run

```bash
java \
--enable-native-access=javafx.graphics \
--module-path /usr/lib/jvm/openjfx \
--add-modules javafx.controls,javafx.fxml,javafx.swing \
-cp src PathFinder
```

## What I Learned

This project helped me practice:

- JavaFX GUI development
- Event-driven programming
- Graph and pathfinding algorithms
- Object-oriented design
- Managing larger Java projects
- File handling and serialization
- Debugging GUI applications
