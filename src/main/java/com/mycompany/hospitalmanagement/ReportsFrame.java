package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;

public class ReportsFrame extends JFrame implements ActionListener{

    private JLabel hdrReports, lblPatientName;
    private JTextField txtPatientName;
    private JScrollPane scpReport;
    private JTable tblReport;
    private ReadOnlyTableModel mdlReport;
    private JButton btnVisits, btnTreatments, btnDoctorLoad, btnPending, btnBack;

    ReportsFrame(){
        setSize(850, 620);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Header
        hdrReports = new JLabel("Reports");
        hdrReports.setBounds(380, 15, 100, 30);
        add(hdrReports);

        btnVisits = new JButton("Patient Visits");
        btnVisits.setBounds(30, 55, 150, 30);
        add(btnVisits);

        btnDoctorLoad = new JButton("Doctor Workload");
        btnDoctorLoad.setBounds(190, 55, 150, 30);
        add(btnDoctorLoad);

        btnPending = new JButton("Pending Appointments");
        btnPending.setBounds(350, 55, 180, 30);
        add(btnPending);

        lblPatientName = new JLabel("Patient name (optional):");
        lblPatientName.setBounds(30, 95, 160, 28);
        add(lblPatientName);

        txtPatientName = new JTextField();
        txtPatientName.setBounds(190, 95, 180, 28);
        add(txtPatientName);

        btnTreatments = new JButton("Treatment History");
        btnTreatments.setBounds(380, 95, 170, 30);
        add(btnTreatments);

        mdlReport = new ReadOnlyTableModel(new String[]{"Report"});
        tblReport = new JTable(mdlReport);
        scpReport = new JScrollPane(tblReport);
        scpReport.setBounds(30, 140, 770, 370);
        add(scpReport);

        btnBack = new JButton("Back to Menu");
        btnBack.setBounds(30, 525, 130, 30);
        add(btnBack);

        // Add to ActionListener
        btnVisits.addActionListener(this);
        btnTreatments.addActionListener(this);
        btnDoctorLoad.addActionListener(this);
        btnPending.addActionListener(this);
        btnBack.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnVisits){
            showPatientVisits();
        }else if(e.getSource() == btnTreatments){
            showTreatmentHistory();
        }else if(e.getSource() == btnDoctorLoad){
            showDoctorWorkload();
        }else if(e.getSource() == btnPending){
            showPendingAppointments();
        }else if(e.getSource() == btnBack){
            new MainMenu().setVisible(true);
            dispose();
        }
    }

    // Clears the table and sets new column headings for the next report
    private void prepareTable(String... columns){
        mdlReport.setRowCount(0);
        mdlReport.setColumnIdentifiers(columns);
    }

    private void showPatientVisits(){
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT p.id, p.name, COUNT(a.appointment_id) AS total, "
                                         + "SUM(CASE WHEN a.status = 'Completed' THEN 1 ELSE 0 END) AS completed "
                                         + "FROM patients p LEFT JOIN appointments a ON p.id = a.patient_id "
                                         + "GROUP BY p.id, p.name ORDER BY p.id");
            prepareTable("Patient ID", "Patient Name", "Total Appointments", "Completed Visits");
            while(rs.next()){
                mdlReport.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getInt("total"), rs.getInt("completed")});
            }
            rs.close();
            if(mdlReport.getRowCount() == 0){
                JOptionPane.showMessageDialog(this, "No patients registered yet.");
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not generate report: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTreatmentHistory(){
        String name = txtPatientName.getText().trim();
        String sql = "SELECT a.appointment_id, a.appt_date, p.name AS pname, d.name AS dname, d.specialty, a.treatment "
                   + "FROM appointments a JOIN patients p ON a.patient_id = p.id "
                   + "JOIN doctors d ON a.doctor_id = d.id WHERE a.status = 'Completed'";
        if(!name.isEmpty()){
            sql += " AND p.name LIKE ?";
        }
        sql += " ORDER BY a.appt_date, a.appointment_id";

        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            if(!name.isEmpty()){
                ps.setString(1, "%" + name + "%");
            }
            ResultSet rs = ps.executeQuery();

            prepareTable("Appt ID", "Date", "Patient", "Doctor", "Specialty", "Treatment");
            while(rs.next()){
                mdlReport.addRow(new Object[]{rs.getInt("appointment_id"), rs.getString("appt_date"), rs.getString("pname"),
                                              rs.getString("dname"), rs.getString("specialty"), rs.getString("treatment")});
            }
            rs.close();
            if(mdlReport.getRowCount() == 0){
                JOptionPane.showMessageDialog(this, "No completed treatments found.");
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not generate report: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDoctorWorkload(){
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT d.id, d.name, d.specialty, COUNT(a.appointment_id) AS total, "
                                         + "SUM(CASE WHEN a.status = 'Scheduled' THEN 1 ELSE 0 END) AS pending, "
                                         + "SUM(CASE WHEN a.status = 'Completed' THEN 1 ELSE 0 END) AS completed "
                                         + "FROM doctors d LEFT JOIN appointments a ON d.id = a.doctor_id "
                                         + "GROUP BY d.id, d.name, d.specialty ORDER BY d.id");
            prepareTable("Doctor ID", "Doctor", "Specialty", "Total", "Pending", "Completed");
            while(rs.next()){
                mdlReport.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getString("specialty"),
                                              rs.getInt("total"), rs.getInt("pending"), rs.getInt("completed")});
            }
            rs.close();
            if(mdlReport.getRowCount() == 0){
                JOptionPane.showMessageDialog(this, "No doctors registered yet.");
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not generate report: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPendingAppointments(){
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT a.appointment_id, p.name AS pname, d.name AS dname, a.appt_date, a.urgency "
                                         + "FROM appointments a JOIN patients p ON a.patient_id = p.id "
                                         + "JOIN doctors d ON a.doctor_id = d.id "
                                         + "WHERE a.status = 'Scheduled' ORDER BY a.urgency, a.appt_date, a.appointment_id");
            prepareTable("Appt ID", "Urgency", "Date", "Patient", "Doctor");
            while(rs.next()){
                mdlReport.addRow(new Object[]{rs.getInt("appointment_id"), Appointment.URGENCY_LEVELS[rs.getInt("urgency") - 1],
                                              rs.getString("appt_date"), rs.getString("pname"), rs.getString("dname")});
            }
            rs.close();
            if(mdlReport.getRowCount() == 0){
                JOptionPane.showMessageDialog(this, "No pending appointments.");
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not generate report: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}