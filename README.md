# Sudoku Solver (Java)

A simple Sudoku game implemented in Java using the Swing GUI toolkit. This project features an interactive grid, a solving algorithm, input validation, and random puzzle generation.

## Features

*   **Interactive GUI:** A graphical user interface built with Java Swing.
*   **9x9 Grid:**  Allows users to input numbers into a standard 9x9 Sudoku grid.
*   **Input Validation:** Enforces that only digits (1-9) can be entered into the grid.
*   **Solving Algorithm:** Implements a backtracking algorithm to solve Sudoku puzzles automatically.
*   **Random Puzzle Generation:**  Provides a selection of pre-defined Sudoku puzzles that can be loaded randomly.
*   **Game Controls:**  Buttons for solving, resetting to the initial state, clearing the entire board, and loading a random puzzle.

## Getting Started

These instructions will get you a copy of the project up and running on your local machine.

### Prerequisites

*   **Java Development Kit (JDK):** You need to have a JDK installed. It's recommended to use Java 8 or later. You can download it from [Oracle's website](https://www.oracle.com/java/technologies/javase-downloads.html) or use an open-source distribution like [OpenJDK](https://openjdk.java.net/).
*   **(Optional) Integrated Development Environment (IDE):**  While not strictly required, using an IDE like [IntelliJ IDEA](https://www.jetbrains.com/idea/), [Eclipse](https://www.eclipse.org/), or [NetBeans](https://netbeans.apache.org/) will make development and running the project much easier.

### Building and Running the Game

1.  **Clone the repository:**

    ```
    git clone https://github.com/YourUsername/YourRepositoryName.git
    ```

    Replace `YourUsername` with your GitHub username and `YourRepositoryName` with the name of your repository.

2.  **Navigate to the project directory:**

    ```
    cd YourRepositoryName
    ```

3.  **Compile the Java code:**

    ```
    javac com/arnavjot/SudokuGUI.java
    ```

    (Make sure you are in the root directory of the project, *containing* the `com` directory. If compilation fails, check your `CLASSPATH` environment variable.)

4.  **Run the game:**

    ```
    java com.arnavjot.SudokuGUI
    ```

    This will launch the Sudoku game window.

### Running with an IDE (Recommended)

1.  **Import the project:**  Open your IDE and import the project as a Java project from the directory where you cloned the repository.
2.  **Set the source folder:** Ensure that the IDE recognizes the `com` directory (or its parent) as the source folder.
3.  **Run SudokuGUI.java:**  Right-click on the `SudokuGUI.java` file in your IDE and select "Run" or "Run As Java Application".

## Usage

*   **Entering Numbers:** Click on the empty cells in the grid and type in digits from 1 to 9. The input is validated to prevent entering invalid characters.
*   **Solve:** Click the "Solve" button to automatically solve the Sudoku puzzle using the backtracking algorithm.  If there is no solution, an error message will be displayed.
*   **Reset:** Click the "Reset" button to restore the puzzle to its initial state.
*   **Clear:** Click the "Clear" button to remove all numbers from the grid, allowing you to start with a blank board.
*   **Random Puzzle:** Click the "Random Puzzle" button to load a new, pre-defined Sudoku puzzle.

## Code Structure

*   `SudokuGUI.java`:  The main class that creates the GUI, handles user interaction, and implements the Sudoku solving logic.
*   `DigitFilter`: (Inner class) A `DocumentFilter` used to restrict input in the `JTextField`s to only digits 1-9.
  
## Sample Screenshots

* **Unsolved Sudoku**
  
![image](https://github.com/user-attachments/assets/97dd48fe-9be7-4bf6-b0bd-d9171b4d5349)

* **Solved Sudoku**

![image](https://github.com/user-attachments/assets/bc8b7953-fa5c-4b45-a4ea-332191f3cb3a)


## Contributing

Contributions are welcome! If you'd like to contribute to this project, please follow these steps:

1.  Fork the repository.
2.  Create a new branch for your feature or bug fix.
3.  Make your changes and commit them with descriptive commit messages.
4.  Push your changes to your forked repository.
5.  Submit a pull request.

## Future Enhancements

*   Implement a more robust puzzle generation algorithm to create Sudoku puzzles with varying difficulty levels.
*   Add a difficulty selection option.
*   Implement a timer to track the time taken to solve a puzzle.
*   Improve the GUI with better styling and user experience.
*   Add the ability to save and load puzzles.

## License

This project is licensed under the [MIT License](LICENSE) - see the `LICENSE` file for details. 

## Acknowledgments

*   Inspiration from various Sudoku implementations.
*   Uses the Java Swing library for GUI development.

