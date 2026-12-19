# K-Means — Java

Interactive Java implementation of the K-Means clustering algorithm, presented through a graphical Cartesian plane.

## Features visible in the application

- Configure the number of points.
- Add randomly generated points.
- Add points manually through the graphical plane.
- Configure and add the requested number of clusters.
- Run the clustering process and display the resulting groups.
- Clear the plane to start another experiment.

## Source files

- `kmeans.java` — main Swing window, controls and event handling.
- `PlanoCartesiano.java` — Cartesian-plane drawing, point handling and clustering visualization.

## Concepts

K-Means is an unsupervised clustering algorithm. It groups points according to their distance from cluster centroids and iteratively updates those centroids during the clustering process.

## Requirements

- Java JDK.
- A desktop environment capable of displaying Java Swing windows.

Open the `KMeans` folder as a Java project in an IDE and run the `main` method in `kmeans.java`.

This is an academic implementation; the README describes the current project scope without claiming benchmarked clustering performance.
