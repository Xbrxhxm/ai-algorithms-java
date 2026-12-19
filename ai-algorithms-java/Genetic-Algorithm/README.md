# Genetic Algorithm — Text Reconstruction

A Java graphical application that demonstrates an evolutionary algorithm by generating candidate strings and evolving them toward a target text.

## Main concepts

- **Individual / chromosome:** a candidate string composed of characters from a predefined character set.
- **Population:** a collection of candidate individuals.
- **Fitness:** evaluates character overlap with the target and gives additional credit to characters in the correct positions.
- **Selection:** roulette-wheel selection, where individuals with higher fitness have a greater chance of being selected.
- **Crossover:** combines two parent strings at a midpoint to produce offspring.
- **Mutation:** each gene has a small probability of being replaced with another allowed character.

## Source files

- `Individuo.java` — candidate chromosome, fitness calculation and random character generation.
- `Poblacion.java` — population initialization, parent selection, crossover, mutation and generation replacement.
- `AlgoritmoGeneticoGUI.java` — graphical application and user interaction.

## Requirements and execution

- Java JDK.
- A desktop environment capable of displaying Java Swing windows.

Open the `Genetic-Algorithm` folder as a Java project in an IDE and run the main class in `AlgoritmoGeneticoGUI.java`.

This project is an academic demonstration of a genetic algorithm. Its fitness function and allowed character set are specific to the text-reconstruction exercise.
