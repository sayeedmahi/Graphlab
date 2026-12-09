package com.graphlab.ui;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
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
    private static final int NODE_RADIUS=20;
    private Graph graph;
    private GraphStep step;
    public void setData(Graph graph, GraphStep step) {
        this.graph=graph;
        this.step=step;
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (graph==null || step==null) {
            return;
        }
        Graphics2D g2=(Graphics2D) g;
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int n=graph.getNodeCount();
        int centerX=getWidth() / 2;
        int centerY=getHeight() / 2;
        int circleRadius=Math.min(getWidth(), getHeight())/2-55;
        if (circleRadius<30) {
            circleRadius=30;
        }
        int[] nodeX=new int[n + 1];
        int[] nodeY=new int[n + 1];
        for (int i=1; i<=n; i++) {
            // Start at -90 degrees so node 1 sits at the top of the circle.
            double angle=2*Math.PI*(i-1)/n- Math.PI/2;
            nodeX[i]=centerX+(int)Math.round(circleRadius*Math.cos(angle));
            nodeY[i]=centerY+(int)Math.round(circleRadius*Math.sin(angle));
        }
        drawEdges(g2,nodeX,nodeY);
        drawNodes(g2,n,nodeX, nodeY);
    }
    private boolean hasWeights() {
        for (Edge edge:graph.getEdges()) {
            if (edge.getWeight()!=1) {
                return true;
            }
        }
        return false;
    }

    private void drawEdges(Graphics2D g2, int[] nodeX, int[] nodeY) {
        List<Edge>edges=graph.getEdges();
        EdgeState[] edgeStates=step.getEdgeStates();
        boolean showWeights=hasWeights();
        for (int i=0; i<edges.size(); i++) {
            Edge edge=edges.get(i);
            int x1=nodeX[edge.getFrom()];
            int y1=nodeY[edge.getFrom()];
            int x2=nodeX[edge.getTo()];
            int y2=nodeY[edge.getTo()];
            if (edgeStates[i]==EdgeState.ACTIVE) {
                g2.setColor(Color.ORANGE);
                g2.setStroke(new BasicStroke(3.0f));
            } else {
                g2.setColor(Color.GRAY);
                g2.setStroke(new BasicStroke(1.5f));
            }
            g2.drawLine(x1, y1, x2, y2);
            if (graph.isDirected()) {
                drawArrowHead(g2, x1, y1, x2, y2);
            }
            if (showWeights) {
                int midX=(x1+x2)/2;
                int midY=(y1+y2)/2;
                g2.setColor(Color.WHITE);
                g2.drawString(String.valueOf(edge.getWeight()),midX+5, midY-5);
            }
        }
    }
    private void drawArrowHead(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double angle=Math.atan2(y2-y1, x2-x1);
        // Place the arrow tip on the target node's circle border instead of its center.
        int tipX=x2-(int)Math.round(NODE_RADIUS*Math.cos(angle));
        int tipY=y2-(int)Math.round(NODE_RADIUS*Math.sin(angle));
        int arrowLength=10;
        double spread=Math.PI/6;
        int ax1=tipX-(int)Math.round(arrowLength*Math.cos(angle-spread));
        int ay1=tipY-(int)Math.round(arrowLength*Math.sin(angle-spread));
        int ax2=tipX-(int)Math.round(arrowLength*Math.cos(angle+spread));
        int ay2=tipY-(int)Math.round(arrowLength*Math.sin(angle+spread));
        g2.drawLine(tipX, tipY, ax1, ay1);
        g2.drawLine(tipX, tipY, ax2, ay2);
    }
    private void drawNodes(Graphics2D g2, int n, int[] nodeX, int[] nodeY) {
        NodeState[] nodeStates=step.getNodeStates();
        String[] labels=step.getLabels();
        FontMetrics fm=g2.getFontMetrics();
        g2.setStroke(new BasicStroke(1.5f));
        for (int node=1; node<=n; node++) {
            int x=nodeX[node];
            int y=nodeY[node];
            NodeState state=nodeStates[node];
            g2.setColor(colorForState(state));
            g2.fillOval(
                    x-NODE_RADIUS,
                    y-NODE_RADIUS,
                    NODE_RADIUS*2,
                    NODE_RADIUS*2);
            g2.setColor(Color.WHITE);
            g2.drawOval(
                    x-NODE_RADIUS,
                    y-NODE_RADIUS,
                    NODE_RADIUS*2,
                    NODE_RADIUS*2);
            String text=String.valueOf(node);
            int textX=x-fm.stringWidth(text)/2;
            int textY=y+fm.getAscent()/2-2;
            g2.setColor(state==NodeState.CURRENT?Color.WHITE:Color.BLACK);
            g2.drawString(text, textX, textY);
            String label=labels[node];
            if (label!=null && !label.isEmpty()) {
                int labelX=x-fm.stringWidth(label)/2;
                int labelY=y+NODE_RADIUS+fm.getAscent()+2;
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawString(label, labelX, labelY);
            }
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
