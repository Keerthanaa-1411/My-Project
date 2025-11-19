package java_practice;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

//Task Class
class Task {
    String name;
    Task(String name) { this.name = name; }
    public String toString() { return name; }
}

//Queue Implementation 
class Queue {
    private Task[] queue;
    public int front, rear, size, capacity;
    Queue(int capacity) {
        this.capacity = capacity;
        queue = new Task[capacity];
        front = 0; rear = -1; size = 0;
    }
    public boolean enqueue(Task t) {
        if (isFull()) return false;
        rear = (rear + 1) % capacity;
        queue[rear] = t;
        size++;
        return true;
    }
    public Task dequeue() {
        if (isEmpty()) return null;
        Task t = queue[front];
        front = (front + 1) % capacity;
        size--;
        return t;
    }
    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == capacity - 1; }
    public int size() { return size; }
    public ArrayList<Task> getTasks() {
        ArrayList<Task> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int index = (front + i) % capacity;
            list.add(queue[index]);
        }
        return list;
    }
    public void removeTask(Task t) {
        ArrayList<Task> list = getTasks();
        list.remove(t);
        queue = new Task[capacity];
        front = 0; rear = -1; size = 0;
        for (Task task : list) enqueue(task);
    }
    public void clear() { queue = new Task[capacity]; front = 0; rear = -1; size = 0; }
}

//Stack Implementation
class Stack {
    private Task[] stack;
    private int top, capacity;
    Stack(int capacity) {
        this.capacity = capacity;
        stack = new Task[capacity];
        top = -1;
    }
    public boolean push(Task t) {
        if (isFull()) return false;
        stack[++top] = t;
        return true;
    }
    public Task pop() {
        if (isEmpty()) return null;
        return stack[top--];
    }
    public boolean isEmpty() { return top == -1; }
    public boolean isFull() { return top == capacity - 1; }
    public int size() { return top + 1; }
    public ArrayList<Task> getTasks() {
        ArrayList<Task> list = new ArrayList<>();
        for (int i = 0; i <= top; i++) list.add(stack[i]);
        return list;
    }
    public void clear() { stack = new Task[capacity]; top = -1; }
}

//TaskManager Class
class TaskManager {
    private Queue taskQueue;
    private Stack completedStack;
    TaskManager(int size) {
        taskQueue = new Queue(size);
        completedStack = new Stack(size);
    }
    public boolean addTask(String name) { return taskQueue.enqueue(new Task(name)); }
    public void completeTask(Task t) {
        if (t != null) {
            completedStack.push(t);
            taskQueue.removeTask(t);
        }
    }
    public boolean undoTask() {
        Task t = completedStack.pop();
        if (t == null) return false;
        return taskQueue.enqueue(t);
    }
    public ArrayList<Task> getPendingTasks() { return taskQueue.getTasks(); }
    public ArrayList<Task> getCompletedTasks() { return completedStack.getTasks(); }
    public void clearAll() {
        taskQueue.clear();
        completedStack.clear();
    }
}

//GUI Class
public class Project extends JFrame implements ActionListener {
    private JTextField taskInput;
    private JPanel pendingPanel;
    private JScrollPane pendingScroll;
    private JTextArea completedArea;
    private JButton addBtn, completeBtn, undoBtn, deleteBtn, clearBtn;
    private TaskManager manager;
    private ArrayList<JCheckBox> checkBoxes;
    private JLabel pendingLabel, completedLabel;
    public Project() {
        manager = new TaskManager(50);
        checkBoxes = new ArrayList<>();
        setTitle("To-Do List (AQBGBP)");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
 
        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        taskInput = new JTextField();
        addBtn = new JButton("Add Task");
        topPanel.add(taskInput, BorderLayout.CENTER);
        topPanel.add(addBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel with Pending & Completed
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Pending tasks panel with heading
        JPanel leftPanel = new JPanel(new BorderLayout());
        pendingLabel = new JLabel("To-Do Tasks (0)", SwingConstants.CENTER);
        pendingLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        leftPanel.add(pendingLabel, BorderLayout.NORTH);
        pendingPanel = new JPanel();
        pendingPanel.setLayout(new BoxLayout(pendingPanel, BoxLayout.Y_AXIS));
        pendingScroll = new JScrollPane(pendingPanel);
        leftPanel.add(pendingScroll, BorderLayout.CENTER);
        centerPanel.add(leftPanel);
        
        // Completed tasks panel with heading
        JPanel rightPanel = new JPanel(new BorderLayout());
        completedLabel = new JLabel("Completed Tasks (0)", SwingConstants.CENTER);
        completedLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        rightPanel.add(completedLabel, BorderLayout.NORTH);
        completedArea = new JTextArea();
        completedArea.setEditable(false);
        completedArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        rightPanel.add(new JScrollPane(completedArea), BorderLayout.CENTER);
        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel with Buttons 
        JPanel bottomPanel = new JPanel(new FlowLayout());
        completeBtn = new JButton("Complete Selected");
        undoBtn = new JButton("Undo Last Completed");
        deleteBtn = new JButton("Delete Selected");
        clearBtn = new JButton("Clear All");
        bottomPanel.add(completeBtn);
        bottomPanel.add(undoBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(clearBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        //Action Listeners
        addBtn.addActionListener(this);
        completeBtn.addActionListener(this);
        undoBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        taskInput.addActionListener(this);
        setVisible(true);
    }
    private void refreshTasks() {

        // Refresh pending tasks
        pendingPanel.removeAll();
        checkBoxes.clear();
        ArrayList<Task> pending = manager.getPendingTasks();
        for (Task t : pending) {
            JCheckBox cb = new JCheckBox(t.name);
            cb.setFont(new Font("Arial", Font.PLAIN, 16));
            pendingPanel.add(cb);
            checkBoxes.add(cb);
        }
        pendingLabel.setText("To-Do Tasks (" + pending.size() + ")");
        pendingPanel.revalidate();
        pendingPanel.repaint();

        // Refresh completed tasks
        ArrayList<Task> completed = manager.getCompletedTasks();
        StringBuilder sb = new StringBuilder();
        for (Task t : completed) sb.append("- ").append(t.name).append("\n");
        completedArea.setText(sb.toString());
        completedLabel.setText("Completed Tasks (" + completed.size() + ")");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn || e.getSource() == taskInput) {
            String text = taskInput.getText().trim();
            if (!text.isEmpty() && manager.addTask(text)) {
                taskInput.setText("");
                refreshTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Task list full or empty!");
            }
        } 
        else if (e.getSource() == completeBtn) {
            ArrayList<Task> pending = manager.getPendingTasks();
            for (int i = checkBoxes.size() - 1; i >= 0; i--) {
                if (checkBoxes.get(i).isSelected()) {
                    manager.completeTask(pending.get(i));
                }
            }
            refreshTasks();
        } 
        else if (e.getSource() == undoBtn) {
            if (!manager.undoTask()) JOptionPane.showMessageDialog(this, "Nothing to undo!");
            refreshTasks();
        } 
        else if (e.getSource() == deleteBtn) {
            ArrayList<Task> pending = manager.getPendingTasks();
            for (int i = checkBoxes.size() - 1; i >= 0; i--) {
                if (checkBoxes.get(i).isSelected()) manager.getPendingTasks().remove(i);
            }
            refreshTasks();
        }
        else if (e.getSource() == clearBtn) {
            manager.clearAll();
            refreshTasks();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Project());
    }
}