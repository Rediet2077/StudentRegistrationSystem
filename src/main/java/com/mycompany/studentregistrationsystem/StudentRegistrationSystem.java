/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.studentregistrationsystem;

import com.mycompany.studentregistrationsystem.gui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Main application entry point for Student Registration System.
 * 
 * @author Redi sha
 */
public class StudentRegistrationSystem {

    public static void main(String[] args) {
        // Ensure GUI creation is done on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
