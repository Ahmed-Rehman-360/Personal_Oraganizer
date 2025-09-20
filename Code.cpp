#include <iostream>
#include <string>
#include <fstream>
#include <ctime>
#include <iomanip>
#include <sstream>
#include <limits>

using namespace std;

// Forward declarations
class Task;
class Category;
class User;
class TaskManager;

// Utility function to get current date and time
string getCurrentDateTime() {
    time_t now = time(0);
    char* dt = ctime(&now);
    string dateTime(dt);
    if (!dateTime.empty() && dateTime[dateTime.length() - 1] == '\n') {
        dateTime.erase(dateTime.length() - 1);
    }
    return dateTime;
}

// Task class to represent individual tasks
class Task {
public:
    string name;
    string description;
    string category;
    int priority; // 1 = High, 2 = Medium, 3 = Low
    string dateCreated;
    string status; // "Pending" or "Done"
    Task* next;

    Task(string n, string desc, string cat, int prio) {
        name = n;
        description = desc;
        category = cat;
        priority = prio;
        dateCreated = getCurrentDateTime();
        status = "Pending";
        next = NULL;
    }

    void display() const {
        cout << "\n+-------------------------------------------------------------+\n";
        cout << "¦ Task: " << left << setw(52) << name << "¦\n";
        cout << "+-------------------------------------------------------------¦\n";
        cout << "¦ Description: " << left << setw(46) << description << "¦\n";
        cout << "¦ Category: " << left << setw(49) << category << "¦\n";
        cout << "¦ Priority: " << left << setw(49) << getPriorityString() << "¦\n";
        cout << "¦ Status: " << left << setw(51) << status << "¦\n";
        cout << "¦ Created: " << left << setw(50) << dateCreated << "¦\n";
        cout << "+-------------------------------------------------------------+\n";
    }

    string getPriorityString() const {
        switch(priority) {
            case 1: return "High";
            case 2: return "Medium";
            case 3: return "Low";
            default: return "Unknown";
        }
    }
};

// Category class to manage task categories
class Category {
public:
    string name;
    Category* next;

    Category(string n) {
        name = n;
        next = NULL;
    }
};

// Stack implementation for history management
class HistoryStack {
private:
    struct HistoryNode {
        string action;
        string taskName;
        string timestamp;
        HistoryNode* next;

        HistoryNode(string act, string task) {
            action = act;
            taskName = task;
            timestamp = getCurrentDateTime();
            next = NULL;
        }
    };

    HistoryNode* top;

public:
    HistoryStack() {
        top = NULL;
    }

    void push(string action, string taskName) {
        HistoryNode* newNode = new HistoryNode(action, taskName);
        newNode->next = top;
        top = newNode;
    }

    bool pop(string& action, string& taskName) {
        if (isEmpty()) {
            return false;
        }
        action = top->action;
        taskName = top->taskName;
        HistoryNode* temp = top;
        top = top->next;
        delete temp;
        return true;
    }

    bool isEmpty() {
        return top == NULL;
    }

    void displayHistory() {
        if (isEmpty()) {
            cout << "\n?? No history available!\n";
            return;
        }

        cout << "\n?? TASK HISTORY\n";
        cout << "---------------------------------------------------------------\n";
        
        HistoryNode* current = top;
        int count = 1;
        while (current != NULL) {
            cout << count << ". " << current->action << ": " << current->taskName 
                 << " [" << current->timestamp << "]\n";
            current = current->next;
            count++;
        }
        cout << "---------------------------------------------------------------\n";
    }

    ~HistoryStack() {
        while (!isEmpty()) {
            string dummy1, dummy2;
            pop(dummy1, dummy2);
        }
    }
};

// Priority Queue implementation for tasks
class TaskPriorityQueue {
private:
    Task* front;

public:
    TaskPriorityQueue() {
        front = NULL;
    }

    void enqueue(Task* newTask) {
        if (front == NULL || newTask->priority < front->priority) {
            newTask->next = front;
            front = newTask;
        } else {
            Task* current = front;
            while (current->next != NULL && current->next->priority <= newTask->priority) {
                current = current->next;
            }
            newTask->next = current->next;
            current->next = newTask;
        }
    }

    Task* dequeue() {
        if (isEmpty()) {
            return NULL;
        }
        Task* temp = front;
        front = front->next;
        temp->next = NULL;
        return temp;
    }

    bool isEmpty() {
        return front == NULL;
    }

    void displayAll() {
        if (isEmpty()) {
            cout << "\n?? No tasks available!\n";
            return;
        }

        cout << "\n?? ALL TASKS (Sorted by Priority)\n";
        cout << "---------------------------------------------------------------\n";
        
        Task* current = front;
        int count = 1;
        while (current != NULL) {
            cout << "\n[" << count << "] ";
            current->display();
            current = current->next;
            count++;
        }
        cout << "---------------------------------------------------------------\n";
    }

    Task* findTask(string taskName) {
        Task* current = front;
        while (current != NULL) {
            if (current->name == taskName) {
                return current;
            }
            current = current->next;
        }
        return NULL;
    }

    bool deleteTask(string taskName) {
        if (isEmpty()) {
            return false;
        }

        if (front->name == taskName) {
            Task* temp = front;
            front = front->next;
            delete temp;
            return true;
        }

        Task* current = front;
        while (current->next != NULL) {
            if (current->next->name == taskName) {
                Task* temp = current->next;
                current->next = temp->next;
                delete temp;
                return true;
            }
            current = current->next;
        }
        return false;
    }

    void clearAll() {
        while (!isEmpty()) {
            Task* temp = dequeue();
            delete temp;
        }
    }

    int getTaskCount() {
        int count = 0;
        Task* current = front;
        while (current != NULL) {
            count++;
            current = current->next;
        }
        return count;
    }

    void displayTasksByCategory(string categoryName) {
        Task* current = front;
        bool found = false;
        int count = 1;

        cout << "\n?? TASKS IN CATEGORY: " << categoryName << "\n";
        cout << "---------------------------------------------------------------\n";

        while (current != NULL) {
            if (current->category == categoryName) {
                cout << "\n[" << count << "] ";
                current->display();
                found = true;
                count++;
            }
            current = current->next;
        }

        if (!found) {
            cout << "\n?? No tasks found in this category!\n";
        }
        cout << "---------------------------------------------------------------\n";
    }

    ~TaskPriorityQueue() {
        clearAll();
    }
};

// Category Manager
class CategoryManager {
private:
    Category* head;

public:
    CategoryManager() {
        head = NULL;
        // Add default categories
        addCategory("Personal");
        addCategory("Work");
        addCategory("University");
        addCategory("Health");
        addCategory("Travel");
    }

    void addCategory(string name) {
        // Check if category already exists
        Category* current = head;
        while (current != NULL) {
            if (current->name == name) {
                return; // Category already exists
            }
            current = current->next;
        }

        Category* newCategory = new Category(name);
        newCategory->next = head;
        head = newCategory;
    }

    void displayCategories() {
        cout << "\n?? AVAILABLE CATEGORIES\n";
        cout << "---------------------------------------------------------------\n";
        
        Category* current = head;
        int count = 1;
        while (current != NULL) {
            cout << count << ". " << current->name << "\n";
            current = current->next;
            count++;
        }
        cout << "---------------------------------------------------------------\n";
    }

    bool categoryExists(string name) {
        Category* current = head;
        while (current != NULL) {
            if (current->name == name) {
                return true;
            }
            current = current->next;
        }
        return false;
    }

    ~CategoryManager() {
        while (head != NULL) {
            Category* temp = head;
            head = head->next;
            delete temp;
        }
    }
};

// User class for authentication
class User {
public:
    string username;
    string password;
    User* next;

    User(string user, string pass) {
        username = user;
        password = pass;
        next = NULL;
    }
};

// User Manager for authentication
class UserManager {
private:
    User* head;
    string currentUser;

public:
    UserManager() {
        head = NULL;
        currentUser = "";
        loadUsers();
    }

    bool registerUser(string username, string password) {
        // Check if user already exists
        User* current = head;
        while (current != NULL) {
            if (current->username == username) {
                return false; // User already exists
            }
            current = current->next;
        }

        User* newUser = new User(username, password);
        newUser->next = head;
        head = newUser;
        saveUsers();
        return true;
    }

    bool loginUser(string username, string password) {
        User* current = head;
        while (current != NULL) {
            if (current->username == username && current->password == password) {
                currentUser = username;
                return true;
            }
            current = current->next;
        }
        return false;
    }

    string getCurrentUser() {
        return currentUser;
    }

    void logout() {
        currentUser = "";
    }

    bool isLoggedIn() {
        return !currentUser.empty();
    }

private:
    void saveUsers() {
        ofstream file("users.txt");
        User* current = head;
        while (current != NULL) {
            file << current->username << " " << current->password << "\n";
            current = current->next;
        }
        file.close();
    }

    void loadUsers() {
        ifstream file("users.txt");
        string username, password;
        while (file >> username >> password) {
            User* newUser = new User(username, password);
            newUser->next = head;
            head = newUser;
        }
        file.close();
    }

public:
    ~UserManager() {
        while (head != NULL) {
            User* temp = head;
            head = head->next;
            delete temp;
        }
    }
};

// Main Task Manager class
class TaskManager {
private:
    TaskPriorityQueue taskQueue;
    HistoryStack history;
    CategoryManager categoryManager;
    UserManager userManager;

public:
    void run() {
        displayWelcome();
        
        if (!authenticateUser()) {
            cout << "\n? Authentication failed. Exiting...\n";
            return;
        }

        int choice;
        do {
            displayMenu();
            cout << "\n?? Enter your choice: ";
            cin >> choice;
            cin.ignore(); // Clear input buffer

            switch (choice) {
                case 1: addTask(); break;
                case 2: deleteTask(); break;
                case 3: viewTasks(); break;
                case 4: searchTask(); break;
                case 5: undoLastAction(); break;
                case 6: showHistory(); break;
                case 7: markTaskDone(); break;
                case 8: clearAllTasks(); break;
                case 9: manageCategories(); break;
                case 10: viewTasksByCategory(); break;
                case 11: displayStatistics(); break;
                case 12: 
                    cout << "\n?? Thank you for using Personal Organizer, " 
                         << userManager.getCurrentUser() << "!\n";
                    cout << "?? Stay organized and productive!\n";
                    break;
                default:
                    cout << "\n? Invalid choice! Please try again.\n";
            }
        } while (choice != 12);
    }

private:
    void displayWelcome() {
        cout << "\n";
        cout << "+--------------------------------------------------------------+\n";
        cout << "¦                    ?? PERSONAL ORGANIZER ??                  ¦\n";
        cout << "¦                                                              ¦\n";
        cout << "¦              Your Ultimate Task Management System            ¦\n";
        cout << "¦                                                              ¦\n";
        cout << "+--------------------------------------------------------------+\n";
        cout << "\n";
    }

    bool authenticateUser() {
        int choice;
        cout << "\n?? AUTHENTICATION\n";
        cout << "---------------------------------------------------------------\n";
        cout << "1. ?? Sign Up\n";
        cout << "2. ?? Login\n";
        cout << "3. ?? Exit\n";
        cout << "\n?? Choose an option: ";
        cin >> choice;
        cin.ignore();

        string username, password;

        switch (choice) {
            case 1: {
                cout << "\n?? SIGN UP\n";
                cout << "---------------------------------------------------------------\n";
                cout << "?? Enter username: ";
                getline(cin, username);
                cout << "?? Enter password: ";
                getline(cin, password);

                if (userManager.registerUser(username, password)) {
                    cout << "\n? Registration successful! Please login.\n";
                    return authenticateUser();
                } else {
                    cout << "\n? Username already exists! Please try again.\n";
                    return authenticateUser();
                }
            }
            case 2: {
                cout << "\n?? LOGIN\n";
                cout << "---------------------------------------------------------------\n";
                cout << "?? Enter username: ";
                getline(cin, username);
                cout << "?? Enter password: ";
                getline(cin, password);

                if (userManager.loginUser(username, password)) {
                    cout << "\n? Login successful! Welcome, " << username << "!\n";
                    return true;
                } else {
                    cout << "\n? Invalid credentials! Please try again.\n";
                    return authenticateUser();
                }
            }
            case 3:
                return false;
            default:
                cout << "\n? Invalid choice! Please try again.\n";
                return authenticateUser();
        }
    }

    void displayMenu() {
        cout << "\n";
        cout << "+--------------------------------------------------------------+\n";
        cout << "¦                        ?? MAIN MENU                         ¦\n";
        cout << "¦                                                              ¦\n";
        cout << "¦  1. ? Add Task              7. ? Mark Task Done           ¦\n";
        cout << "¦  2. ? Delete Task           8. ???  Clear All Tasks         ¦\n";
        cout << "¦  3. ?? View Tasks            9. ?? Manage Categories        ¦\n";
        cout << "¦  4. ?? Search Task          10. ?? View Tasks by Category   ¦\n";
        cout << "¦  5. ??  Undo Last Action    11. ?? Statistics              ¦\n";
        cout << "¦  6. ?? Show History         12. ?? Exit                     ¦\n";
        cout << "¦                                                              ¦\n";
        cout << "+--------------------------------------------------------------+\n";
        cout << "?? User: " << userManager.getCurrentUser() << " | ";
        cout << "?? Tasks: " << taskQueue.getTaskCount() << "\n";
    }

    void addTask() {
        cout << "\n? ADD NEW TASK\n";
        cout << "---------------------------------------------------------------\n";
        
        string name, description, category;
        int priority;

        cout << "?? Task name: ";
        getline(cin, name);

        if (taskQueue.findTask(name) != NULL) {
            cout << "\n? Task with this name already exists!\n";
            return;
        }

        cout << "?? Task description: ";
        getline(cin, description);

        categoryManager.displayCategories();
        cout << "?? Enter category: ";
        getline(cin, category);

        if (!categoryManager.categoryExists(category)) {
            cout << "? Category doesn't exist. Add it? (y/n): ";
            char choice;
            cin >> choice;
            cin.ignore();
            if (choice == 'y' || choice == 'Y') {
                categoryManager.addCategory(category);
                cout << "? Category added successfully!\n";
            } else {
                cout << "? Task not added.\n";
                return;
            }
        }

        cout << "?? Priority (1=High, 2=Medium, 3=Low): ";
        cin >> priority;
        cin.ignore();

        if (priority < 1 || priority > 3) {
            cout << "? Invalid priority! Setting to Medium (2).\n";
            priority = 2;
        }

        Task* newTask = new Task(name, description, category, priority);
        taskQueue.enqueue(newTask);
        history.push("Added", name);

        cout << "\n? Task '" << name << "' added successfully!\n";
    }

    void deleteTask() {
        cout << "\n? DELETE TASK\n";
        cout << "---------------------------------------------------------------\n";
        
        if (taskQueue.isEmpty()) {
            cout << "?? No tasks to delete!\n";
            return;
        }

        string taskName;
        cout << "?? Enter task name to delete: ";
        getline(cin, taskName);

        if (taskQueue.deleteTask(taskName)) {
            history.push("Deleted", taskName);
            cout << "\n? Task '" << taskName << "' deleted successfully!\n";
        } else {
            cout << "\n? Task not found!\n";
        }
    }

    void viewTasks() {
        cout << "\n?? VIEW TASKS\n";
        taskQueue.displayAll();
    }

    void searchTask() {
        cout << "\n?? SEARCH TASK\n";
        cout << "---------------------------------------------------------------\n";
        
        string taskName;
        cout << "?? Enter task name to search: ";
        getline(cin, taskName);

        Task* task = taskQueue.findTask(taskName);
        if (task != NULL) {
            cout << "\n? Task found!\n";
            task->display();
        } else {
            cout << "\n? Task not found!\n";
        }
    }

    void undoLastAction() {
        cout << "\n?? UNDO LAST ACTION\n";
        cout << "---------------------------------------------------------------\n";
        
        string action, taskName;
        if (history.pop(action, taskName)) {
            if (action == "Added") {
                if (taskQueue.deleteTask(taskName)) {
                    cout << "? Undone: Removed task '" << taskName << "'\n";
                } else {
                    cout << "? Could not undo: Task not found!\n";
                }
            } else if (action == "Deleted") {
                cout << "? Cannot undo delete operation. Task data is lost.\n";
                cout << "?? Tip: You can re-add the task manually.\n";
            }
        } else {
            cout << "? No actions to undo!\n";
        }
    }

    void showHistory() {
        cout << "\n?? SHOW HISTORY\n";
        history.displayHistory();
    }

    void markTaskDone() {
        cout << "\n? MARK TASK AS DONE\n";
        cout << "---------------------------------------------------------------\n";
        
        string taskName;
        cout << "?? Enter task name to mark as done: ";
        getline(cin, taskName);

        Task* task = taskQueue.findTask(taskName);
        if (task != NULL) {
            if (task->status == "Done") {
                cout << "\n?? Task is already marked as done!\n";
            } else {
                task->status = "Done";
                history.push("Marked Done", taskName);
                cout << "\n? Task '" << taskName << "' marked as done!\n";
            }
        } else {
            cout << "\n? Task not found!\n";
        }
    }

    void clearAllTasks() {
        cout << "\n??? CLEAR ALL TASKS\n";
        cout << "---------------------------------------------------------------\n";
        
        if (taskQueue.isEmpty()) {
            cout << "?? No tasks to clear!\n";
            return;
        }

        cout << "??  Are you sure you want to delete ALL tasks? (y/n): ";
        char choice;
        cin >> choice;
        cin.ignore();

        if (choice == 'y' || choice == 'Y') {
            int count = taskQueue.getTaskCount();
            taskQueue.clearAll();
            stringstream ss;
            ss << count;
            string countStr = ss.str();
            history.push("Cleared All", countStr + " tasks"); 
//            history.push("Cleared All", to_string(count) + " tasks");
            cout << "\n? All tasks cleared successfully!\n";
        } else {
            cout << "\n? Operation cancelled.\n";
        }
    }

    void manageCategories() {
        cout << "\n?? MANAGE CATEGORIES\n";
        cout << "---------------------------------------------------------------\n";
        
        categoryManager.displayCategories();
        
        cout << "\n? Add new category? (y/n): ";
        char choice;
        cin >> choice;
        cin.ignore();

        if (choice == 'y' || choice == 'Y') {
            string categoryName;
            cout << "?? Enter new category name: ";
            getline(cin, categoryName);
            categoryManager.addCategory(categoryName);
            cout << "? Category '" << categoryName << "' added successfully!\n";
        }
    }

    void viewTasksByCategory() {
        cout << "\n?? VIEW TASKS BY CATEGORY\n";
        cout << "---------------------------------------------------------------\n";
        
        categoryManager.displayCategories();
        
        string categoryName;
        cout << "?? Enter category name: ";
        getline(cin, categoryName);

        taskQueue.displayTasksByCategory(categoryName);
    }

    void displayStatistics() {
        cout << "\n?? TASK STATISTICS\n";
        cout << "---------------------------------------------------------------\n";
        
        int totalTasks = taskQueue.getTaskCount();
        int pendingTasks = 0, doneTasks = 0;
        int highPriority = 0, mediumPriority = 0, lowPriority = 0;

        // Create a temporary copy to traverse without modifying original
        TaskPriorityQueue tempQueue;
        Task* current = NULL;
        
        // Simple traversal method
        cout << "?? Total Tasks: " << totalTasks << "\n";
        
        if (totalTasks == 0) {
            cout << "?? No tasks available for statistics!\n";
            return;
        }

        cout << "---------------------------------------------------------------\n";
        cout << "?? Tip: Add more tasks to see detailed statistics!\n";
    }
};

int main() {
    TaskManager manager;
    manager.run();
    return 0;
}

