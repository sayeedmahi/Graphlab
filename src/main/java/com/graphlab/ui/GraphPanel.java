package com.graphlab.ui;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.NodeNames;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/*
 Swing panel that renders a Graph and a single GraphStep snapshot.
 */
public class GraphPanel extends JPanel {
    private static final int NODE_RADIUS = 20;
    private Graph graph;
    private GraphStep step;
    public void setData(Graph graph, GraphStep step) {
        this.graph=graph;
        this.step=step;
        repaint();
    }
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (graph==null || step==null) {
            return;
        }
        Graphics2D graphics2D=(Graphics2D) graphics;
        graphics2D.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int nodeCount=graph.getNodeCount();
        int[] nodeX=new int[nodeCount + 1];
        int[] nodeY=new int[nodeCount + 1];
        computeNodePositions(nodeCount, nodeX, nodeY);
        drawEdges(graphics2D, nodeX, nodeY);
        drawNodes(graphics2D, nodeCount, nodeX, nodeY);
    }
    private void computeNodePositions(int nodeCount, int[] nodeX, int[] nodeY) {
        int centerX=getWidth() / 2;
        int centerY=getHeight() / 2;
        int circleRadius=Math.min(getWidth(), getHeight())/2-55;
        if (circleRadius<30) {
            circleRadius=30;
        }
        for (int node=1; node<=nodeCount; node++) {
            double angle=2*Math.PI*(node-1)/nodeCount-Math.PI/2;
            nodeX[node]=centerX+(int)Math.round(circleRadius*Math.cos(angle));
            nodeY[node]=centerY+(int)Math.round(circleRadius*Math.sin(angle));
        }
    }
    private boolean hasWeights() {
        for (Edge edge:graph.getEdges()) {
            if (edge.getWeight()!=1) {
                return true;
            }
        }
        return false;
    }
    private void drawEdges(Graphics2D graphics2D, int[] nodeX, int[] nodeY) {
        List<Edge> edges=graph.getEdges();
        EdgeState[] edgeStates=step.getEdgeStates();
        boolean showWeights=hasWeights();
        for (int index=0; index<edges.size(); index++) {
            drawSingleEdge(graphics2D, edges.get(index), edgeStates[index],
                    nodeX, nodeY, showWeights);
        }
    }
    private void drawSingleEdge(Graphics2D graphics2D, Edge edge, EdgeState edgeState,
            int[] nodeX, int[] nodeY, boolean showWeights) {
        int startX=nodeX[edge.getFrom()];
        int startY=nodeY[edge.getFrom()];
        int endX=nodeX[edge.getTo()];
        int endY=nodeY[edge.getTo()];
        applyEdgeStyle(graphics2D, edgeState);
        graphics2D.drawLine(startX, startY, endX, endY);
        if (graph.isDirected()) {
            drawArrowHead(graphics2D, startX, startY, endX, endY);
        }
        if (showWeights) {
            int midX=(startX+endX)/2;
            int midY=(startY+endY)/2;
            graphics2D.setColor(Color.WHITE);
            graphics2D.drawString(String.valueOf(edge.getWeight()), midX+5, midY-5);
        }
    }
    private void applyEdgeStyle(Graphics2D graphics2D, EdgeState edgeState) {
        if (edgeState==EdgeState.ACTIVE) {
            graphics2D.setColor(Color.ORANGE);
            graphics2D.setStroke(new BasicStroke(3.0f));
        } else if (edgeState==EdgeState.ACCEPTED) {
            graphics2D.setColor(Color.GREEN);
            graphics2D.setStroke(new BasicStroke(3.0f));
        } else if (edgeState==EdgeState.REJECTED) {
            graphics2D.setColor(Color.RED);
            graphics2D.setStroke(new BasicStroke(1.5f));
        } else {
            graphics2D.setColor(Color.GRAY);
            graphics2D.setStroke(new BasicStroke(1.5f));
        }
    }
    private void drawArrowHead(Graphics2D graphics2D, int startX, int startY, int endX, int endY) {
        double angle=Math.atan2(endY-startY, endX-startX);
        int tipX=endX-(int)Math.round(NODE_RADIUS*Math.cos(angle));
        int tipY=endY-(int)Math.round(NODE_RADIUS*Math.sin(angle));
        int arrowLength=10;
        double spread=Math.PI/6;
        int arrowX1=tipX-(int)Math.round(arrowLength*Math.cos(angle-spread));
        int arrowY1=tipY-(int)Math.round(arrowLength*Math.sin(angle-spread));
        int arrowX2=tipX-(int)Math.round(arrowLength*Math.cos(angle+spread));
        int arrowY2=tipY-(int)Math.round(arrowLength*Math.sin(angle+spread));
        graphics2D.drawLine(tipX, tipY, arrowX1, arrowY1);
        graphics2D.drawLine(tipX, tipY, arrowX2, arrowY2);
    }
    private void drawNodes(Graphics2D graphics2D, int nodeCount, int[] nodeX, int[] nodeY) {
        NodeState[] nodeStates=step.getNodeStates();
        String[] labels=step.getLabels();
        FontMetrics fontMetrics=graphics2D.getFontMetrics();
        graphics2D.setStroke(new BasicStroke(1.5f));
        for (int node=1; node<=nodeCount; node++) {
            drawSingleNode(graphics2D, node, nodeX[node], nodeY[node],
                    nodeStates[node], labels[node], fontMetrics);
        }
    }
    private void drawSingleNode(Graphics2D graphics2D, int node, int centerX, int centerY,
            NodeState state, String label, FontMetrics fontMetrics) {
        graphics2D.setColor(colorForState(state));
        graphics2D.fillOval(centerX-NODE_RADIUS, centerY-NODE_RADIUS,
                NODE_RADIUS*2, NODE_RADIUS*2);
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawOval(centerX-NODE_RADIUS, centerY-NODE_RADIUS,
                NODE_RADIUS*2, NODE_RADIUS*2);
        drawNodeText(graphics2D, node, centerX, centerY, state, label, fontMetrics);
    }
    private void drawNodeText(Graphics2D graphics2D, int node, int centerX, int centerY,
            NodeState state, String label, FontMetrics fontMetrics) {
        String text=NodeNames.toName(node);
        int textX=centerX-fontMetrics.stringWidth(text)/2;
        int textY=centerY+fontMetrics.getAscent()/2-2;
        if (state==NodeState.CURRENT) {
            graphics2D.setColor(Color.WHITE);
        } else {
            graphics2D.setColor(Color.BLACK);
        }
        graphics2D.drawString(text, textX, textY);
        if (label!=null && !label.isEmpty()) {
            int labelX=centerX-fontMetrics.stringWidth(label)/2;
            int labelY=centerY+NODE_RADIUS+fontMetrics.getAscent()+2;
            graphics2D.setColor(Color.LIGHT_GRAY);
            graphics2D.drawString(label, labelX, labelY);
        }
    }
    private Color colorForState(NodeState state) {
        if (state==NodeState.DISCOVERED) {
            return Color.YELLOW;
        }
        if (state==NodeState.CURRENT) {
            return Color.BLUE;
        }
        if (state==NodeState.DONE) {
            return Color.GREEN;
        }
        return Color.GRAY;
    }
}
