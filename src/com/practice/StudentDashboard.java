package com.practice;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class StudentDashboard extends JFrame {

    private Container c;

    private int studentId;
    private String name;

    private JLabel heading;
    private JLabel studentIdLabel;
    private JLabel totalAttemptsLabel;
    private JLabel dsAttemptsLabel;
    private JLabel oopAttemptsLabel;
    private JLabel algoAttemptsLabel;
    private JLabel gkAttemptsLabel;

    private JButton takeQuiz;
    private JButton changePassword;
    private JButton logout;

    public StudentDashboard(int studentId, String name) {

        this.studentId = studentId;
        this.name = name;

        initComponents();
        loadStudentData();
    }

    public void initComponents() {

        c = QuizTheme.page();
        this.setContentPane(c);

        JPanel card = QuizTheme.card(180, 35, 840, 470);
        c.add(card);

        heading = QuizTheme.label(
                "Welcome, " + name + "!",
                42, 25, 720, 42,
                QuizTheme.TITLE, QuizTheme.INK
        );
        card.add(heading);

        JLabel profileTitle = QuizTheme.label(
                "Student Dashboard",
                44, 72, 500, 28,
                QuizTheme.SUBTITLE, QuizTheme.MUTED
        );
        card.add(profileTitle);

        JPanel profileBox = new JPanel();
        profileBox.setLayout(null);
        profileBox.setBackground(new Color(248, 251, 255));
        profileBox.setBorder(new CompoundBorder(
                new LineBorder(QuizTheme.LINE, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        profileBox.setBounds(44, 115, 750, 105);
        card.add(profileBox);

        JLabel picture = new JLabel("STUDENT");
        picture.setHorizontalAlignment(SwingConstants.CENTER);
        picture.setVerticalAlignment(SwingConstants.CENTER);
        picture.setFont(QuizTheme.BUTTON);
        picture.setForeground(QuizTheme.MUTED);
        picture.setBorder(new LineBorder(QuizTheme.LINE, 1, true));
        picture.setBounds(15, 15, 75, 75);
        profileBox.add(picture);

        JLabel nameLabel = QuizTheme.label(
                "Name: " + name,
                115, 20, 350, 28,
                QuizTheme.BODY_BOLD, QuizTheme.INK
        );
        profileBox.add(nameLabel);

        studentIdLabel = QuizTheme.label(
                "Student ID: " + studentId,
                115, 55, 350, 28,
                QuizTheme.BODY_BOLD, QuizTheme.MUTED
        );
        profileBox.add(studentIdLabel);

        JLabel attemptTitle = QuizTheme.label(
                "Quiz Activity",
                44, 238, 300, 30,
                QuizTheme.SUBTITLE, QuizTheme.INK
        );
        card.add(attemptTitle);

        totalAttemptsLabel = QuizTheme.label(
                "Total Attempts: 0",
                44, 278, 330, 28,
                QuizTheme.BODY_BOLD, QuizTheme.INK
        );
        card.add(totalAttemptsLabel);

        dsAttemptsLabel = QuizTheme.label(
                "Data Structure: 0",
                390, 278, 200, 28,
                QuizTheme.BODY_BOLD, QuizTheme.MUTED
        );
        card.add(dsAttemptsLabel);

        oopAttemptsLabel = QuizTheme.label(
                "OOP: 0",
                390, 310, 200, 28,
                QuizTheme.BODY_BOLD, QuizTheme.MUTED
        );
        card.add(oopAttemptsLabel);

        algoAttemptsLabel = QuizTheme.label(
                "Algorithm: 0",
                390, 342, 200, 28,
                QuizTheme.BODY_BOLD, QuizTheme.MUTED
        );
        card.add(algoAttemptsLabel);

        gkAttemptsLabel = QuizTheme.label(
                "General Knowledge: 0",
                44, 310, 300, 28,
                QuizTheme.BODY_BOLD, QuizTheme.MUTED
        );
        card.add(gkAttemptsLabel);

        changePassword = QuizTheme.secondaryButton(
                "Change Password",
                44, 390, 180, 42
        );
        card.add(changePassword);

        takeQuiz = QuizTheme.primaryButton(
                "TAKE QUIZ",
                330, 390, 180, 42
        );
        card.add(takeQuiz);

        logout = QuizTheme.secondaryButton(
                "Logout",
                616, 390, 178, 42
        );
        card.add(logout);

        takeQuiz.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();

                SubjectSelection selection =
                        new SubjectSelection(studentId, name);

                selection.setBounds(100, 100, 1200, 500);
                selection.setTitle("Subject Selection");
                selection.setDefaultCloseOperation(
                        JFrame.EXIT_ON_CLOSE
                );
                selection.setVisible(true);
            }
        });

        changePassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                changeStudentPassword();
            }
        });

        logout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();

                LoginInterface login =
                        new LoginInterface();

                login.setBounds(100, 100, 1200, 500);
                login.setTitle("Student Login");
                login.setDefaultCloseOperation(
                        JFrame.EXIT_ON_CLOSE
                );
                login.setVisible(true);
            }
        });
    }

    private void loadStudentData() {

        String sql =
                "SELECT " +
                "COUNT(*) AS total_attempts, " +
                "SUM(CASE WHEN Subject.subject_name = 'Data Structure' THEN 1 ELSE 0 END) AS ds_attempts, " +
                "SUM(CASE WHEN Subject.subject_name = 'OOP' THEN 1 ELSE 0 END) AS oop_attempts, " +
                "SUM(CASE WHEN Subject.subject_name = 'Algorithm' THEN 1 ELSE 0 END) AS algo_attempts, " +
                "SUM(CASE WHEN Subject.subject_name = 'General Knowledge' THEN 1 ELSE 0 END) AS gk_attempts " +
                "FROM Quiz_Attempt " +
                "JOIN Subject ON Quiz_Attempt.subject_id = Subject.subject_id " +
                "WHERE Quiz_Attempt.student_id = ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                int total = rs.getInt("total_attempts");
                int ds = rs.getInt("ds_attempts");
                int oop = rs.getInt("oop_attempts");
                int algo = rs.getInt("algo_attempts");
                int gk = rs.getInt("gk_attempts");

                totalAttemptsLabel.setText(
                        "Total Attempts: " + total
                );

                dsAttemptsLabel.setText(
                        "Data Structure: " + ds
                );

                oopAttemptsLabel.setText(
                        "OOP: " + oop
                );

                algoAttemptsLabel.setText(
                        "Algorithm: " + algo
                );

                gkAttemptsLabel.setText(
                        "General Knowledge: " + gk
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load student information.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void changeStudentPassword() {

        JPasswordField oldPassword =
                new JPasswordField();

        JPasswordField newPassword =
                new JPasswordField();

        JPanel panel = new JPanel(
                new GridLayout(0, 1, 5, 5)
        );

        panel.add(new JLabel("Current Password:"));
        panel.add(oldPassword);

        panel.add(new JLabel("New Password:"));
        panel.add(newPassword);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Change Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String oldPass =
                new String(oldPassword.getPassword());

        String newPass =
                new String(newPassword.getPassword());

        if (oldPass.trim().isEmpty()
                || newPass.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password fields cannot be empty.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String checkSql =
                "SELECT password FROM Student "
                + "WHERE student_id = ?";

        String updateSql =
                "UPDATE Student SET password = ? "
                + "WHERE student_id = ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement check =
                        con.prepareStatement(checkSql)
        ) {

            check.setInt(1, studentId);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                String currentPassword =
                        rs.getString("password");

                if (!oldPass.equals(currentPassword)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Current password is incorrect.",
                            "Password Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                try (
                        PreparedStatement update =
                                con.prepareStatement(updateSql)
                ) {

                    update.setString(1, newPass);
                    update.setInt(2, studentId);

                    int rows = update.executeUpdate();

                    if (rows > 0) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Password changed successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not change password.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}