# K-Nearest Neighbors (KNN) — Java

Interactive educational implementation of the **K-Nearest Neighbors (KNN)** classification algorithm. The application was developed in Java and includes a Swing interface with two visual representations: a 2D plane and an interactive 3D scene.

> This is an academic implementation. The classifier and distance calculations are implemented directly in Java rather than delegated to a machine-learning framework.

## Features

- KNN classification implemented directly in Java.
- Five selectable distance metrics: Euclidean, Manhattan, Chebyshev, Minkowski and Cosine.
- Configurable number of generated points, classes and K neighbors.
- Randomly generated reference points grouped around randomly selected class centers.
- Manual insertion of query points in either the 2D or 3D view.
- Display of the predicted class and the nearest neighbors with their distances.
- Visual highlighting of query points and selected neighbors.
- 3D scene rotation and zoom.

## Screenshots

### 2D view

![KNN 2D view](docs/images/knn-vista-2d.png)

### 3D view

![KNN 3D view](docs/images/knn-vista-3d.png)

## How the classifier works

For each manually inserted point, the application:

1. Calculates its distance to every generated reference point using the selected metric.
2. Sorts the reference points from the smallest distance to the largest.
3. Selects the first `K` neighbors (or all available reference points if fewer than `K` exist).
4. Counts the class labels among those neighbors.
5. Assigns the class with the highest vote count to the manually inserted point.

The implementation uses **majority voting**; votes are not weighted by distance. If two classes tie, the current implementation keeps the first class encountered while iterating the vote map.

## Distance metrics

All calculations use the three coordinates `(x, y, z)`. Let the coordinate differences between two points be `dx`, `dy` and `dz`.

| Metric | Formula / description |
|---|---|
| Euclidean | `sqrt(dx² + dy² + dz²)` |
| Manhattan | `abs(dx) + abs(dy) + abs(dz)` |
| Chebyshev | `max(abs(dx), abs(dy), abs(dz))` |
| Minkowski | `(abs(dx)^p + abs(dy)^p + abs(dz)^p)^(1/p)`, with integer `p >= 1` |
| Cosine distance | `1 - (A · B) / (||A|| ||B||)` |

For cosine distance, the implementation returns `1.0` if either vector has zero magnitude.

## Synthetic data generation and limitations

The 3D reference data is generated around a randomly selected center for each class. Each class is represented by a spherical region with a fixed radius. The generated points are randomly positioned inside those spheres.

The 2D view displays the same generated point data on the X-Y plane; it is a two-dimensional projection of the 3D coordinates, rather than a separate circle-based data-generation process in the current source files.

The requested number of points is divided evenly using integer division: each class receives `cantidad / numClases` points. Therefore, the actual number can be lower than requested when the total is not divisible by the number of classes. For example, requesting 100 points across 3 classes produces 99 points.

These choices simplified the original development and made the generated classes easier to visualize. They also constrain the generated datasets: class regions have the same radius and receive the same number of points, and their spatial distributions follow the selected spherical generation process.

Possible future extensions (not implemented) include:

- Allowing an independent number of points for each class.
- Supporting configurable class-region sizes and shapes.
- Generating overlapping or non-spherical class distributions.
- Adding independent 2D circular data generation and external datasets.

## Project structure

```text
KNN/
├── knn.java                  # Main Swing window and UI event handling
├── PlanoKnn.java             # Point model, data generation and KNN classification
├── MetricasDeDistancia.java  # Distance metric interface and implementations
├── Plano2D.java              # Swing 2D visualization and manual point input
├── Visualizador3D.java       # JavaFX 3D scene and interaction
└── docs/images/              # Application screenshots
```

## Requirements and execution

- JDK 16 or later (the source uses `Stream.toList()`).
- JavaFX, including the Swing integration module (`javafx.swing`).
- JavaFX controls and graphics modules used by the 3D scene.
- A desktop environment capable of displaying Swing and JavaFX windows.

The project combines **Swing** for the main application and 2D panel with **JavaFX** for the 3D visualization. JavaFX is not bundled with most modern JDK distributions and may need to be installed and configured separately.

To run from IntelliJ IDEA:

1. Open the `KNN` folder as a Java project.
2. Configure a JDK 16+ SDK.
3. Add a compatible JavaFX SDK to the project/module configuration.
4. Make the `javafx.controls`, `javafx.graphics` and `javafx.swing` modules available to the run configuration.
5. Run the `main` method in `knn.java`.

The exact VM options depend on the JavaFX SDK installation. A typical modular JavaFX run configuration uses a module path pointing to the JavaFX `lib` directory and adds the modules listed above.

## Main controls

- **Número de Puntos:** requested amount of generated reference points.
- **Número de Clases:** number of reference classes.
- **Valor de K:** number of nearest neighbors used for voting.
- **Métrica de Distancia:** selects the distance calculation. Minkowski additionally uses its `p` parameter.
- **Coordenada Z (Modo Manual):** Z coordinate used for points inserted in the 3D view.
- **Generar Puntos:** creates the reference dataset.
- **Modo Manual:** enables insertion in the currently selected view.
- **Clasificar Puntos:** classifies all manually inserted points.
- **Limpiar Todo:** clears points and results.
- **Ver en 2D / Ver en 3D:** switches the visualization.

## Implementation notes

- Generated points are reference examples and retain their assigned class.
- Manually inserted points are query points and start without a class (`-1`).
- The 2D view maps screen coordinates to model coordinates with the origin at the panel center; manually inserted 2D points use `Z = 0`.
- The 3D view uses JavaFX spheres and supports mouse rotation and scroll zoom.
- The 2D panel converts JavaFX colors to AWT colors for Swing rendering.

## Scope

This repository preserves the academic implementation. The documentation describes the existing behavior and known limitations; it does not present the project as a production-ready ML library.
