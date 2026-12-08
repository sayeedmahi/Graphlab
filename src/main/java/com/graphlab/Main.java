package com.graphlab;

import com.formdev.flatlaf.FlatDarkLaf;
import com.graphlab.algorithm.Bfs;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.ui.GraphPanel;
import com.graphlab.util.InvalidInputException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
public class Main {

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    Graph graph = new Graph(5, false);
                    graph.addEdge(1, 2, 1);
                    graph.addEdge(1, 3, 1);
                    graph.addEdge(2, 4, 1);
                    graph.addEdge(3, 4, 1);
                    graph.addEdge(4, 5, 1);
                    Bfs bfs = new Bfs();
                    List<GraphStep> steps = bfs.run(graph, 1);
                    GraphStep lastStep = steps.get(steps.size() - 1);
                    GraphPanel panel = new GraphPanel();
                    panel.setData(graph, lastStep);
                    JFrame frame = new JFrame("GraphLab");
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    frame.setSize(600, 500);
                    frame.add(panel);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                } catch (InvalidInputException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage());
                }
            }
        });
    }
}
