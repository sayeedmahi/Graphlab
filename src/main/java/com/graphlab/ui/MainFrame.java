package com.graphlab.ui;

import com.graphlab.algorithm.Bfs;
import com.graphlab.algorithm.Dfs;
import com.graphlab.algorithm.Dijkstra;
import com.graphlab.algorithm.GraphAlgorithm;
import com.graphlab.algorithm.Kruskal;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.util.InputParser;
import com.graphlab.util.InvalidInputException;
import com.graphlab.util.NodeNames;
import java.awt.BorderLayout;
import java.awt.GridLayout;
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
import javax.swing.Timer;

/*
 Main application window for loading graphs and stepping through algorithms.
 */
public class MainFrame extends JFrame {
    private static final String SAMPLE_UNWEIGHTED = "5\nA B\nA C\nB D\nC D\nD E";
    private static final String SAMPLE_WEIGHTED = "5\nA B 4\nA C 1\nC B 2\nB D 1\nD E 3";
    private GraphPanel graphPanel;
    private Graph graph;
    private List<GraphStep> steps;
    private int currentStep;
    private JComboBox<String> algorithmBox;
    private JTextField startField;
    private JCheckBox directedCheckBox;
    private JCheckBox weightedCheckBox;
    private JTextArea inputArea;
    private JLabel messageLabel;
    private JLabel infoLabel;
    private JButton prevButton;
    private JButton nextButton;
    private JButton resetButton;
    private JButton playButton;
    private Timer playTimer;

    public MainFrame() {
        super("GraphLab");
        add(createTopPanel(), BorderLayout.NORTH);
        add(createInputPanel(), BorderLayout.WEST);
        graphPanel=new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);
        add(createSouthPanel(), BorderLayout.SOUTH);
        updateButtons();
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    private JPanel createSouthPanel() {
        JPanel southPanel=new JPanel(new GridLayout(2, 1));
        messageLabel=new JLabel("Press Load to start.");
        infoLabel=new JLabel("");
        southPanel.add(messageLabel);
        southPanel.add(infoLabel);
        return southPanel;
    }
    private JPanel createTopPanel() {
        JPanel topPanel=new JPanel();
        algorithmBox=new JComboBox<>(new String[] {"BFS", "DFS", "Dijkstra", "Kruskal"});
        startField=new JTextField("A", 3);
        directedCheckBox=new JCheckBox("Directed");
        weightedCheckBox=new JCheckBox("Weighted sample");
        JButton loadButton=new JButton("Load");
        prevButton=new JButton("Previous");
        nextButton=new JButton("Next");
        resetButton=new JButton("Reset");
        playButton=new JButton("Play");
        playTimer=createPlayTimer();
        wireInputListeners(loadButton);
        wirePlaybackListeners();
        addTopControls(topPanel, loadButton);
        return topPanel;
    }
    private Timer createPlayTimer() {
        return new Timer(800, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (steps!=null && currentStep<steps.size()-1) {
                    currentStep++;
                    showStep();
                } else {
                    stopPlaying();
                }
            }
        });
    }
    private void wireInputListeners(JButton loadButton) {
        weightedCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (weightedCheckBox.isSelected()) {
                    inputArea.setText(SAMPLE_WEIGHTED);
                } else {
                    inputArea.setText(SAMPLE_UNWEIGHTED);
                }
            }
        });
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadGraph();
            }
        });
    }
    private void wirePlaybackListeners() {
        wirePrevAndNextListeners();
        wireResetAndPlayListeners();
    }
    private void wirePrevAndNextListeners() {
        prevButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopPlaying();
                if (steps!=null && currentStep>0) {
                    currentStep--;
                    showStep();
                }
            }
        });
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopPlaying();
                if (steps!=null && currentStep<steps.size()-1) {
                    currentStep++;
                    showStep();
                }
            }
        });
    }

    private void wireResetAndPlayListeners() {
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopPlaying();
                if (steps!=null) {
                    currentStep=0;
                    showStep();
                }
            }
        });
        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (playTimer.isRunning()) {
                    stopPlaying();
                } else if (steps!=null && currentStep<steps.size()-1) {
                    playTimer.start();
                    playButton.setText("Pause");
                }
            }
        });
    }

    private void addTopControls(JPanel topPanel, JButton loadButton) {
        topPanel.add(algorithmBox);
        topPanel.add(new JLabel("Start:"));
        topPanel.add(startField);
        topPanel.add(directedCheckBox);
        topPanel.add(weightedCheckBox);
        topPanel.add(loadButton);
        topPanel.add(prevButton);
        topPanel.add(nextButton);
        topPanel.add(resetButton);
        topPanel.add(playButton);
    }
    private JScrollPane createInputPanel() {
        inputArea=new JTextArea(SAMPLE_UNWEIGHTED, 14, 14);
        return new JScrollPane(inputArea);
    }
    private void loadGraph() {
        stopPlaying();
        try {
            Graph newGraph=InputParser.parse(inputArea.getText(), directedCheckBox.isSelected());
            int startNode=parseStartNode();
            List<GraphStep> newSteps=createAlgorithm().run(newGraph, startNode);
            graph=newGraph;
            steps=newSteps;
            currentStep=0;
            showStep();
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
    private int parseStartNode() throws InvalidInputException {
        String text=startField.getText().trim();
        if (text.isEmpty()) {
            throw new InvalidInputException("Start node must be a letter.");
        }
        return NodeNames.toNumber(text, 0);
    }
    private GraphAlgorithm createAlgorithm() {
        String selected=(String)algorithmBox.getSelectedItem();
        if ("BFS".equals(selected)) {
            return new Bfs();
        }
        if ("DFS".equals(selected)) {
            return new Dfs();
        }
        if ("Dijkstra".equals(selected)) {
            return new Dijkstra();
        }
        return new Kruskal();
    }
    private void showStep() {
        GraphStep step=steps.get(currentStep);
        graphPanel.setData(graph, step);
        messageLabel.setText(step.getMessage());
        infoLabel.setText(
                "Step " + (currentStep + 1) + " of " + steps.size()
                        + " | Frontier: " + step.getFrontier()
                        + " | Visit order: " + step.getVisitOrder());
        updateButtons();
    }
    private void updateButtons() {
        boolean hasSteps=steps!=null;
        prevButton.setEnabled(hasSteps && currentStep>0);
        nextButton.setEnabled(hasSteps && currentStep<steps.size()-1);
        resetButton.setEnabled(hasSteps);
        playButton.setEnabled(hasSteps);
    }
    private void stopPlaying() {
        playTimer.stop();
        playButton.setText("Play");
    }
}
