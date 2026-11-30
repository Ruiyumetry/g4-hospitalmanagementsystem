package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;

public class LoginFrame extends JFrame implements ActionListener{

    private JLabel hdrLogin, lblUsername, lblPassword;
    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JButton btnLogin, btnExit;

    LoginFrame(){
        setSize(400, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

       
        hdrLogin = new JLabel("Hospital Admin Login");
        hdrLogin.setBounds(120, 30, 200, 30);
        add(hdrLogin);

        lblUsername = new JLabel("Username:");
        lblUsername.setBounds(50, 90, 100, 30);
        add(lblUsername);

        lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 140, 100, 30);
        add(lblPassword);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 90, 180, 30);
        add(txtUsername);

        pwdPassword = new JPasswordField();
        pwdPassword.setBounds(150, 140, 180, 30);
        add(pwdPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(80, 200, 100, 30);
        add(btnLogin);

        btnExit = new JButton("Exit");
        btnExit.setBounds(210, 200, 100, 30);
        add(btnExit);

        
        btnLogin.addActionListener(this);
        btnExit.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnLogin){
            String username = txtUsername.getText().trim();
            String password = new String(pwdPassword.getPassword());

            if(username.isEmpty() || password.isEmpty()){
                JOptionPane.showMessageDialog(this, "Please enter your username and password.");
            }else{
                try(Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement("SELECT username FROM admin WHERE username = ? AND password = ?")){
                    ps.setString(1, username);
                    ps.setString(2, hashPassword(password));
                    ResultSet rs = ps.executeQuery();

                    if(rs.next()){
                        new MainMenu().setVisible(true);
                        dispose();
                    }else{
                        JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }catch(SQLException ex){
                    JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }catch(NoSuchAlgorithmException ex){
                    JOptionPane.showMessageDialog(this, "Hashing error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }else if(e.getSource() == btnExit){
            System.exit(0);
        }
    }

    
    private String hashPassword(String password) throws NoSuchAlgorithmException{
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for(byte b : bytes){
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}