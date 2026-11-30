package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class MainMenu extends JFrame implements ActionListener{

    private JLabel hdrMenu, lblWelcome;
    private JButton btnPatients, btnDoctors, btnAppointments, btnReports, btnLogout;

    MainMenu(){
        setSize(400, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Header
        hdrMenu = new JLabel("Hospital Management System");
        hdrMenu.setBounds(100, 30, 250, 30);
        add(hdrMenu);

        lblWelcome = new JLabel("Logged in as: admin");
        lblWelcome.setBounds(130, 60, 200, 30);
        add(lblWelcome);

        btnPatients = new JButton("Manage Patients");
        btnPatients.setBounds(100, 110, 200, 40);
        add(btnPatients);

        btnDoctors = new JButton("Manage Doctors");
        btnDoctors.setBounds(100, 170, 200, 40);
        add(btnDoctors);

        btnAppointments = new JButton("Appointments");
        btnAppointments.setBounds(100, 230, 200, 40);
        add(btnAppointments);

        btnReports = new JButton("Reports");
        btnReports.setBounds(100, 290, 200, 40);
        add(btnReports);

        btnLogout = new JButton("Logout");
        btnLogout.setBounds(100, 350, 200, 40);
        add(btnLogout);

        // Add to ActionListener
        btnPatients.addActionListener(this);
        btnDoctors.addActionListener(this);
        btnAppointments.addActionListener(this);
        btnReports.addActionListener(this);
        btnLogout.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnPatients){
            new PatientManagement().setVisible(true);
            dispose();
        }else if(e.getSource() == btnDoctors){
            new DoctorManagement().setVisible(true);
            dispose();
        }else if(e.getSource() == btnAppointments){
            new AppointmentManagement().setVisible(true);
            dispose();
        }else if(e.getSource() == btnReports){
            new ReportsFrame().setVisible(true);
            dispose();
        }else if(e.getSource() == btnLogout){
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}