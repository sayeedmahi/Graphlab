package com.graphlab;

import com.formdev.flatlaf.FlatDarkLaf;
import com.graphlab.ui.MainFrame;
import javax.swing.SwingUtilities;

/*
 Application entry point that initializes FlatDarkLaf and opens MainFrame.
 */
public class Main {
    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}
