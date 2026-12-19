# AI Algorithms in Java

A collection of academic projects implementing classical artificial intelligence and machine-learning algorithms directly in Java. The projects include graphical interfaces that make their behavior and results easier to explore.

These implementations were developed as university coursework. The repository preserves the original algorithmic approaches and application behavior; documentation is provided to explain the design, parameters, and limitations.

## Projects

| Project | Description | Main concepts |
|---|---|---|
| [K-Nearest Neighbors (KNN)](KNN/README.md) | Interactive classification with 2D and 3D visualization. | Distance metrics, nearest-neighbor search, majority voting |
| [K-Means](KMeans/README.md) | Interactive clustering on a Cartesian plane. | Centroids, distance-based grouping, iterative clustering |
| [Genetic Algorithm — Text Reconstruction](Genetic-Algorithm/README.md) | Evolves candidate strings toward a target string. | Population, fitness, roulette-wheel selection, crossover, mutation |
| [N-Queens](N-Queens/README.md) | Uses a genetic algorithm to search for a valid N-Queens arrangement. | Permutation representation, fitness, selection, crossover, mutation |

## Technology

- Java
- Object-oriented programming
- Java Swing for graphical interfaces
- JavaFX for the KNN 3D visualization

Each project is independent and may have different execution requirements. Check its README before running it.

## Repository notes

- The algorithms are implemented in Java rather than delegated to machine-learning libraries.
- The graphical interfaces are part of the projects and are retained.
- Some design choices simplify data generation or the search space. These are described in the corresponding project documentation as limitations or possible future improvements.
- This is an academic portfolio repository, not a production-ready general-purpose library.
