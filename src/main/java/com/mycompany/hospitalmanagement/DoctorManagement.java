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

public class DoctorManagement extends JFrame implements ActionListener{

    private JLabel hdrDoctors, lblId, lblName, lblSpecialty, lblSearch;
    private JTextField txtId, txtName, txtSpecialty, txtSearch;
    private JScrollPane scpDoctors;
    private JTable tblDoctors;
    private ReadOnlyTableModel mdlDoctors;
    private JButton btnAdd, btnUpdate, btnDelete, btnEdit, btnClear, btnSearch, btnViewAll, btnBack;
    private LinkedList<Doctor> doctors = new LinkedList<>();

    DoctorManagement(){
        setSize(800, 620);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Header
        hdrDoctors = new JLabel("Doctor Management");
        hdrDoctors.setBounds(320, 15, 200, 30);
        add(hdrDoctors);

        lblId = new JLabel("Doctor ID (auto):");
        lblId.setBounds(30, 55, 130, 28);
        add(lblId);

        lblName = new JLabel("Name:");
        lblName.setBounds(30, 90, 130, 28);
        add(lblName);

        lblSpecialty = new JLabel("Specialty:");
        lblSpecialty.setBounds(30, 125, 130, 28);
        add(lblSpecialty);

        txtId = new JTextField();
        txtId.setBounds(170, 55, 120, 28);
        txtId.setEditable(false);
        add(txtId);

        txtName = new JTextField();
        txtName.setBounds(170, 90, 300, 28);
        add(txtName);

        txtSpecialty = new JTextField();
        txtSpecialty.setBounds(170, 125, 300, 28);
        add(txtSpecialty);

        btnAdd = new JButton("Add");
        btnAdd.setBounds(30, 175, 100, 30);
        add(btnAdd);

        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(140, 175, 100, 30);
        add(btnUpdate);

        btnDelete = new JButton("Delete");
        btnDelete.setBounds(250, 175, 100, 30);
        add(btnDelete);

        btnEdit = new JButton("Edit Selected");
        btnEdit.setBounds(360, 175, 130, 30);
        add(btnEdit);

        btnClear = new JButton("Clear");
        btnClear.setBounds(500, 175, 100, 30);
        add(btnClear);

        lblSearch = new JLabel("Search (ID, name, specialty):");
        lblSearch.setBounds(30, 220, 190, 28);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(220, 220, 200, 28);
        add(txtSearch);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(430, 220, 100, 28);
        add(btnSearch);

        btnViewAll = new JButton("View All");
        btnViewAll.setBounds(540, 220, 100, 28);
        add(btnViewAll);

        mdlDoctors = new ReadOnlyTableModel(new String[]{"ID", "Name", "Specialty", "Patients", "Patient Names"});
        tblDoctors = new JTable(mdlDoctors);
        tblDoctors.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDoctors.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblDoctors.getColumnModel().getColumn(1).setPreferredWidth(170);
        tblDoctors.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblDoctors.getColumnModel().getColumn(3).setPreferredWidth(60);
        tblDoctors.getColumnModel().getColumn(4).setPreferredWidth(280);
        scpDoctors = new JScrollPane(tblDoctors);
        scpDoctors.setBounds(30, 260, 720, 250);
        add(scpDoctors);

        btnBack = new JButton("Back to Menu");
        btnBack.setBounds(30, 525, 130, 30);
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

        loadDoctors();
        showDoctors(doctors);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnAdd){
            addDoctor();
        }else if(e.getSource() == btnUpdate){
            updateDoctor();
        }else if(e.getSource() == btnDelete){
            deleteDoctor();
        }else if(e.getSource() == btnEdit){
            editSelectedDoctor();
        }else if(e.getSource() == btnClear){
            clearFields();
        }else if(e.getSource() == btnSearch){
            searchDoctor();
        }else if(e.getSource() == btnViewAll){
            showDoctors(doctors);
        }else if(e.getSource() == btnBack){
            new MainMenu().setVisible(true);
            dispose();
        }
    }

    // Loads doctors and the patients each doctor has appointments with
    private void loadDoctors(){
        doctors.clear();
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){

            ResultSet rs = st.executeQuery("SELECT id, name, specialty FROM doctors ORDER BY id");
            while(rs.next()){
                doctors.add(new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("specialty")));
            }
            rs.close();

            ResultSet rsPatients = st.executeQuery("SELECT DISTINCT a.doctor_id, p.id, p.name, p.age, p.medical_history "
                                                 + "FROM appointments a JOIN patients p ON a.patient_id = p.id");
            while(rsPatients.next()){
                Doctor d = findDoctor(rsPatients.getInt("doctor_id"));
                if(d != null){
                    d.addPatient(new Patient(rsPatients.getInt("id"), rsPatients.getString("name"),
                                             rsPatients.getInt("age"), rsPatients.getString("medical_history")));
                }
            }
            rsPatients.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load doctors: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Doctor findDoctor(int id){
        for(Doctor d : doctors){
            if(d.getId() == id){
                return d;
            }
        }
        return null;
    }

    // Fills the table with the given doctors
    private void showDoctors(LinkedList<Doctor> list){
        mdlDoctors.setRowCount(0);
        for(Doctor d : list){
            StringBuilder names = new StringBuilder();
            for(Patient p : d.getPatients()){
                if(names.length() > 0){
                    names.append(", ");
                }
                names.append(p.getName());
            }
            mdlDoctors.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialty(), d.getPatients().size(), names.toString()});
        }
    }

    // Returns the ID of the selected table row, or -1 when nothing is selected
    private int getSelectedDoctorId(){
        int row = tblDoctors.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Select a doctor in the table first.");
            return -1;
        }
        return Integer.parseInt(String.valueOf(mdlDoctors.getValueAt(row, 0)));
    }

    private boolean fieldsAreValid(){
        if(txtName.getText().trim().isEmpty() || txtSpecialty.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Name and specialty are required.");
            return false;
        }
        return true;
    }

    private void addDoctor(){
        if(!txtId.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "A doctor is loaded for editing. Press Clear before adding a new doctor.");
            return;
        }
        if(!fieldsAreValid()){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO doctors (name, specialty) VALUES (?, ?)",
                                                         Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtSpecialty.getText().trim());
            ps.executeUpdate();

            // MySQL generates the ID
            ResultSet keys = ps.getGeneratedKeys();
            int newId = keys.next() ? keys.getInt(1) : 0;
            JOptionPane.showMessageDialog(this, "Doctor added. Generated Doctor ID: " + newId);
            clearFields();
            loadDoctors();
            showDoctors(doctors);
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not add doctor: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedDoctor(){
        int id = getSelectedDoctorId();
        if(id == -1){
            return;
        }
        Doctor d = findDoctor(id);
        if(d != null){
            txtId.setText(String.valueOf(d.getId()));
            txtName.setText(d.getName());
            txtSpecialty.setText(d.getSpecialty());
        }
    }

    private void updateDoctor(){
        if(txtId.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Select a doctor in the table, press Edit Selected, change the details, then press Update.");
            return;
        }
        if(!fieldsAreValid()){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE doctors SET name = ?, specialty = ? WHERE id = ?")){
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtSpecialty.getText().trim());
            ps.setInt(3, Integer.parseInt(txtId.getText().trim()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor updated.");
            clearFields();
            loadDoctors();
            showDoctors(doctors);
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not update doctor: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDoctor(){
        int id = getSelectedDoctorId();
        if(id == -1){
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete doctor " + id + " and all of their appointments?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(choice != JOptionPane.YES_OPTION){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM doctors WHERE id = ?")){
            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor deleted.");
            clearFields();
            loadDoctors();
            showDoctors(doctors);
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not delete doctor: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchDoctor(){
        String text = txtSearch.getText().trim().toLowerCase();
        if(text.isEmpty()){
            JOptionPane.showMessageDialog(this, "Type a doctor ID, name or specialty to search.");
            return;
        }
        LinkedList<Doctor> results = new LinkedList<>();
        for(Doctor d : doctors){
            if(String.valueOf(d.getId()).equals(text) || d.getName().toLowerCase().contains(text)
               || d.getSpecialty().toLowerCase().contains(text)){
                results.add(d);
            }
        }
        if(results.isEmpty()){
            JOptionPane.showMessageDialog(this, "No doctor matched your search.");
        }else{
            showDoctors(results);
        }
    }

    private void clearFields(){
        txtId.setText("");
        txtName.setText("");
        txtSpecialty.setText("");
        txtSearch.setText("");
        tblDoctors.clearSelection();
    }
}