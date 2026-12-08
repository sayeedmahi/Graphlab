package com.graphlab.ui;

import com.graphlab.algorithm.Bfs;
import com.graphlab.algorithm.Dfs;
import com.graphlab.algorithm.GraphAlgorithm;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.util.InputParser;
import com.graphlab.util.InvalidInputException;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/*
 Main application window for loading graphs and stepping through algorithms.
 */
public class MainFrame extends JFrame {
    private static final String SAMPLE_GRAPH = "5\n1 2\n1 3\n2 4\n3 4\n4 5";
    private GraphPanel graphPanel;
    private Graph graph;
    private List<GraphStep> steps;
    private int currentStep;
    private JComboBox<String> algorithmBox;
    private JTextField startField;
    private JCheckBox directedCheckBox;
    private JTextArea inputArea;
    private JLabel messageLabel;
    public MainFrame() {
        super("GraphLab");
        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createInputPanel(), BorderLayout.WEST);
        graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);
        messageLabel = new JLabel("Press Load to start.");
        add(messageLabel, BorderLayout.SOUTH);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        algorithmBox = new JComboBox<>(new String[] {"BFS", "DFS"});
        startField = new JTextField("1", 3);
        directedCheckBox = new JCheckBox("Directed");
        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadGraph();
            }
        });
        topPanel.add(algorithmBox);
        topPanel.add(new JLabel("Start:"));
        topPanel.add(startField);
        topPanel.add(directedCheckBox);
        topPanel.add(loadButton);
        return topPanel;
    }
    private JScrollPane createInputPanel() {
        inputArea = new JTextArea(SAMPLE_GRAPH, 14, 14);
        return new JScrollPane(inputArea);
    }
    private void loadGraph() {
        try {
            String text = inputArea.getText();
            Graph newGraph = InputParser.parse(text, directedCheckBox.isSelected());
            int startNode;
            try {
                startNode = Integer.parseInt(startField.getText().trim());
            } catch (NumberFormatException e) {
                throw new InvalidInputException("Start node must be a whole number.");
            }
            GraphAlgorithm algorithm = createAlgorithm();
            List<GraphStep> newSteps = algorithm.run(newGraph, startNode);
            graph = newGraph;
            steps = newSteps;
            currentStep = 0;
            showStep();
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    private GraphAlgorithm createAlgorithm() {
        String selected = (String) algorithmBox.getSelectedItem();
        if ("BFS".equals(selected)) {
            return new Bfs();
        }
        return new Dfs();
    }
    private void showStep() {
        GraphStep step = steps.get(currentStep);
        graphPanel.setData(graph, step);
        messageLabel.setText(step.getMessage());
    }
}
