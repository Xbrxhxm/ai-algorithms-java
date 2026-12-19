# N-Queens — Genetic Algorithm in Java

A graphical Java implementation that uses a genetic algorithm to search for arrangements of N queens on an N × N chessboard without attacking one another.

## Representation: one queen per row and column

The key design choice is the chromosome representation in `Individuo.java`:

- The array index represents a **row**.
- The value stored at that index represents the queen's **column** in that row.
- The initial individual is created by shuffling the integers from `0` to `N - 1`.

Because the array is a permutation, every row has exactly one queen (one array entry per row), and every column appears exactly once (no repeated values). Therefore, row and column conflicts are impossible by construction. The fitness calculation only needs to count diagonal conflicts:

`abs(row1 - row2) == abs(column1 - column2)`

This representation reduces the number of constraints that must be checked during fitness evaluation. It does **not** change the pairwise-check asymptotic complexity: the implementation still examines pairs of queens, up to `N(N - 1) / 2` pairs. It avoids spending those checks on row and column conflicts because the representation already guarantees they cannot occur.

The same permutation property is preserved by the implementation's operators: mutation swaps two array values, and crossover copies a prefix from one parent then fills the remaining positions with unused values from the other parent.

## Genetic algorithm

- **Population initialization:** creates individuals using shuffled permutations.
- **Fitness:** starts from the total number of queen pairs and subtracts the number of diagonal conflicts. The maximum fitness is `N(N - 1) / 2`.
- **Selection:** selects the best of three randomly chosen individuals (tournament selection).
- **Crossover:** combines parent permutations using a cut point and fills remaining positions with values not already present.
- **Mutation:** swaps two positions with a configured probability.
- **Elitism:** retains the two best individuals when creating the next generation.
- **Stopping condition:** stops when an individual reaches the maximum fitness or the generation limit is reached.

## Source files

- `Individuo.java` — permutation representation, fitness calculation and swap mutation.
- `AlgoritmoGenetico.java` — population evolution, tournament selection, crossover, elitism and generation callback.
- `ReinaAGUI.java` — graphical interface and algorithm execution controls.
- `TableroPanel.java` — chessboard and queen rendering.

## Interface parameters

The graphical interface exposes the board size (`N`), population size and maximum number of generations, and displays progress and the best individuals during execution.

## Requirements and execution

- Java JDK.
- A desktop environment capable of displaying Java Swing windows.

Open the `N-Queens` folder as a Java project in an IDE and run the main class in `ReinaAGUI.java`.

This is an academic genetic-algorithm implementation. Its search is stochastic, so reaching a solution can depend on the selected parameters and random initialization.
