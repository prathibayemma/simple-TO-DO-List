# My To-Do List

A lightweight desktop task manager built with Java Swing. Add tasks, track what is complete, filter your list, and keep your data between launches with local file storage. The interface uses a clean lavender-and-white dashboard and requires no third-party libraries.

## Features

- Add tasks using the **Add Task** button or Enter; blank tasks are ignored.
- Mark tasks complete or active with a checkbox.
- Remove individual tasks or clear all completed tasks.
- Filter the list by **All**, **Active**, or **Completed**.
- View total, completed, and remaining task counts.
- Automatically load and save tasks locally.
- Resize the desktop window while keeping the dashboard organized.

## Technologies

- Java 8 or later
- Java Swing and AWT
- `ArrayList` and Java collections
- Java NIO file handling
- Visual Studio Code Java Extension Pack (for the VS Code workflow)

No external libraries or build tools are required.

## Project structure

```text
todolist/
├── .vscode/
│   └── launch.json       # VS Code F5 launch configuration
├── Main.java             # Application entry point
├── Task.java             # Task model
├── TodoGUI.java          # Swing interface and user interactions
├── TodoManager.java      # Task operations and file persistence
├── .gitignore
└── README.md
```

## Run the application

### Visual Studio Code

1. Open this project folder in VS Code.
2. Install the **Extension Pack for Java** if needed.
3. Open `Main.java` and click **Run**, or press **F5** and select **Launch Todo App**.

### Terminal

Install a JDK (version 8 or later), open a terminal in the project folder, and run:

```text
javac Main.java Task.java TodoManager.java TodoGUI.java
java Main
```

The compiler places `.class` files in the current folder; they are excluded from Git.

## Application functionality

Tasks are displayed as individual rows with a completion checkbox and delete button. Completed tasks are shown with crossed-out text. The filters change which rows are visible, while the statistics always summarize the full list. **Clear completed** removes all finished tasks.

On startup, the application reads tasks from `.todo-list/tasks.txt` in the current user's home directory. Every task change is saved automatically. Task names are encoded in the text file so names containing tabs or punctuation can be stored safely. If a save fails, the application reports the error and restores the affected in-memory change.

## Future improvements

- Add due dates, priorities, and task categories.
- Add task search and sorting.
- Offer export/import and configurable backup locations.
- Add automated tests and a packaged installer.
