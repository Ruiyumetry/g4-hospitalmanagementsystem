package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import javax.swing.*;

public class PatientManagement extends JFrame implements ActionListener{

    private JLabel hdrPatients, lblId, lblName, lblAge, lblHistory, lblSearch;
    private JTextField txtId, txtName, txtAge, txtSearch;
    private JTextArea txaHistory;
    private JScrollPane scpHistory, scpPatients;
    private JTable tblPatients;
    private ReadOnlyTableModel mdlPatients;
    private JButton btnAdd, btnUpdate, btnDelete, btnEdit, btnClear, btnSearch, btnViewAll, btnBack;
    private PatientBST patientTree = new PatientBST();

    PatientManagement(){
        setSize(800, 690);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Header
        hdrPatients = new JLabel("Patient Management");
        hdrPatients.setBounds(320, 15, 200, 30);
        add(hdrPatients);

        lblId = new JLabel("Patient ID (auto):");
        lblId.setBounds(30, 55, 130, 28);
        add(lblId);

        lblName = new JLabel("Name:");
        lblName.setBounds(30, 90, 130, 28);
        add(lblName);

        lblAge = new JLabel("Age:");
        lblAge.setBounds(30, 125, 130, 28);
        add(lblAge);

        lblHistory = new JLabel("Medical History:");
        lblHistory.setBounds(30, 160, 130, 28);
        add(lblHistory);

        txtId = new JTextField();
        txtId.setBounds(170, 55, 120, 28);
        txtId.setEditable(false);
        add(txtId);

        txtName = new JTextField();
        txtName.setBounds(170, 90, 300, 28);
        add(txtName);

        txtAge = new JTextField();
        txtAge.setBounds(170, 125, 80, 28);
        add(txtAge);

        txaHistory = new JTextArea();
        scpHistory = new JScrollPane(txaHistory);
        scpHistory.setBounds(170, 160, 450, 60);
        add(scpHistory);

        btnAdd = new JButton("Add");
        btnAdd.setBounds(30, 235, 100, 30);
        add(btnAdd);

        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(140, 235, 100, 30);
        add(btnUpdate);

        btnDelete = new JButton("Delete");
        btnDelete.setBounds(250, 235, 100, 30);
        add(btnDelete);

        btnEdit = new JButton("Edit Selected");
        btnEdit.setBounds(360, 235, 130, 30);
        add(btnEdit);

        btnClear = new JButton("Clear");
        btnClear.setBounds(500, 235, 100, 30);
        add(btnClear);

        lblSearch = new JLabel("Search (ID or name):");
        lblSearch.setBounds(30, 280, 140, 28);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(170, 280, 200, 28);
        add(txtSearch);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(380, 280, 100, 28);
        add(btnSearch);

        btnViewAll = new JButton("View All");
        btnViewAll.setBounds(490, 280, 100, 28);
        add(btnViewAll);

        mdlPatients = new ReadOnlyTableModel(new String[]{"ID", "Name", "Age", "Medical History", "Appointments"});
        tblPatients = new JTable(mdlPatients);
        tblPatients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPatients.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblPatients.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblPatients.getColumnModel().getColumn(2).setPreferredWidth(50);
        tblPatients.getColumnModel().getColumn(3).setPreferredWidth(330);
        tblPatients.getColumnModel().getColumn(4).setPreferredWidth(100);
        scpPatients = new JScrollPane(tblPatients);
        scpPatients.setBounds(30, 320, 720, 250);
        add(scpPatients);

        btnBack = new JButton("Back to Menu");
        btnBack.setBounds(30, 590, 130, 30);
        add(btnBack);

        // Add to ActionListener
        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnEdit.addActionListener(this);
        btnClear.addActionListener(this);
        btnSearch.addActionListener(this);
        btnViewAll.addActionListener(this);
        btnBack.addActionListener(this);

        loadPatients();
        showPatients(patientTree.inorder());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnAdd){
            addPatient();
        }else if(e.getSource() == btnUpdate){
            updatePatient();
        }else if(e.getSource() == btnDelete){
            deletePatient();
        }else if(e.getSource() == btnEdit){
            editSelectedPatient();
        }else if(e.getSource() == btnClear){
            clearFields();
        }else if(e.getSource() == btnSearch){
            searchPatient();
        }else if(e.getSource() == btnViewAll){
            showPatients(patientTree.inorder());
        }else if(e.getSource() == btnBack){
            new MainMenu().setVisible(true);
            dispose();
        }
    }

    // Loads every patient (and their appointments) from MySQL into the BST
    private void loadPatients(){
        patientTree.clear();
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){

            ResultSet rs = st.executeQuery("SELECT id, name, age, medical_history FROM patients");
            while(rs.next()){
                patientTree.insert(new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("medical_history")));
            }
            rs.close();

            ResultSet rsAppt = st.executeQuery("SELECT appointment_id, patient_id, doctor_id, appt_date, urgency, status, treatment FROM appointments");
            while(rsAppt.next()){
                Patient p = patientTree.search(rsAppt.getInt("patient_id"));
                if(p != null){
                    p.addAppointment(Appointment.fromResultSet(rsAppt));
                }
            }
            rsAppt.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load patients: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Fills the table with the given patients
    private void showPatients(LinkedList<Patient> list){
        mdlPatients.setRowCount(0);
        for(Patient p : list){
            mdlPatients.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getMedicalHistory(), p.getAppointments().size()});
        }
    }

    // Reads and validates the input fields, returns null when something is wrong
    private Patient readPatient(int id){
        try{
            String name = txtName.getText().trim();
            int age = Integer.parseInt(txtAge.getText().trim());
            String history = txaHistory.getText().trim();

            if(name.isEmpty() || age < 0 || age > 150){
                JOptionPane.showMessageDialog(this, "Name is required and age must be 0-150.");
                return null;
            }
            return new Patient(id, name, age, history);
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Age must be a whole number.");
            return null;
        }
    }

    // Returns the ID of the selected table row, or -1 when nothing is selected
    private int getSelectedPatientId(){
        int row = tblPatients.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Select a patient in the table first.");
            return -1;
        }
        return Integer.parseInt(String.valueOf(mdlPatients.getValueAt(row, 0)));
    }

    private void addPatient(){
        if(!txtId.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "A patient is loaded for editing. Press Clear before adding a new patient.");
            return;
        }
        Patient p = readPatient(0);
        if(p == null){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO patients (name, age, medical_history) VALUES (?, ?, ?)",
                                                         Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getMedicalHistory());
            ps.executeUpdate();

            // MySQL generates the ID
            ResultSet keys = ps.getGeneratedKeys();
            if(keys.next()){
                int newId = keys.getInt(1);
                patientTree.insert(new Patient(newId, p.getName(), p.getAge(), p.getMedicalHistory()));
                JOptionPane.showMessageDialog(this, "Patient added. Generated Patient ID: " + newId);
            }
            clearFields();
            showPatients(patientTree.inorder());
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not add patient: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedPatient(){
        int id = getSelectedPatientId();
        if(id == -1){
            return;
        }
        Patient p = patientTree.search(id);
        if(p != null){
            txtId.setText(String.valueOf(p.getId()));
            txtName.setText(p.getName());
            txtAge.setText(String.valueOf(p.getAge()));
            txaHistory.setText(p.getMedicalHistory());
        }
    }

    private void updatePatient(){
        if(txtId.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Select a patient in the table, press Edit Selected, change the details, then press Update.");
            return;
        }
        int id = Integer.parseInt(txtId.getText().trim());
        Patient p = readPatient(id);
        Patient existing = patientTree.search(id);
        if(p == null){
            return;
        }
        if(existing == null){
            JOptionPane.showMessageDialog(this, "That patient no longer exists.");
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE patients SET name = ?, age = ?, medical_history = ? WHERE id = ?")){
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getMedicalHistory());
            ps.setInt(4, id);
            ps.executeUpdate();

            p.setAppointments(existing.getAppointments());
            patientTree.insert(p);
            JOptionPane.showMessageDialog(this, "Patient updated.");
            clearFields();
            showPatients(patientTree.inorder());
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not update patient: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePatient(){
        int id = getSelectedPatientId();
        if(id == -1){
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete patient " + id + " and all of their appointments?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM patients WHERE id = ?")){
            ps.setInt(1, id);
            ps.executeUpdate();

            patientTree.delete(id);
            JOptionPane.showMessageDialog(this, "Patient deleted.");
            clearFields();
            showPatients(patientTree.inorder());
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not delete patient: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchPatient(){
        String text = txtSearch.getText().trim();
        if(text.isEmpty()){
            JOptionPane.showMessageDialog(this, "Type a patient ID or part of a name to search.");
            return;
        }
        LinkedList<Patient> results = new LinkedList<>();
        if(text.matches("\\d{1,9}")){
            // ID search uses the binary search tree
            Patient p = patientTree.search(Integer.parseInt(text));
            if(p != null){
                results.add(p);
            }
        }else{
            results = patientTree.searchByName(text);
        }
        if(results.isEmpty()){
            JOptionPane.showMessageDialog(this, "No patient found.");
        }else{
            showPatients(results);
        }
    }

    private void clearFields(){
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txaHistory.setText("");
        txtSearch.setText("");
        tblPatients.clearSelection();
    }
}