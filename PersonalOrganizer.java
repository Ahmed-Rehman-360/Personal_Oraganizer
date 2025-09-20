import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.io.*;
import com.toedter.calendar.JDateChooser;

public class PersonalOrganizer extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private UserManager userManager;
    private TaskManager taskManager;
    private String currentUser;
    
    // UI Components
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    
    public PersonalOrganizer() {
        userManager = new UserManager();
        taskManager = new TaskManager();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle(" Personal Organizer - Task Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        loginPanel = new LoginPanel(this);
        dashboardPanel = new DashboardPanel(this);
        
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");
        
        add(mainPanel);
        
        // Show login panel first
        cardLayout.show(mainPanel, "LOGIN");
        
        setVisible(true);
    }
    
    public void showDashboard(String username) {
        this.currentUser = username;
        dashboardPanel.setCurrentUser(username);
        dashboardPanel.refreshData();
        cardLayout.show(mainPanel, "DASHBOARD");
    }
    
    public void showLogin() {
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    public UserManager getUserManager() {
        return userManager;
    }
    
    public TaskManager getTaskManager() {
        return taskManager;
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    // Task class to represent individual tasks
    class Task {
        private String name;
        private String description;
        private String category;
        private int priority; // 1 = High, 2 = Medium, 3 = Low
        private Date dateCreated;
        private Date dueDate;
        private String status; // "Pending", "Done", "Overdue"
        private String assignedUser;
        
        public Task(String name, String description, String category, int priority, Date dueDate, String assignedUser) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.priority = priority;
            this.dateCreated = new Date();
            this.dueDate = dueDate;
            this.status = "Pending";
            this.assignedUser = assignedUser;
        }
        
        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public int getPriority() { return priority; }
        public void setPriority(int priority) { this.priority = priority; }
        
        public Date getDateCreated() { return dateCreated; }
        public void setDateCreated(Date dateCreated) { this.dateCreated = dateCreated; }
        
        public Date getDueDate() { return dueDate; }
        public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getAssignedUser() { return assignedUser; }
        public void setAssignedUser(String assignedUser) { this.assignedUser = assignedUser; }
        
        public String getPriorityString() {
            switch(priority) {
                case 1: return "High";
                case 2: return "Medium";
                case 3: return "Low";
                default: return "Unknown";
            }
        }
        
        public Color getPriorityColor() {
            switch(priority) {
                case 1: return new Color(255, 99, 99);  // Red for High
                case 2: return new Color(255, 193, 99); // Orange for Medium
                case 3: return new Color(99, 255, 99);  // Green for Low
                default: return Color.GRAY;
            }
        }
        
        public boolean isOverdue() {
            if (dueDate != null && status.equals("Pending")) {
                return new Date().after(dueDate);
            }
            return false;
        }
        
        @Override
        public String toString() {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
            return String.format("[%s] %s - %s (Due: %s)", 
                getPriorityString(), name, status, 
                dueDate != null ? sdf.format(dueDate) : "No due date");
        }
    }
    
    // Priority Queue implementation for tasks using linked list
    class TaskPriorityQueue {
        private TaskNode front;
        
        private class TaskNode {
            Task task;
            TaskNode next;
            
            TaskNode(Task task) {
                this.task = task;
                this.next = null;
            }
        }
        
        public TaskPriorityQueue() {
            front = null;
        }
        
        public void enqueue(Task task) {
            TaskNode newNode = new TaskNode(task);
            
            if (front == null || task.getPriority() < front.task.getPriority()) {
                newNode.next = front;
                front = newNode;
            } else {
                TaskNode current = front;
                while (current.next != null && current.next.task.getPriority() <= task.getPriority()) {
                    current = current.next;
                }
                newNode.next = current.next;
                current.next = newNode;
            }
        }
        
        public Task dequeue() {
            if (isEmpty()) {
                return null;
            }
            Task task = front.task;
            front = front.next;
            return task;
        }
        
        public boolean isEmpty() {
            return front == null;
        }
        
        public ArrayList<Task> getAllTasks() {
            ArrayList<Task> tasks = new ArrayList<>();
            TaskNode current = front;
            while (current != null) {
                tasks.add(current.task);
                current = current.next;
            }
            return tasks;
        }
        
        public Task findTask(String taskName) {
            TaskNode current = front;
            while (current != null) {
                if (current.task.getName().equalsIgnoreCase(taskName)) {
                    return current.task;
                }
                current = current.next;
            }
            return null;
        }
        
        public boolean deleteTask(String taskName) {
            if (isEmpty()) {
                return false;
            }
            
            if (front.task.getName().equalsIgnoreCase(taskName)) {
                front = front.next;
                return true;
            }
            
            TaskNode current = front;
            while (current.next != null) {
                if (current.next.task.getName().equalsIgnoreCase(taskName)) {
                    current.next = current.next.next;
                    return true;
                }
                current = current.next;
            }
            return false;
        }
        
        public void clearAll() {
            front = null;
        }
        
        public int getTaskCount() {
            int count = 0;
            TaskNode current = front;
            while (current != null) {
                count++;
                current = current.next;
            }
            return count;
        }
        
        public ArrayList<Task> getTasksByCategory(String category) {
            ArrayList<Task> tasks = new ArrayList<>();
            TaskNode current = front;
            while (current != null) {
                if (current.task.getCategory().equalsIgnoreCase(category)) {
                    tasks.add(current.task);
                }
                current = current.next;
            }
            return tasks;
        }
        
        public ArrayList<Task> getTasksByStatus(String status) {
            ArrayList<Task> tasks = new ArrayList<>();
            TaskNode current = front;
            while (current != null) {
                if (current.task.getStatus().equalsIgnoreCase(status)) {
                    tasks.add(current.task);
                }
                current = current.next;
            }
            return tasks;
        }
    }
    
    // Stack implementation for history using linked list
    class HistoryStack {
        private HistoryNode top;
        
        private class HistoryNode {
            String action;
            String taskName;
            Date timestamp;
            HistoryNode next;
            
            HistoryNode(String action, String taskName) {
                this.action = action;
                this.taskName = taskName;
                this.timestamp = new Date();
                this.next = null;
            }
        }
        
        public HistoryStack() {
            top = null;
        }
        
        public void push(String action, String taskName) {
            HistoryNode newNode = new HistoryNode(action, taskName);
            newNode.next = top;
            top = newNode;
        }
        
        public HistoryEntry pop() {
            if (isEmpty()) {
                return null;
            }
            HistoryEntry entry = new HistoryEntry(top.action, top.taskName, top.timestamp);
            top = top.next;
            return entry;
        }
        
        public boolean isEmpty() {
            return top == null;
        }
        
        public ArrayList<HistoryEntry> getAllHistory() {
            ArrayList<HistoryEntry> history = new ArrayList<>();
            HistoryNode current = top;
            while (current != null) {
                history.add(new HistoryEntry(current.action, current.taskName, current.timestamp));
                current = current.next;
            }
            return history;
        }
        
        public void clearHistory() {
            top = null;
        }
        
        public class HistoryEntry {
            public String action;
            public String taskName;
            public Date timestamp;
            
            public HistoryEntry(String action, String taskName, Date timestamp) {
                this.action = action;
                this.taskName = taskName;
                this.timestamp = timestamp;
            }
            
            @Override
            public String toString() {
                return String.format("%s: %s [%s]", action, taskName, 
                    new SimpleDateFormat("MMM dd, yyyy HH:mm").format(timestamp));
            }
        }
    }
    
    // Category Manager using linked list
    class CategoryManager {
        private CategoryNode head;
        
        private class CategoryNode {
            String name;
            String description;
            CategoryNode next;
            
            CategoryNode(String name, String description) {
                this.name = name;
                this.description = description;
                this.next = null;
            }
        }
        
        public CategoryManager() {
            head = null;
            initializeDefaultCategories();
        }
        
        private void initializeDefaultCategories() {
            addCategory("Personal", "Personal tasks and activities");
            addCategory("Work", "Work-related tasks and projects");
            addCategory("University", "Academic tasks and assignments");
            addCategory("Health", "Health and fitness related tasks");
            addCategory("Travel", "Travel planning and activities");
            addCategory("Shopping", "Shopping lists and purchases");
            addCategory("Finance", "Financial tasks and planning");
            addCategory("Home", "Household chores and maintenance");
        }
        
        public boolean addCategory(String name, String description) {
            if (categoryExists(name)) {
                return false;
            }
            
            CategoryNode newCategory = new CategoryNode(name, description);
            newCategory.next = head;
            head = newCategory;
            return true;
        }
        
        public boolean categoryExists(String name) {
            CategoryNode current = head;
            while (current != null) {
                if (current.name.equalsIgnoreCase(name)) {
                    return true;
                }
                current = current.next;
            }
            return false;
        }
        
        public ArrayList<String> getAllCategories() {
            ArrayList<String> categories = new ArrayList<>();
            CategoryNode current = head;
            while (current != null) {
                categories.add(current.name);
                current = current.next;
            }
            Collections.sort(categories);
            return categories;
        }
        
        public String getCategoryDescription(String name) {
            CategoryNode current = head;
            while (current != null) {
                if (current.name.equalsIgnoreCase(name)) {
                    return current.description;
                }
                current = current.next;
            }
            return null;
        }
    }
    
    // User Manager using linked list
    class UserManager {
        private UserNode head;
        private final String USER_FILE = "users.dat";
        
        private class UserNode {
            String username;
            String password;
            String email;
            Date registrationDate;
            UserNode next;
            
            UserNode(String username, String password, String email) {
                this.username = username;
                this.password = password;
                this.email = email;
                this.registrationDate = new Date();
                this.next = null;
            }
        }
        
        public UserManager() {
            head = null;
            loadUsers();
        }
        
        public boolean registerUser(String username, String password, String email) {
            // Check if user already exists
            if (findUser(username) != null) {
                return false;
            }
            
            UserNode newUser = new UserNode(username, password, email);
            newUser.next = head;
            head = newUser;
            saveUsers();
            return true;
        }
        
        public boolean loginUser(String username, String password) {
            UserNode user = findUser(username);
            return user != null && user.password.equals(password);
        }
        
        private UserNode findUser(String username) {
            UserNode current = head;
            while (current != null) {
                if (current.username.equalsIgnoreCase(username)) {
                    return current;
                }
                current = current.next;
            }
            return null;
        }
        
        public boolean userExists(String username) {
            return findUser(username) != null;
        }
        
        public String getUserEmail(String username) {
            UserNode user = findUser(username);
            return user != null ? user.email : null;
        }
        
        private void saveUsers() {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
                UserNode current = head;
                ArrayList<UserData> users = new ArrayList<>();
                while (current != null) {
                    users.add(new UserData(current.username, current.password, current.email, current.registrationDate));
                    current = current.next;
                }
                oos.writeObject(users);
            } catch (IOException e) {
                System.err.println("Error saving users: " + e.getMessage());
            }
        }
        
        @SuppressWarnings("unchecked")
        private void loadUsers() {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
                ArrayList<UserData> users = (ArrayList<UserData>) ois.readObject();
                for (UserData userData : users) {
                    UserNode newUser = new UserNode(userData.username, userData.password, userData.email);
                    newUser.registrationDate = userData.registrationDate;
                    newUser.next = head;
                    head = newUser;
                }
            } catch (IOException | ClassNotFoundException e) {
                // File doesn't exist or is corrupted, start fresh
            }
        }
        
        private class UserData implements Serializable {
            String username, password, email;
            Date registrationDate;
            
            UserData(String username, String password, String email, Date registrationDate) {
                this.username = username;
                this.password = password;
                this.email = email;
                this.registrationDate = registrationDate;
            }
        }
    }
    
    // Task Manager - Main business logic
    class TaskManager {
        private TaskPriorityQueue taskQueue;
        private HistoryStack history;
        private CategoryManager categoryManager;
        
        public TaskManager() {
            taskQueue = new TaskPriorityQueue();
            history = new HistoryStack();
            categoryManager = new CategoryManager();
        }
        
        public boolean addTask(Task task) {
            if (taskQueue.findTask(task.getName()) != null) {
                return false; // Task already exists
            }
            
            taskQueue.enqueue(task);
            history.push("Added", task.getName());
            return true;
        }
        
        public boolean deleteTask(String taskName) {
            if (taskQueue.deleteTask(taskName)) {
                history.push("Deleted", taskName);
                return true;
            }
            return false;
        }
        
        public Task findTask(String taskName) {
            return taskQueue.findTask(taskName);
        }
        
        public ArrayList<Task> getAllTasks() {
            return taskQueue.getAllTasks();
        }
        
        public ArrayList<Task> getTasksByCategory(String category) {
            return taskQueue.getTasksByCategory(category);
        }
        
        public ArrayList<Task> getTasksByStatus(String status) {
            return taskQueue.getTasksByStatus(status);
        }
        
        public boolean markTaskDone(String taskName) {
            Task task = taskQueue.findTask(taskName);
            if (task != null && !task.getStatus().equals("Done")) {
                task.setStatus("Done");
                history.push("Marked Done", taskName);
                return true;
            }
            return false;
        }
        
        public boolean undoLastAction() {
            HistoryStack.HistoryEntry entry = history.pop();
            if (entry != null) {
                if (entry.action.equals("Added")) {
                    return taskQueue.deleteTask(entry.taskName);
                }
                // Note: Cannot undo delete operations as task data is lost
                return true;
            }
            return false;
        }
        
        public void clearAllTasks() {
            int count = taskQueue.getTaskCount();
            taskQueue.clearAll();
            history.push("Cleared All", count + " tasks");
        }
        
        public ArrayList<HistoryStack.HistoryEntry> getHistory() {
            return history.getAllHistory();
        }
        
        public CategoryManager getCategoryManager() {
            return categoryManager;
        }
        
        public int getTaskCount() {
            return taskQueue.getTaskCount();
        }
        
        public TaskStatistics getStatistics() {
            ArrayList<Task> allTasks = getAllTasks();
            int total = allTasks.size();
            int pending = 0, done = 0, overdue = 0;
            int high = 0, medium = 0, low = 0;
            
            for (Task task : allTasks) {
                // Status count
                switch (task.getStatus()) {
                    case "Pending":
                        pending++;
                        if (task.isOverdue()) overdue++;
                        break;
                    case "Done":
                        done++;
                        break;
                }
                
                // Priority count
                switch (task.getPriority()) {
                    case 1: high++; break;
                    case 2: medium++; break;
                    case 3: low++; break;
                }
            }
            
            return new TaskStatistics(total, pending, done, overdue, high, medium, low);
        }
        
        public class TaskStatistics {
            public int total, pending, done, overdue;
            public int high, medium, low;
            
            public TaskStatistics(int total, int pending, int done, int overdue, 
                                int high, int medium, int low) {
                this.total = total;
                this.pending = pending;
                this.done = done;
                this.overdue = overdue;
                this.high = high;
                this.medium = medium;
                this.low = low;
            }
        }
    }
    
    // Login Panel
    class LoginPanel extends JPanel {
        private PersonalOrganizer mainApp;
        private JTextField usernameField;
        private JPasswordField passwordField;
        private JTextField emailField;
        private JButton loginButton;
        private JButton signupButton;
        private JButton switchModeButton;
        private boolean isLoginMode = true;
        private JLabel titleLabel;
        private JPanel formPanel;
        
        public LoginPanel(PersonalOrganizer mainApp) {
            this.mainApp = mainApp;
            initializeComponents();
            setupLayout();
            setupEventHandlers();
        }
        
        private void initializeComponents() {
            setBackground(new Color(230, 240, 250));  // Light blue instead of white
            
            titleLabel = new JLabel(" Personal Organizer", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
            titleLabel.setForeground(new Color(70, 130, 180));
            
            usernameField = createStyledTextField("Username");
            passwordField = createStyledPasswordField("Password");
            emailField = createStyledTextField("Email");
            
            loginButton = createStyledButton("Login", new Color(70, 130, 180));
            signupButton = createStyledButton("Sign Up", new Color(60, 179, 113));
            switchModeButton = createStyledButton("Need an account? Sign Up", new Color(220, 20, 60));
            switchModeButton.setFont(new Font("Arial", Font.PLAIN, 12));
        }
        
        private JTextField createStyledTextField(String placeholder) {
            JTextField field = new JTextField(20);
            field.setFont(new Font("Arial", Font.PLAIN, 14));
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            field.setBackground(Color.WHITE);
            
            // Add placeholder functionality
            field.setText(placeholder);
            field.setForeground(Color.GRAY);
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");
                        field.setForeground(Color.BLACK);
                    }
                }
                
                @Override
                public void focusLost(FocusEvent e) {
                    if (field.getText().isEmpty()) {
                        field.setText(placeholder);
                        field.setForeground(Color.GRAY);
                    }
                }
            });
            
            return field;
        }
        
        private JPasswordField createStyledPasswordField(String placeholder) {
            JPasswordField field = new JPasswordField(20);
            field.setFont(new Font("Arial", Font.PLAIN, 14));
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            field.setBackground(Color.WHITE);
            field.setEchoChar((char) 0);
            field.setText(placeholder);
            field.setForeground(Color.GRAY);
            
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (String.valueOf(field.getPassword()).equals(placeholder)) {
                        field.setText("");
                        field.setForeground(Color.BLACK);
                        field.setEchoChar('*');
                    }
                }
                
                @Override
                public void focusLost(FocusEvent e) {
                    if (field.getPassword().length == 0) {
                        field.setEchoChar((char) 0);
                        field.setText(placeholder);
                        field.setForeground(Color.GRAY);
                    }
                }
            });
            
            return field;
        }
        
        private JButton createStyledButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setBackground(color);
            button.setForeground(Color.BLACK);  // Changed from Color.WHITE to Color.BLACK
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Removed hover functionality
            return button;
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // Header
            JPanel headerPanel = new JPanel(new FlowLayout());
            headerPanel.setBackground(new Color(230, 240, 250));  // Match main background
            headerPanel.add(titleLabel);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
            
            // Form Panel
            formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(250, 250, 250));  // Light gray instead of white
            formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
            ));
            
            updateFormLayout();
            
            // Center the form
            JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setBackground(new Color(230, 240, 250));  // Match main background
            centerPanel.add(formPanel);
            
            add(headerPanel, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);
        }
        
        private void updateFormLayout() {
            formPanel.removeAll();
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            // Title
            JLabel modeLabel = new JLabel(isLoginMode ? "Login to Your Account" : "Create New Account", SwingConstants.CENTER);
            modeLabel.setFont(new Font("Arial", Font.BOLD, 18));
            modeLabel.setForeground(new Color(70, 130, 180));
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            formPanel.add(modeLabel, gbc);
            
            // Username
            gbc.gridwidth = 1; gbc.gridy++;
            formPanel.add(usernameField, gbc);
            
            // Email (only for signup)
            if (!isLoginMode) {
                gbc.gridy++;
                formPanel.add(emailField, gbc);
            }
            
            // Password
            gbc.gridy++;
            formPanel.add(passwordField, gbc);
            
            // Buttons
            gbc.gridy++; gbc.insets = new Insets(20, 10, 10, 10);
            if (isLoginMode) {
                formPanel.add(loginButton, gbc);
            } else {
                formPanel.add(signupButton, gbc);
            }
            
            gbc.gridy++; gbc.insets = new Insets(10, 10, 10, 10);
            formPanel.add(switchModeButton, gbc);
            
            formPanel.revalidate();
            formPanel.repaint();
        }
        
        private void setupEventHandlers() {
            loginButton.addActionListener(e -> handleLogin());
            signupButton.addActionListener(e -> handleSignup());
            switchModeButton.addActionListener(e -> switchMode());
            
            // Enter key handling
            KeyListener enterKeyListener = new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (isLoginMode) {
                            handleLogin();
                        } else {
                            handleSignup();
                        }
                    }
                }
            };
            
            usernameField.addKeyListener(enterKeyListener);
            passwordField.addKeyListener(enterKeyListener);
            emailField.addKeyListener(enterKeyListener);
        }
        
        private void handleLogin() {
            String username = usernameField.getText().trim();
            String password = String.valueOf(passwordField.getPassword());
            
            if (username.isEmpty() || username.equals("Username") || 
                password.isEmpty() || password.equals("Password")) {
                showMessage("Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (mainApp.getUserManager().loginUser(username, password)) {
                showMessage("Welcome back, " + username + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                mainApp.showDashboard(username);
            } else {
                showMessage("Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void handleSignup() {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = String.valueOf(passwordField.getPassword());
            
            if (username.isEmpty() || username.equals("Username") ||
                email.isEmpty() || email.equals("Email") ||
                password.isEmpty() || password.equals("Password")) {
                showMessage("Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!isValidEmail(email)) {
                showMessage("Please enter a valid email address!", "Invalid Email", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (mainApp.getUserManager().registerUser(username, password, email)) {
                showMessage("Account created successfully! You can now login.", "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                switchMode();
            } else {
                showMessage("Username already exists! Please choose a different username.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void switchMode() {
            isLoginMode = !isLoginMode;
            switchModeButton.setText(isLoginMode ? "Need an account? Sign Up" : "Already have an account? Login");
            clearFields();
            updateFormLayout();
        }
        
        private void clearFields() {
            usernameField.setText("Username");
            usernameField.setForeground(Color.GRAY);
            emailField.setText("Email");
            emailField.setForeground(Color.GRAY);
            passwordField.setEchoChar((char) 0);
            passwordField.setText("Password");
            passwordField.setForeground(Color.GRAY);
        }
        
        private boolean isValidEmail(String email) {
            return email.contains("@") && email.contains(".") && email.length() > 5;
        }
        
        private void showMessage(String message, String title, int messageType) {
            JOptionPane.showMessageDialog(this, message, title, messageType);
        }
    }
    
    // Dashboard Panel
    class DashboardPanel extends JPanel {
        private PersonalOrganizer mainApp;
        private String currentUser;
        
        // UI Components
        private JLabel welcomeLabel;
        private JLabel statsLabel;
        private JTable taskTable;
        private DefaultTableModel tableModel;
        private JComboBox<String> categoryFilter;
        private JComboBox<String> statusFilter;
        private JComboBox<String> priorityFilter;
        private JTextField searchField;
        
        // Panels
        private JPanel headerPanel;
        private JPanel controlPanel;
        private JPanel tablePanel;
        private JPanel buttonPanel;
        
        public DashboardPanel(PersonalOrganizer mainApp) {
            this.mainApp = mainApp;
            initializeComponents();
            setupLayout();
            setupEventHandlers();
        }
        
        private void initializeComponents() {
            setBackground(new Color(240, 248, 255));  // Alice blue background
            
            // Header components
            welcomeLabel = new JLabel();
            welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
            welcomeLabel.setForeground(new Color(70, 130, 180));
            
            statsLabel = new JLabel();
            statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            statsLabel.setForeground(new Color(100, 100, 100));
            
            // Filter components
            categoryFilter = new JComboBox<>();
            categoryFilter.addItem("All Categories");
            
            statusFilter = new JComboBox<>(new String[]{"All Status", "Pending", "Done", "Overdue"});
            priorityFilter = new JComboBox<>(new String[]{"All Priorities", "High", "Medium", "Low"});
            
            searchField = new JTextField(20);
            searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            
            // Table setup
            String[] columnNames = {"Task Name", "Category", "Priority", "Status", "Due Date", "Created"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            taskTable = new JTable(tableModel);
            taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            taskTable.setRowHeight(30);
            taskTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
            taskTable.getTableHeader().setBackground(new Color(70, 130, 180));
            taskTable.getTableHeader().setForeground(Color.BLACK);
            
            // Custom cell renderer for priority colors
            taskTable.getColumnModel().getColumn(2).setCellRenderer(new PriorityCellRenderer());
            taskTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // Header Panel
            headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(220, 235, 250));  // Light blue
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
            
            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setBackground(new Color(220, 235, 250));
            titlePanel.add(welcomeLabel);
            
            JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            statsPanel.setBackground(new Color(220, 235, 250));
            statsPanel.add(statsLabel);
            
            JButton logoutButton = createStyledButton("Logout", new Color(220, 20, 60));
            logoutButton.addActionListener(e -> mainApp.showLogin());
            statsPanel.add(logoutButton);
            
            headerPanel.add(titlePanel, BorderLayout.WEST);
            headerPanel.add(statsPanel, BorderLayout.EAST);
            
            // Control Panel
            controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controlPanel.setBackground(new Color(235, 245, 255));  // Very light blue
            controlPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
            
            controlPanel.add(new JLabel("Search:"));
            controlPanel.add(searchField);
            controlPanel.add(Box.createHorizontalStrut(20));
            controlPanel.add(new JLabel("Category:"));
            controlPanel.add(categoryFilter);
            controlPanel.add(Box.createHorizontalStrut(10));
            controlPanel.add(new JLabel("Status:"));
            controlPanel.add(statusFilter);
            controlPanel.add(Box.createHorizontalStrut(10));
            controlPanel.add(new JLabel("Priority:"));
            controlPanel.add(priorityFilter);
            
            JButton refreshButton = createStyledButton("Refresh", new Color(70, 130, 180));
            refreshButton.addActionListener(e -> refreshData());
            controlPanel.add(Box.createHorizontalStrut(20));
            controlPanel.add(refreshButton);
            
            // Table Panel
            tablePanel = new JPanel(new BorderLayout());
            tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
            JScrollPane scrollPane = new JScrollPane(taskTable);
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            tablePanel.add(scrollPane, BorderLayout.CENTER);
            
            // Button Panel
            buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(new Color(240, 248, 255));  // Alice blue
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));
            
            JButton addTaskButton = createStyledButton(" Add Task", new Color(60, 179, 113));
            JButton editTaskButton = createStyledButton(" Edit Task", new Color(255, 165, 0));
            JButton deleteTaskButton = createStyledButton(" Delete Task", new Color(220, 20, 60));
            JButton markDoneButton = createStyledButton(" Mark Done", new Color(34, 139, 34));
            JButton undoButton = createStyledButton(" Undo", new Color(138, 43, 226));
            JButton historyButton = createStyledButton(" History", new Color(70, 130, 180));
            JButton clearAllButton = createStyledButton(" Clear All", new Color(178, 34, 34));
            JButton statisticsButton = createStyledButton(" Statistics", new Color(255, 140, 0));
            
            addTaskButton.addActionListener(e -> showAddTaskDialog());
            editTaskButton.addActionListener(e -> showEditTaskDialog());
            deleteTaskButton.addActionListener(e -> deleteSelectedTask());
            markDoneButton.addActionListener(e -> markSelectedTaskDone());
            undoButton.addActionListener(e -> undoLastAction());
            historyButton.addActionListener(e -> showHistoryDialog());
            clearAllButton.addActionListener(e -> clearAllTasks());
            statisticsButton.addActionListener(e -> showStatisticsDialog());
            
            buttonPanel.add(addTaskButton);
            buttonPanel.add(editTaskButton);
            buttonPanel.add(deleteTaskButton);
            buttonPanel.add(markDoneButton);
            buttonPanel.add(undoButton);
            buttonPanel.add(historyButton);
            buttonPanel.add(clearAllButton);
            buttonPanel.add(statisticsButton);
            
            add(headerPanel, BorderLayout.NORTH);
            add(controlPanel, BorderLayout.CENTER);
            add(tablePanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            
            // Adjust layout
            JPanel mainContent = new JPanel(new BorderLayout());
            mainContent.add(controlPanel, BorderLayout.NORTH);
            mainContent.add(tablePanel, BorderLayout.CENTER);
            add(mainContent, BorderLayout.CENTER);
        }
        
        private void setupEventHandlers() {
            // Search functionality
            searchField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    filterTasks();
                }
            });
            
            // Filter change listeners
            categoryFilter.addActionListener(e -> filterTasks());
            statusFilter.addActionListener(e -> filterTasks());
            priorityFilter.addActionListener(e -> filterTasks());
            
            // Double-click to view task details
            taskTable.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        showTaskDetails();
                    }
                }
            });
        }
        
        private JButton createStyledButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setBackground(color);
            button.setForeground(Color.BLACK);  // Changed from Color.WHITE to Color.BLACK
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Removed hover functionality
            return button;
        }
        
        public void setCurrentUser(String username) {
            this.currentUser = username;
            welcomeLabel.setText("Welcome back, " + username + "!");
            updateCategoryFilter();
        }
        
        public void refreshData() {
            updateTaskTable();
            updateStatsLabel();
        }
        
        private void updateCategoryFilter() {
            categoryFilter.removeAllItems();
            categoryFilter.addItem("All Categories");
            
            ArrayList<String> categories = mainApp.getTaskManager().getCategoryManager().getAllCategories();
            for (String category : categories) {
                categoryFilter.addItem(category);
            }
        }
        
        private void updateTaskTable() {
            tableModel.setRowCount(0);
            ArrayList<Task> tasks = getFilteredTasks();
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
            
            for (Task task : tasks) {
                Object[] row = {
                    task.getName(),
                    task.getCategory(),
                    task.getPriorityString(),
                    task.getStatus(),
                    task.getDueDate() != null ? sdf.format(task.getDueDate()) : "No due date",
                    sdf.format(task.getDateCreated())
                };
                tableModel.addRow(row);
            }
        }
        
        private ArrayList<Task> getFilteredTasks() {
            ArrayList<Task> allTasks = mainApp.getTaskManager().getAllTasks();
            ArrayList<Task> filteredTasks = new ArrayList<>();
            
            String searchText = searchField.getText().toLowerCase().trim();
            String selectedCategory = (String) categoryFilter.getSelectedItem();
            String selectedStatus = (String) statusFilter.getSelectedItem();
            String selectedPriority = (String) priorityFilter.getSelectedItem();
            
            for (Task task : allTasks) {
                // Search filter
                if (!searchText.isEmpty() && 
                    !task.getName().toLowerCase().contains(searchText) &&
                    !task.getDescription().toLowerCase().contains(searchText)) {
                    continue;
                }
                
                // Category filter
                if (!selectedCategory.equals("All Categories") && 
                    !task.getCategory().equals(selectedCategory)) {
                    continue;
                }
                
                // Status filter
                if (!selectedStatus.equals("All Status")) {
                    if (selectedStatus.equals("Overdue") && !task.isOverdue()) {
                        continue;
                    } else if (!selectedStatus.equals("Overdue") && !task.getStatus().equals(selectedStatus)) {
                        continue;
                    }
                }
                
                // Priority filter
                if (!selectedPriority.equals("All Priorities") && 
                    !task.getPriorityString().equals(selectedPriority)) {
                    continue;
                }
                
                filteredTasks.add(task);
            }
            
            return filteredTasks;
        }
        
        private void filterTasks() {
            updateTaskTable();
        }
        
        private void updateStatsLabel() {
            TaskManager.TaskStatistics stats = mainApp.getTaskManager().getStatistics();
            statsLabel.setText(String.format(
                " Total: %d |  Pending: %d |  Done: %d |  Overdue: %d",
                stats.total, stats.pending, stats.done, stats.overdue
            ));
        }
        
        private void showAddTaskDialog() {
            AddTaskDialog dialog = new AddTaskDialog(mainApp, currentUser);
            dialog.setVisible(true);
            
            if (dialog.isTaskAdded()) {
                refreshData();
            }
        }
        
        private void showEditTaskDialog() {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task to edit!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String taskName = (String) tableModel.getValueAt(selectedRow, 0);
            Task task = mainApp.getTaskManager().findTask(taskName);
            
            if (task != null) {
                EditTaskDialog dialog = new EditTaskDialog(mainApp, task);
                dialog.setVisible(true);
                
                if (dialog.isTaskModified()) {
                    refreshData();
                }
            }
        }
        
        private void deleteSelectedTask() {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String taskName = (String) tableModel.getValueAt(selectedRow, 0);
            
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the task '" + taskName + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                if (mainApp.getTaskManager().deleteTask(taskName)) {
                    JOptionPane.showMessageDialog(this, "Task deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete task!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
        private void markSelectedTaskDone() {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task to mark as done!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String taskName = (String) tableModel.getValueAt(selectedRow, 0);
            
            if (mainApp.getTaskManager().markTaskDone(taskName)) {
                JOptionPane.showMessageDialog(this, "Task marked as done!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Task is already done or not found!", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        private void undoLastAction() {
            if (mainApp.getTaskManager().undoLastAction()) {
                JOptionPane.showMessageDialog(this, "Last action undone successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "No actions to undo!", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        private void showHistoryDialog() {
            HistoryDialog dialog = new HistoryDialog(mainApp, mainApp.getTaskManager().getHistory());
            dialog.setVisible(true);
        }
        
        private void clearAllTasks() {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete ALL tasks? This action cannot be undone!",
                "Confirm Clear All",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                mainApp.getTaskManager().clearAllTasks();
                JOptionPane.showMessageDialog(this, "All tasks cleared successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            }
        }
        
        private void showStatisticsDialog() {
            StatisticsDialog dialog = new StatisticsDialog(mainApp, mainApp.getTaskManager().getStatistics(), mainApp.getTaskManager().getAllTasks());
            dialog.setVisible(true);
        }
        
        private void showTaskDetails() {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) return;
            
            String taskName = (String) tableModel.getValueAt(selectedRow, 0);
            Task task = mainApp.getTaskManager().findTask(taskName);
            
            if (task != null) {
                TaskDetailsDialog dialog = new TaskDetailsDialog(mainApp, task);
                dialog.setVisible(true);
            }
        }
        
        // Custom cell renderers
        private class PriorityCellRenderer extends DefaultTableCellRenderer {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String priority = (String) value;
                    switch (priority) {
                        case "High":
                            c.setBackground(new Color(255, 230, 230));
                            break;
                        case "Medium":
                            c.setBackground(new Color(255, 245, 230));
                            break;
                        case "Low":
                            c.setBackground(new Color(230, 255, 230));
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                }
                
                return c;
            }
        }
        
        private class StatusCellRenderer extends DefaultTableCellRenderer {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String status = (String) value;
                    switch (status) {
                        case "Done":
                            c.setBackground(new Color(230, 255, 230));
                            break;
                        case "Pending":
                            c.setBackground(new Color(255, 255, 230));
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                }
                
                return c;
            }
        }
    }
    
    // Add Task Dialog
    class AddTaskDialog extends JDialog {
        private String currentUser;
        private boolean taskAdded = false;
        
        private JTextField nameField;
        private JTextArea descriptionArea;
        private JComboBox<String> categoryCombo;
        private JRadioButton highPriority, mediumPriority, lowPriority;
        private JDateChooser dueDateChooser;
        private JButton addButton, cancelButton;
        
        public AddTaskDialog(PersonalOrganizer parent, String currentUser) {
            super(parent, "Add New Task", true);
            this.currentUser = currentUser;
            
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            
            getContentPane().setBackground(new Color(240, 248, 255));
            setSize(600, 700);  // Increased from 500, 600
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            nameField = new JTextField(20);
            nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            descriptionArea = new JTextArea(4, 20);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            categoryCombo = new JComboBox<>();
            PersonalOrganizer parent = (PersonalOrganizer) getOwner();
            ArrayList<String> categories = parent.getTaskManager().getCategoryManager().getAllCategories();
            for (String category : categories) {
                categoryCombo.addItem(category);
            }
            categoryCombo.setEditable(true);
            
            // Priority radio buttons
            highPriority = new JRadioButton("High Priority", false);
            mediumPriority = new JRadioButton("Medium Priority", true);
            lowPriority = new JRadioButton("Low Priority", false);
            
            ButtonGroup priorityGroup = new ButtonGroup();
            priorityGroup.add(highPriority);
            priorityGroup.add(mediumPriority);
            priorityGroup.add(lowPriority);
            
            // Style radio buttons
            highPriority.setBackground(new Color(255, 230, 230));
            mediumPriority.setBackground(new Color(255, 245, 230));
            lowPriority.setBackground(new Color(230, 255, 230));
            
            dueDateChooser = new JDateChooser();
            dueDateChooser.setMinSelectableDate(new Date());
            
            addButton = createStyledButton("Add Task", new Color(60, 179, 113));
            cancelButton = createStyledButton("Cancel", new Color(220, 20, 60));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // Header
            JLabel titleLabel = new JLabel("➕ Add New Task", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(70, 130, 180));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            // Form Panel
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(250, 250, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Task Name
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new JLabel("Task Name:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(nameField, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Description:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
            formPanel.add(new JScrollPane(descriptionArea), gbc);
            
            // Category
            gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Category:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(categoryCombo, gbc);
            
            // Priority
            gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Priority:"), gbc);
            
            JPanel priorityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            priorityPanel.add(highPriority);
            priorityPanel.add(mediumPriority);
            priorityPanel.add(lowPriority);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(priorityPanel, gbc);
            
            // Due Date
            gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Due Date:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(dueDateChooser, gbc);
            
            // Button Panel
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(addButton);
            buttonPanel.add(cancelButton);
            
            add(titleLabel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            addButton.addActionListener(e -> addTask());
            cancelButton.addActionListener(e -> dispose());
            
            // Enter key to add task
            nameField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        addTask();
                    }
                }
            });
        }
        
        private void addTask() {
            String name = nameField.getText().trim();
            String description = descriptionArea.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a task name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (category == null || category.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select or enter a category!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int priority = 2; // Default medium
            if (highPriority.isSelected()) priority = 1;
            else if (lowPriority.isSelected()) priority = 3;
            
            Date dueDate = dueDateChooser.getDate();
            
            PersonalOrganizer parent = (PersonalOrganizer) getOwner();
            
            // Add category if it doesn't exist
            if (!parent.getTaskManager().getCategoryManager().categoryExists(category)) {
                parent.getTaskManager().getCategoryManager().addCategory(category, "User-defined category");
            }
            
            Task newTask = new Task(name, description, category, priority, dueDate, currentUser);
            
            if (parent.getTaskManager().addTask(newTask)) {
                JOptionPane.showMessageDialog(this, "Task added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                taskAdded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Task with this name already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private JButton createStyledButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setBackground(color);
            button.setForeground(Color.BLACK);  // Changed from Color.WHITE to Color.BLACK
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Removed hover functionality
            return button;
        }
        
        public boolean isTaskAdded() {
            return taskAdded;
        }
    }
    
    // Edit Task Dialog
    class EditTaskDialog extends JDialog {
        private Task task;
        private boolean taskModified = false;
        
        private JTextField nameField;
        private JTextArea descriptionArea;
        private JComboBox<String> categoryCombo;
        private JRadioButton highPriority, mediumPriority, lowPriority;
        private JDateChooser dueDateChooser;
        private JComboBox<String> statusCombo;
        private JButton saveButton, cancelButton;
        
        public EditTaskDialog(PersonalOrganizer parent, Task task) {
            super(parent, "Edit Task", true);
            this.task = task;
            
            initializeComponents();
            setupLayout();
            setupEventHandlers();
            populateFields();
            
            getContentPane().setBackground(new Color(240, 248, 255));
            setSize(600, 750);  // Increased from 500, 650
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            nameField = new JTextField(20);
            nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            descriptionArea = new JTextArea(4, 20);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            categoryCombo = new JComboBox<>();
            PersonalOrganizer parent = (PersonalOrganizer) getOwner();
            ArrayList<String> categories = parent.getTaskManager().getCategoryManager().getAllCategories();
            for (String category : categories) {
                categoryCombo.addItem(category);
            }
            categoryCombo.setEditable(true);
            
            // Priority radio buttons
            highPriority = new JRadioButton("High Priority", false);
            mediumPriority = new JRadioButton("Medium Priority", false);
            lowPriority = new JRadioButton("Low Priority", false);
            
            ButtonGroup priorityGroup = new ButtonGroup();
            priorityGroup.add(highPriority);
            priorityGroup.add(mediumPriority);
            priorityGroup.add(lowPriority);
            
            // Style radio buttons
            highPriority.setBackground(new Color(255, 230, 230));
            mediumPriority.setBackground(new Color(255, 245, 230));
            lowPriority.setBackground(new Color(230, 255, 230));
            
            dueDateChooser = new JDateChooser();
            dueDateChooser.setMinSelectableDate(new Date());
            
            statusCombo = new JComboBox<>(new String[]{"Pending", "Done"});
            
            saveButton = createStyledButton("Save Changes", new Color(60, 179, 113));
            cancelButton = createStyledButton("Cancel", new Color(220, 20, 60));
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout());
            
            // Header
            JLabel titleLabel = new JLabel("✏️ Edit Task", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(70, 130, 180));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            // Form Panel
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(250, 250, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Task Name
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new JLabel("Task Name:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(nameField, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Description:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
            formPanel.add(new JScrollPane(descriptionArea), gbc);
            
            // Category
            gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Category:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(categoryCombo, gbc);
            
            // Priority
            gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Priority:"), gbc);
            
            JPanel priorityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            priorityPanel.add(highPriority);
            priorityPanel.add(mediumPriority);
            priorityPanel.add(lowPriority);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(priorityPanel, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(statusCombo, gbc);
            
            // Due Date
            gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE;
            formPanel.add(new JLabel("Due Date:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(dueDateChooser, gbc);
            
            // Button Panel
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            
            add(titleLabel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void setupEventHandlers() {
            saveButton.addActionListener(e -> saveChanges());
            cancelButton.addActionListener(e -> dispose());
        }
        
        private void populateFields() {
            nameField.setText(task.getName());
            descriptionArea.setText(task.getDescription());
            categoryCombo.setSelectedItem(task.getCategory());
            
            switch (task.getPriority()) {
                case 1: highPriority.setSelected(true); break;
                case 2: mediumPriority.setSelected(true); break;
                case 3: lowPriority.setSelected(true); break;
            }
            
            statusCombo.setSelectedItem(task.getStatus());
            dueDateChooser.setDate(task.getDueDate());
        }
        
        private void saveChanges() {
            String name = nameField.getText().trim();
            String description = descriptionArea.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a task name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (category == null || category.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select or enter a category!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int priority = 2; // Default medium
            if (highPriority.isSelected()) priority = 1;
            else if (lowPriority.isSelected()) priority = 3;
            
            Date dueDate = dueDateChooser.getDate();
            String status = (String) statusCombo.getSelectedItem();
            
            PersonalOrganizer parent = (PersonalOrganizer) getOwner();
            
            // Add category if it doesn't exist
            if (!parent.getTaskManager().getCategoryManager().categoryExists(category)) {
                parent.getTaskManager().getCategoryManager().addCategory(category, "User-defined category");
            }
            
            // Update task
            task.setName(name);
            task.setDescription(description);
            task.setCategory(category);
            task.setPriority(priority);
            task.setDueDate(dueDate);
            task.setStatus(status);
            
            JOptionPane.showMessageDialog(this, "Task updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            taskModified = true;
            dispose();
        }
        
        private JButton createStyledButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setBackground(color);
            button.setForeground(Color.BLACK);  // Changed from Color.WHITE to Color.BLACK
            button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // Removed hover functionality
            return button;
        }
        
        public boolean isTaskModified() {
            return taskModified;
        }
    }
    
    // Task Details Dialog
    class TaskDetailsDialog extends JDialog {
        private Task task;
        
        public TaskDetailsDialog(PersonalOrganizer parent, Task task) {
            super(parent, "Task Details", true);
            this.task = task;
            
            initializeComponents();
            getContentPane().setBackground(new Color(240, 248, 255));
            setSize(450, 500);
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            setLayout(new BorderLayout());
            
            // Header
            JLabel titleLabel = new JLabel(" Task Details", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(70, 130, 180));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            // Details Panel
            JPanel detailsPanel = new JPanel(new GridBagLayout());
            detailsPanel.setBackground(new Color(250, 250, 250));
            detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm");
            
            // Task Name
            gbc.gridx = 0; gbc.gridy = 0;
            detailsPanel.add(createLabel("Task Name:", true), gbc);
            gbc.gridx = 1;
            detailsPanel.add(createLabel(task.getName(), false), gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1;
            detailsPanel.add(createLabel("Description:", true), gbc);
            gbc.gridx = 1;
            JTextArea descArea = new JTextArea(task.getDescription());
            descArea.setEditable(false);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setBackground(getBackground());
            detailsPanel.add(descArea, gbc);
            
            // Category
            gbc.gridx = 0; gbc.gridy = 2;
            detailsPanel.add(createLabel("Category:", true), gbc);
            gbc.gridx = 1;
            detailsPanel.add(createLabel(task.getCategory(), false), gbc);
            
            // Priority
            gbc.gridx = 0; gbc.gridy = 3;
            detailsPanel.add(createLabel("Priority:", true), gbc);
            gbc.gridx = 1;
            JLabel priorityLabel = createLabel(task.getPriorityString(), false);
            priorityLabel.setOpaque(true);
            priorityLabel.setBackground(task.getPriorityColor());
            priorityLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            detailsPanel.add(priorityLabel, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 4;
            detailsPanel.add(createLabel("Status:", true), gbc);
            gbc.gridx = 1;
            JLabel statusLabel = createLabel(task.getStatus(), false);
            statusLabel.setOpaque(true);
            statusLabel.setBackground(task.getStatus().equals("Done") ? 
                new Color(230, 255, 230) : new Color(255, 255, 230));
            statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            detailsPanel.add(statusLabel, gbc);
            
            // Due Date
            gbc.gridx = 0; gbc.gridy = 5;
            detailsPanel.add(createLabel("Due Date:", true), gbc);
            gbc.gridx = 1;
            String dueDateText = task.getDueDate() != null ? sdf.format(task.getDueDate()) : "No due date";
            if (task.isOverdue()) {
                dueDateText += " (OVERDUE)";
            }
            JLabel dueDateLabel = createLabel(dueDateText, false);
            if (task.isOverdue()) {
                dueDateLabel.setForeground(Color.RED);
                dueDateLabel.setFont(dueDateLabel.getFont().deriveFont(Font.BOLD));
            }
            detailsPanel.add(dueDateLabel, gbc);
            
            // Created Date
            gbc.gridx = 0; gbc.gridy = 6;
            detailsPanel.add(createLabel("Created:", true), gbc);
            gbc.gridx = 1;
            detailsPanel.add(createLabel(sdf.format(task.getDateCreated()), false), gbc);
            
            // Assigned User
            gbc.gridx = 0; gbc.gridy = 7;
            detailsPanel.add(createLabel("Assigned to:", true), gbc);
            gbc.gridx = 1;
            detailsPanel.add(createLabel(task.getAssignedUser(), false), gbc);
            
            // Close Button
            JButton closeButton = new JButton("Close");
            closeButton.setFont(new Font("Arial", Font.BOLD, 12));
            closeButton.setBackground(new Color(70, 130, 180));
            closeButton.setForeground(Color.WHITE);
            closeButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            closeButton.setFocusPainted(false);
            closeButton.addActionListener(e -> dispose());
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(closeButton);
            
            add(titleLabel, BorderLayout.NORTH);
            add(detailsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private JLabel createLabel(String text, boolean isBold) {
            JLabel label = new JLabel(text);
            if (isBold) {
                label.setFont(new Font("Arial", Font.BOLD, 12));
                label.setForeground(new Color(70, 130, 180));
            } else {
                label.setFont(new Font("Arial", Font.PLAIN, 12));
            }
            return label;
        }
    }
    
    // History Dialog
    class HistoryDialog extends JDialog {
        private ArrayList<HistoryStack.HistoryEntry> history;
        
        public HistoryDialog(PersonalOrganizer parent, ArrayList<HistoryStack.HistoryEntry> history) {
            super(parent, "Task History", true);
            this.history = history;
            
            initializeComponents();
            getContentPane().setBackground(new Color(240, 248, 255));
            setSize(600, 400);
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            setLayout(new BorderLayout());
            
            // Header
            JLabel titleLabel = new JLabel(" Task History", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(70, 130, 180));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            // History List
            DefaultListModel<String> listModel = new DefaultListModel<>();
            
            if (history.isEmpty()) {
                listModel.addElement("No history available");
            } else {
                for (int i = 0; i < history.size(); i++) {
                    HistoryStack.HistoryEntry entry = history.get(i);
                    listModel.addElement(String.format("%d. %s", i + 1, entry.toString()));
                }
            }
            
            JList<String> historyList = new JList<>(listModel);
            historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
            historyList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JScrollPane scrollPane = new JScrollPane(historyList);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
            
            // Close Button
            JButton closeButton = new JButton("Close");
            closeButton.setFont(new Font("Arial", Font.BOLD, 12));
            closeButton.setBackground(new Color(70, 130, 180));
            closeButton.setForeground(Color.WHITE);
            closeButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            closeButton.setFocusPainted(false);
            closeButton.addActionListener(e -> dispose());
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(closeButton);
            
            add(titleLabel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
    }
    
    // Statistics Dialog
    class StatisticsDialog extends JDialog {
        private TaskManager.TaskStatistics stats;
        private ArrayList<Task> tasks;
        
        public StatisticsDialog(PersonalOrganizer parent, TaskManager.TaskStatistics stats, ArrayList<Task> tasks) {
            super(parent, "Task Statistics", true);
            this.stats = stats;
            this.tasks = tasks;
            
            initializeComponents();
            getContentPane().setBackground(new Color(240, 248, 255));
            setSize(500, 400);
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            setLayout(new BorderLayout());
            
            // Header
            JLabel titleLabel = new JLabel(" Task Statistics", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(new Color(70, 130, 180));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            // Statistics Panel
            JPanel statsPanel = new JPanel(new GridLayout(0, 2, 20, 15));
            statsPanel.setBackground(new Color(250, 250, 250));
            statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
            
            // Overall Statistics
            statsPanel.add(createStatCard("Total Tasks", String.valueOf(stats.total), new Color(70, 130, 180)));
            statsPanel.add(createStatCard("Pending Tasks", String.valueOf(stats.pending), new Color(255, 193, 99)));
            statsPanel.add(createStatCard("Completed Tasks", String.valueOf(stats.done), new Color(60, 179, 113)));
            statsPanel.add(createStatCard("Overdue Tasks", String.valueOf(stats.overdue), new Color(220, 20, 60)));
            
            // Priority Statistics
            statsPanel.add(createStatCard("High Priority", String.valueOf(stats.high), new Color(255, 99, 99)));
            statsPanel.add(createStatCard("Medium Priority", String.valueOf(stats.medium), new Color(255, 193, 99)));
            statsPanel.add(createStatCard("Low Priority", String.valueOf(stats.low), new Color(99, 255, 99)));
            
            // Completion Rate
            double completionRate = stats.total > 0 ? (double) stats.done / stats.total * 100 : 0;
            statsPanel.add(createStatCard("Completion Rate", String.format("%.1f%%", completionRate), new Color(138, 43, 226)));
            
            // Close Button
            JButton closeButton = new JButton("Close");
            closeButton.setFont(new Font("Arial", Font.BOLD, 12));
            closeButton.setBackground(new Color(70, 130, 180));
            closeButton.setForeground(Color.WHITE);
            closeButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            closeButton.setFocusPainted(false);
            closeButton.addActionListener(e -> dispose());
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(closeButton);
            
            add(titleLabel, BorderLayout.NORTH);
            add(statsPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private JPanel createStatCard(String title, String value, Color color) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(color);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
            titleLabel.setForeground(Color.WHITE);
            
            JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
            valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
            valueLabel.setForeground(Color.WHITE);
            
            card.add(titleLabel, BorderLayout.NORTH);
            card.add(valueLabel, BorderLayout.CENTER);
            
            return card;
        }
    }
    
    // Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PersonalOrganizer();
        });
    }
}
