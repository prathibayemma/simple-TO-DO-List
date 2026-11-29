import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

public class TodoManager {
    private final List<Task> tasks = new ArrayList<>();
    private final Path storageFile;

    public TodoManager() throws IOException {
        String homeDirectory = System.getProperty("user.home");
        storageFile = Paths.get(homeDirectory, ".todo-list", "tasks.txt");
        loadTasks();
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    public void addTask(String name) throws IOException {
        String cleanedName = name == null ? "" : name.trim();
        if (cleanedName.isEmpty()) {
            throw new IllegalArgumentException("A task name cannot be empty.");
        }

        Task task = new Task(cleanedName, false);
        tasks.add(task);
        try {
            saveTasks();
        } catch (IOException exception) {
            tasks.remove(task);
            throw exception;
        }
    }

    public void setCompleted(Task task, boolean completed) throws IOException {
        boolean previousValue = task.isCompleted();
        task.setCompleted(completed);
        try {
            saveTasks();
        } catch (IOException exception) {
            task.setCompleted(previousValue);
            throw exception;
        }
    }

    public void deleteTask(Task task) throws IOException {
        int index = tasks.indexOf(task);
        if (index < 0) {
            return;
        }

        tasks.remove(index);
        try {
            saveTasks();
        } catch (IOException exception) {
            tasks.add(index, task);
            throw exception;
        }
    }

    public void clearCompleted() throws IOException {
        List<Task> originalTasks = new ArrayList<>(tasks);
        List<Task> removedTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isCompleted()) {
                removedTasks.add(task);
            }
        }
        if (removedTasks.isEmpty()) {
            return;
        }

        tasks.removeAll(removedTasks);
        try {
            saveTasks();
        } catch (IOException exception) {
            tasks.clear();
            tasks.addAll(originalTasks);
            throw exception;
        }
    }

    private void loadTasks() throws IOException {
        if (!Files.exists(storageFile)) {
            return;
        }

        List<String> lines = Files.readAllLines(storageFile, StandardCharsets.UTF_8);
        for (int lineNumber = 0; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber);
            if (line.trim().isEmpty()) {
                continue;
            }

            String[] fields = line.split("\t", -1);
            if (fields.length != 2 || !("true".equals(fields[0]) || "false".equals(fields[0]))) {
                throw new IOException("Invalid task data on line " + (lineNumber + 1)
                        + " of " + storageFile + ".");
            }

            try {
                String name = new String(Base64.getDecoder().decode(fields[1]), StandardCharsets.UTF_8);
                if (name.trim().isEmpty()) {
                    throw new IllegalArgumentException("Task name is empty.");
                }
                tasks.add(new Task(name, Boolean.parseBoolean(fields[0])));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Could not read task data on line " + (lineNumber + 1)
                        + " of " + storageFile + ".", exception);
            }
        }
    }

    private void saveTasks() throws IOException {
        Path directory = storageFile.getParent();
        Files.createDirectories(directory);

        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            String encodedName = Base64.getEncoder()
                    .encodeToString(task.getName().getBytes(StandardCharsets.UTF_8));
            lines.add(task.isCompleted() + "\t" + encodedName);
        }

        Path temporaryFile = Files.createTempFile(directory, "tasks-", ".tmp");
        try {
            Files.write(temporaryFile, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, storageFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
