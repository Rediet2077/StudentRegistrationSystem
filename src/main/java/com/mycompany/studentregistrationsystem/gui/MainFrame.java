package com.mycompany.studentregistrationsystem.gui;

import com.mycompany.studentregistrationsystem.model.Student;
import com.mycompany.studentregistrationsystem.patterns.RegistrationSystemManager;
import com.mycompany.studentregistrationsystem.patterns.ActorFactory;
import com.mycompany.studentregistrationsystem.patterns.SystemActor;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainFrame extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JLabel lblTotalCount;
    
    // Core Layout components
    private JPanel cardPanel;
    private JPanel listCard;
    private JPanel actionContainerPanel;
    private JPanel actionPanel;
    private CardLayout cardLayout;

    // Theme Colors
    private final Color COLOR_PRIMARY = new Color(29, 78, 216);
    private final Color COLOR_SIDEBAR = new Color(30, 41, 59);
    private final Color COLOR_SIDEBAR_HOVER = new Color(71, 85, 105);
    private final Color COLOR_BG = new Color(241, 245, 249);
    private final Color COLOR_CARD = Color.WHITE;
    private final Color COLOR_TEXT_MAIN = new Color(15, 23, 42);
    
    private final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 26);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 15);

    public MainFrame() {
        setTitle("Student Registration System - Animated & Responsive UI");
        setSize(1050, 700);
        setMinimumSize(new Dimension(700, 500)); // Responsive minimum limit
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("Label.font", FONT_NORMAL);
        UIManager.put("TextField.font", FONT_NORMAL);
        UIManager.put("ComboBox.font", FONT_NORMAL);

        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(COLOR_BG);
        
        cardPanel.add(createRegistrationPanel(), "Registration");
        cardPanel.add(createDashboardPanel(), "Dashboard");

        add(cardPanel, BorderLayout.CENTER);

        // Responsiveness logic - Adapting layout dynamically on window resize
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyResponsiveLayout(getWidth());
            }
        });
    }

    private void applyResponsiveLayout(int winWidth) {
        if (actionContainerPanel == null || listCard == null) return;
        
        BorderLayout layout = (BorderLayout) actionContainerPanel.getParent().getLayout();
        if (winWidth < 900) {
            // Stack buttons at the bottom if screen is small
            if (layout.getLayoutComponent(BorderLayout.EAST) == actionContainerPanel) {
                actionContainerPanel.getParent().remove(actionContainerPanel);
                actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
                actionContainerPanel.getParent().add(actionContainerPanel, BorderLayout.SOUTH);
                actionContainerPanel.getParent().revalidate();
            }
        } else {
            // Restore actions to the East sidebar format
            if (layout.getLayoutComponent(BorderLayout.SOUTH) == actionContainerPanel) {
                actionContainerPanel.getParent().remove(actionContainerPanel);
                actionPanel.setLayout(new GridLayout(6, 1, 10, 15));
                actionContainerPanel.getParent().add(actionContainerPanel, BorderLayout.EAST);
                actionContainerPanel.getParent().revalidate();
            }
        }
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                // Add a subtle gradient to the sidebar background
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), COLOR_SIDEBAR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, getHeight()));
        sidebar.setBorder(new EmptyBorder(30, 0, 0, 0));

        JLabel brandLabel = new JLabel("<html><div style='text-align: center; color: white;'>Registrar<br/>Workspace</div></html>");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandLabel.setForeground(Color.WHITE);
        
        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(50));

        JButton btnNavReg = createAnimatedSidebarButton("📝 Registration Form");
        JButton btnNavDash = createAnimatedSidebarButton("📊 Dashboard");

        btnNavReg.addActionListener(e -> playCardSwitchAnimation("Registration"));
        btnNavDash.addActionListener(e -> {
            refreshTable();
            playCardSwitchAnimation("Dashboard");
        });

        sidebar.add(btnNavReg);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnNavDash);

        return sidebar;
    }
    
    // Switch Card with a slide-up animation effect
    private void playCardSwitchAnimation(String cardName) {
        cardLayout.show(cardPanel, cardName);
        Component currentComp = null;
        for (Component comp : cardPanel.getComponents()) {
            if (comp.isVisible()) {
                currentComp = comp;
                break;
            }
        }
        
        if (currentComp instanceof JPanel) {
            JPanel target = (JPanel) currentComp;
            final int maxMargin = 50;
            Border originalBorder = target.getBorder();
            
            Timer slideTimer = new Timer(15, null);
            int[] margin = {maxMargin};
            
            // Temporary border for slide effect
            target.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(margin[0], 0, 0, 0), originalBorder
            ));
            
            slideTimer.addActionListener(e -> {
                margin[0] -= 5;
                if (margin[0] <= 0) {
                    target.setBorder(originalBorder);
                    slideTimer.stop();
                } else {
                    target.setBorder(BorderFactory.createCompoundBorder(
                        new EmptyBorder(margin[0], 0, 0, 0), originalBorder
                    ));
                    target.revalidate();
                }
            });
            slideTimer.start();
        }
    }

    private JButton createAnimatedSidebarButton(String text) {
        JButton btn = new JButton(text) {
            private float hoverAlpha = 0f;
            private Timer animTimer;

            {
                setFont(new Font("Segoe UI", Font.BOLD, 15));
                setForeground(Color.WHITE);
                setBackground(COLOR_SIDEBAR); // Default background (invisible due to custom paint)
                setAlignmentX(Component.CENTER_ALIGNMENT);
                setMaximumSize(new Dimension(240, 50));
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        animateHover(1f);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        animateHover(0f);
                    }
                });
            }

            private void animateHover(float targetAlpha) {
                if (animTimer != null && animTimer.isRunning()) animTimer.stop();
                animTimer = new Timer(10, e -> {
                    if (hoverAlpha < targetAlpha) {
                        hoverAlpha = Math.min(targetAlpha, hoverAlpha + 0.1f);
                    } else if (hoverAlpha > targetAlpha) {
                        hoverAlpha = Math.max(targetAlpha, hoverAlpha - 0.1f);
                    }
                    repaint();
                    if (hoverAlpha == targetAlpha) ((Timer) e.getSource()).stop();
                });
                animTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw hover overlay
                if (hoverAlpha > 0) {
                    g2.setComposite(AlphaComposite.SrcOver.derive(hoverAlpha));
                    g2.setColor(COLOR_SIDEBAR_HOVER);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                
                super.paintComponent(g);
                g2.dispose();
            }
        };
        return btn;
    }

    private JPanel createRegistrationPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(COLOR_BG);
        wrapperPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JLabel lblTitle = new JLabel("Create Student Registration");
        lblTitle.setFont(FONT_HEADER);
        lblTitle.setForeground(COLOR_PRIMARY);
        lblTitle.setBorder(new EmptyBorder(0, 0, 20, 0));
        wrapperPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel cardMain = new JPanel(new GridBagLayout());
        cardMain.setBackground(COLOR_CARD);
        cardMain.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(40, 50, 40, 50)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0; 

        // Form Fields
        JLabel lblId = new JLabel("Student ID:");
        JTextField txtId = createStyledTextField();

        JLabel lblName = new JLabel("Student Name:");
        JTextField txtName = createStyledTextField();

        JLabel lblGender = new JLabel("Gender:");
        String[] genders = {"Male", "Female", "Other"};
        JComboBox<String> cmbGender = new JComboBox<>(genders);
        cmbGender.setBackground(Color.WHITE);
        cmbGender.setPreferredSize(new Dimension(200, 40));

        JLabel lblCollege = new JLabel("College:");
        String[] colleges = {"Engineering", "Medicine", "Natural Science", "Business"};
        JComboBox<String> cmbCollege = new JComboBox<>(colleges);
        cmbCollege.setBackground(Color.WHITE);
        cmbCollege.setPreferredSize(new Dimension(200, 40));

        JLabel lblDepartment = new JLabel("Department:");
        String[] departments = {"Computer Science", "Information Technology", "Nursing", "Accounting", "Physics"};
        JComboBox<String> cmbDepartment = new JComboBox<>(departments);
        cmbDepartment.setBackground(Color.WHITE);
        cmbDepartment.setPreferredSize(new Dimension(200, 40));

        JButton btnRegister = createAnimatedActionBtn("✔ Register Student", new Color(16, 185, 129));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1; cardMain.add(lblId, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.9; cardMain.add(txtId, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.1; cardMain.add(lblName, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.9; cardMain.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.1; cardMain.add(lblGender, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.9; cardMain.add(cmbGender, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.1; cardMain.add(lblCollege, gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.9; cardMain.add(cmbCollege, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.1; cardMain.add(lblDepartment, gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.9; cardMain.add(cmbDepartment, gbc);

        gbc.gridx = 1; gbc.gridy = 5; 
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        
        btnRegister.setPreferredSize(new Dimension(220, 48));
        cardMain.add(btnRegister, gbc);

        btnRegister.addActionListener(e -> {
            if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
                JOptionPane.showMessageDialog(wrapperPanel, "Please fill in ID and Name.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student student = new Student.StudentBuilder()
                    .setStudentId(txtId.getText())
                    .setName(txtName.getText())
                    .setGender((String) cmbGender.getSelectedItem())
                    .setCollege((String) cmbCollege.getSelectedItem())
                    .setDepartment((String) cmbDepartment.getSelectedItem())
                    .setStatus("Pending")
                    .build();

            // 1. Student Actor Action: Requests Registration & Provides Info
            SystemActor studentUser = ActorFactory.getActor("STUDENT");
            studentUser.process(student);

            // 2. Registrar Actor Action: Registers student into the System
            SystemActor registrar = ActorFactory.getActor("REGISTRAR");
            registrar.process(student);

            JOptionPane.showMessageDialog(wrapperPanel, "<html><b>✓ Student Registered Successfully!</b><br>Added to " + student.getDepartment() + " dept.</html>", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            txtId.setText("");
            txtName.setText("");
        });

        // Pack the card to center and let gridbag naturally scale it
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(COLOR_BG);
        gridWrap.add(cardMain, BorderLayout.NORTH); // Pins it to top

        wrapperPanel.add(gridWrap, BorderLayout.CENTER);
        return wrapperPanel;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        tf.setPreferredSize(new Dimension(200, 40));
        return tf;
    }

    private JPanel createDashboardPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout(20, 20));
        wrapperPanel.setBackground(COLOR_BG);
        wrapperPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel lblTitle = new JLabel("Students & Approval Workflow");
        lblTitle.setFont(FONT_HEADER);
        lblTitle.setForeground(COLOR_PRIMARY);
        wrapperPanel.add(lblTitle, BorderLayout.NORTH);

        listCard = new JPanel(new BorderLayout());
        listCard.setBackground(COLOR_CARD);
        listCard.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        
        String[] columns = {"ID", "Name", "Gender", "College", "Department", "Current Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(40);
        studentTable.setFont(FONT_NORMAL);
        studentTable.setShowVerticalLines(false);
        studentTable.setSelectionBackground(new Color(219, 234, 254)); 
        studentTable.setSelectionForeground(Color.BLACK);
        
        JTableHeader header = studentTable.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(COLOR_TEXT_MAIN);
        header.setPreferredSize(new Dimension(100, 45));
        
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String val = (String) value;
                if (!isSelected) {
                    if (val.contains("Dean Approved")) c.setForeground(new Color(16, 185, 129)); 
                    else if (val.contains("Vice Approved")) c.setForeground(new Color(59, 130, 246)); 
                    else if (val.contains("Registered")) c.setForeground(new Color(234, 179, 8)); 
                    else c.setForeground(COLOR_TEXT_MAIN);
                } else c.setForeground(Color.BLACK);
                return c;
            }
        };
        studentTable.getColumnModel().getColumn(5).setCellRenderer(statusRenderer);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        listCard.add(scrollPane, BorderLayout.CENTER);
        
        wrapperPanel.add(listCard, BorderLayout.CENTER);

        actionContainerPanel = new JPanel(new BorderLayout());
        actionContainerPanel.setBackground(COLOR_BG);
        
        actionPanel = new JPanel(new GridLayout(6, 1, 10, 15));
        actionPanel.setBackground(COLOR_CARD);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel actTitle = new JLabel("Process Options");
        actTitle.setFont(FONT_BOLD);
        actionPanel.add(actTitle);

        JButton btnAcVice = createAnimatedActionBtn("Vice Approval", new Color(59, 130, 246));
        JButton btnDean = createAnimatedActionBtn("Dean Final", new Color(139, 92, 246));
        JButton btnDepartment = createAnimatedActionBtn("Department Check", new Color(245, 158, 11));
        JButton btnCollege = createAnimatedActionBtn("College Manage", new Color(236, 72, 153));

        actionPanel.add(btnAcVice);
        actionPanel.add(btnDean);
        actionPanel.add(btnDepartment);
        actionPanel.add(btnCollege);

        actionContainerPanel.add(actionPanel, BorderLayout.NORTH);
        wrapperPanel.add(actionContainerPanel, BorderLayout.EAST);

        // Bottom stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBackground(COLOR_BG);
        lblTotalCount = new JLabel("Total Registered Students: 0");
        lblTotalCount.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotalCount.setForeground(COLOR_TEXT_MAIN);
        statsPanel.add(lblTotalCount);
        wrapperPanel.add(statsPanel, BorderLayout.SOUTH);

        btnAcVice.addActionListener(e -> applyWorkflowAction("ACADEMIC_VICE"));
        btnDean.addActionListener(e -> applyWorkflowAction("STUDENT_DEAN"));
        btnDepartment.addActionListener(e -> applyWorkflowAction("DEPARTMENT"));
        btnCollege.addActionListener(e -> applyWorkflowAction("COLLEGE"));

        return wrapperPanel;
    }

    // Creates an animated button that shifts color smoothly on hover
    private JButton createAnimatedActionBtn(String text, Color baseColor) {
        JButton btn = new JButton(text) {
            private float hoverBlend = 0f;
            private Timer animTimer;

            {
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setForeground(Color.WHITE);
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setPreferredSize(new Dimension(180, 45));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { animateHover(1f); }
                    @Override
                    public void mouseExited(MouseEvent e) { animateHover(0f); }
                });
            }

            private void animateHover(float targetBlend) {
                if (animTimer != null && animTimer.isRunning()) animTimer.stop();
                animTimer = new Timer(15, e -> {
                    if (hoverBlend < targetBlend) {
                        hoverBlend = Math.min(targetBlend, hoverBlend + 0.15f);
                    } else if (hoverBlend > targetBlend) {
                        hoverBlend = Math.max(targetBlend, hoverBlend - 0.15f);
                    }
                    repaint();
                    if (hoverBlend == targetBlend) ((Timer) e.getSource()).stop();
                });
                animTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Slightly lighter color on hover
                Color mixedColor = new Color(
                    (int) (baseColor.getRed() + (255 - baseColor.getRed()) * hoverBlend * 0.2f),
                    (int) (baseColor.getGreen() + (255 - baseColor.getGreen()) * hoverBlend * 0.2f),
                    (int) (baseColor.getBlue() + (255 - baseColor.getBlue()) * hoverBlend * 0.2f)
                );
                
                g2.setColor(mixedColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); // Soft rounded corners
                
                super.paintComponent(g);
                g2.dispose();
            }
        };
        return btn;
    }

    private void applyWorkflowAction(String actorType) {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an active student row to process.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        Student student = findStudentById(studentId);
        
        if (student != null) {
            SystemActor actor = ActorFactory.getActor(actorType);
            if (actor != null) {
                actor.process(student);
                
                if (actorType.equals("DEPARTMENT")) {
                    JOptionPane.showMessageDialog(this, "<html><b>Department Notice</b><br/>Reviewed student: " + student.getName() + "</html>");
                } else if (actorType.equals("COLLEGE")) {
                    JOptionPane.showMessageDialog(this, "<html><b>College Notice</b><br/>Records updated for student: " + student.getName() + "</html>");
                } else {
                    JOptionPane.showMessageDialog(this, actor.getActorName() + " approval logic applied.");
                }
                refreshTable();
            }
        }
    }

    private Student findStudentById(String id) {
        for (Student s : RegistrationSystemManager.getInstance().getStudents()) {
            if (s.getStudentId().equals(id)) return s;
        }
        return null;
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        RegistrationSystemManager sys = RegistrationSystemManager.getInstance();
        List<Student> list = sys.getStudents();
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(), 
                    s.getName(), 
                    s.getGender(), 
                    s.getCollege(), 
                    s.getDepartment(), 
                    s.getStatus()
            });
        }
        lblTotalCount.setText("Total Registered Students: " + sys.getTotalRegisteredStudents());
    }
}
