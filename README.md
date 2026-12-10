# GraphLab
A graph algorithm visualizer written in Java with Swing, made for my CSE 222 Object Oriented Programming project.

You type in a graph, pick an algorithm, and watch it run one step at a time.

## Algorithms
- Breadth-First Search (BFS)
- Depth-First Search (DFS)
- Dijkstra's Algorithm (shortest paths, no negative weights)
- Kruskal's Algorithm (minimum spanning tree, for undirected graphs)

## How to use it
1. Pick an algorithm and a start node. Kruskal does not need a start node, so it ignores it.
2. Type a graph in the text box. The first line is the number of nodes (1 to 20).
   Each other line is an edge: `from to` or `from to weight`. If the weight is left out, it is 1.
3. Tick "Directed" if the edges should have a direction.
4. Tick "Weighted sample" to fill the box with a weighted example instead.
5. Press Load, then use Next and Previous to walk through the steps, or press Play to run them automatically.
   Reset goes back to the first step.

## How it is built
- `model`: Graph, Edge, GraphStep (a snapshot of one moment), and the node and edge state enums
- `algorithm`: the GraphAlgorithm interface and its four implementations
- `util`: the input parser and InvalidInputException
- `ui`: the main window and the panel that draws a step

Each algorithm runs once and returns a list of steps. The window only shows those steps,
which is why Previous works without any extra logic.

## Built with
Java 17+, Maven, Swing, FlatLaf
