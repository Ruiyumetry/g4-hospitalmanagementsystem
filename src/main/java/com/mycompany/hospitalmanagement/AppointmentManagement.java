package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedList;
import javax.swing.*;

public class AppointmentManagement extends JFrame implements ActionListener{

    private JLabel hdrAppointments, lblSearch, lblHint, lblDoctor, lblDate, lblDateHint, lblUrgency, lblTreatment;
    private JTextField txtSearch, txtDate;
    private JTextArea txaTreatment;
    private JScrollPane scpPatients, scpTreatment, scpAppointments;
    private JTable tblPatients, tblAppointments;
    private ReadOnlyTableModel mdlPatients, mdlAppointments;
    private JComboBox<String> cmbDoctor, cmbUrgency;
    private JButton btnSearch, btnShowAll, btnSchedule, btnCallNext, btnComplete, btnCancel, btnViewQueue, btnViewAll, btnClear, btnBack;
    private PatientBST patientTree = new PatientBST();
    private PatientHashTable patientHash = new PatientHashTable(101);
    private AppointmentQueue appointmentQueue = new AppointmentQueue();
    private LinkedList<Doctor> doctors = new LinkedList<>();

    AppointmentManagement(){
        setSize(900, 710);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Header
        hdrAppointments = new JLabel("Appointment Management");
        hdrAppointments.setBounds(350, 10, 250, 30);
        add(hdrAppointments);

        lblSearch = new JLabel("Find patient by name:");
        lblSearch.setBounds(30, 50, 150, 28);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(180, 50, 220, 28);
        add(txtSearch);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(410, 50, 90, 28);
        add(btnSearch);

        btnShowAll = new JButton("Show All");
        btnShowAll.setBounds(510, 50, 100, 28);
        add(btnShowAll);

        mdlPatients = new ReadOnlyTableModel(new String[]{"Patient ID", "Name", "Age"});
        tblPatients = new JTable(mdlPatients);
        tblPatients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scpPatients = new JScrollPane(tblPatients);
        scpPatients.setBounds(30, 85, 820, 120);
        add(scpPatients);

        lblHint = new JLabel("Click a patient row, choose the doctor, date and urgency, then press Verify & Schedule.");
        lblHint.setBounds(30, 207, 700, 22);
        add(lblHint);

        lblDoctor = new JLabel("Doctor:");
        lblDoctor.setBounds(30, 235, 100, 28);
        add(lblDoctor);

        cmbDoctor = new JComboBox<>();
        cmbDoctor.setBounds(130, 235, 330, 28);
        add(cmbDoctor);

        lblDate = new JLabel("Date:");
        lblDate.setBounds(480, 235, 50, 28);
        add(lblDate);

        txtDate = new JTextField();
        txtDate.setBounds(530, 235, 110, 28);
        add(txtDate);

        lblDateHint = new JLabel("(yyyy-mm-dd)");
        lblDateHint.setBounds(650, 235, 120, 28);
        add(lblDateHint);

        lblUrgency = new JLabel("Urgency:");
        lblUrgency.setBounds(30, 270, 100, 28);
        add(lblUrgency);

        cmbUrgency = new JComboBox<>(Appointment.URGENCY_LEVELS);
        cmbUrgency.setBounds(130, 270, 150, 28);
        add(cmbUrgency);

        lblTreatment = new JLabel("Treatment Notes:");
        lblTreatment.setBounds(30, 305, 100, 28);
        add(lblTreatment);

        txaTreatment = new JTextArea();
        scpTreatment = new JScrollPane(txaTreatment);
        scpTreatment.setBounds(130, 305, 520, 50);
        add(scpTreatment);

        btnSchedule = new JButton("Verify & Schedule");
        btnSchedule.setBounds(30, 370, 170, 30);
        add(btnSchedule);

        btnCallNext = new JButton("Call Next Patient");
        btnCallNext.setBounds(210, 370, 160, 30);
        add(btnCallNext);

        btnComplete = new JButton("Complete Visit");
        btnComplete.setBounds(380, 370, 140, 30);
        add(btnComplete);

        btnCancel = new JButton("Cancel Appointment");
        btnCancel.setBounds(530, 370, 150, 30);
        add(btnCancel);

        btnViewQueue = new JButton("View Queue");
        btnViewQueue.setBounds(30, 410, 170, 30);
        add(btnViewQueue);

        btnViewAll = new JButton("All Appointments");
        btnViewAll.setBounds(210, 410, 160, 30);
        add(btnViewAll);

        btnClear = new JButton("Clear");
        btnClear.setBounds(380, 410, 140, 30);
        add(btnClear);

        btnBack = new JButton("Back to Menu");
        btnBack.setBounds(530, 410, 150, 30);
        add(btnBack);

        mdlAppointments = new ReadOnlyTableModel(new String[]{"Appt ID", "Patient", "Doctor", "Date", "Urgency", "Status", "Treatment"});
        tblAppointments = new JTable(mdlAppointments);
        tblAppointments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAppointments.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblAppointments.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblAppointments.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblAppointments.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblAppointments.getColumnModel().getColumn(4).setPreferredWidth(70);
        tblAppointments.getColumnModel().getColumn(5).setPreferredWidth(80);
        tblAppointments.getColumnModel().getColumn(6).setPreferredWidth(220);
        scpAppointments = new JScrollPane(tblAppointments);
        scpAppointments.setBounds(30, 455, 820, 190);
        add(scpAppointments);

        // Add to ActionListener
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);
        btnSchedule.addActionListener(this);
        btnCallNext.addActionListener(this);
        btnComplete.addActionListener(this);
        btnCancel.addActionListener(this);
        btnViewQueue.addActionListener(this);
        btnViewAll.addActionListener(this);
        btnClear.addActionListener(this);
        btnBack.addActionListener(this);

        loadPatients();
        loadDoctors();
        loadQueue();
        showPatients(patientTree.inorder());
        showQueue();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnSearch){
            searchPatients();
        }else if(e.getSource() == btnShowAll){
            showPatients(patientTree.inorder());
        }else if(e.getSource() == btnSchedule){
            scheduleAppointment();
        }else if(e.getSource() == btnCallNext){
            callNextPatient();
        }else if(e.getSource() == btnComplete){
            completeAppointment();
        }else if(e.getSource() == btnCancel){
            cancelAppointment();
        }else if(e.getSource() == btnViewQueue){
            showQueue();
        }else if(e.getSource() == btnViewAll){
            showAllAppointments();
        }else if(e.getSource() == btnClear){
            clearFields();
        }else if(e.getSource() == btnBack){
            new MainMenu().setVisible(true);
            dispose();
        }
    }

    // Puts every patient in the BST (for searching by name) and the hash table (for verification)
    private void loadPatients(){
        patientTree.clear();
        patientHash.clear();
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT id, name, age, medical_history FROM patients");
            while(rs.next()){
                Patient p = new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("medical_history"));
                patientTree.insert(p);
                patientHash.put(p);
            }
            rs.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load patients: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDoctors(){
        doctors.clear();
        cmbDoctor.removeAllItems();
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT id, name, specialty FROM doctors ORDER BY id");
            while(rs.next()){
                Doctor d = new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("specialty"));
                doctors.add(d);
                cmbDoctor.addItem(d.getId() + " - " + d.getName() + " (" + d.getSpecialty() + ")");
            }
            rs.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load doctors: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Puts every scheduled appointment in the priority queue
    private void loadQueue(){
        appointmentQueue.clear();
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT appointment_id, patient_id, doctor_id, appt_date, urgency, status, treatment "
                                         + "FROM appointments WHERE status = 'Scheduled'");
            while(rs.next()){
                appointmentQueue.add(Appointment.fromResultSet(rs));
            }
            rs.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load appointments: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPatients(LinkedList<Patient> list){
        mdlPatients.setRowCount(0);
        for(Patient p : list){
            mdlPatients.addRow(new Object[]{p.getId(), p.getName(), p.getAge()});
        }
    }

    private String patientName(int id){
        Patient p = patientHash.get(id);
        return (p == null) ? "(deleted)" : p.getName();
    }

    private String doctorName(int id){
        for(Doctor d : doctors){
            if(d.getId() == id){
                return d.getName();
            }
        }
        return "(deleted)";
    }

    // Returns the Appt ID of the selected row in the appointments table, or -1
    private int getSelectedAppointmentId(){
        int row = tblAppointments.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Select an appointment in the table first.");
            return -1;
        }
        return Integer.parseInt(String.valueOf(mdlAppointments.getValueAt(row, 0)));
    }

    private void searchPatients(){
        String text = txtSearch.getText().trim();
        if(text.isEmpty()){
            showPatients(patientTree.inorder());
            return;
        }
        LinkedList<Patient> results = patientTree.searchByName(text);
        if(results.isEmpty()){
            JOptionPane.showMessageDialog(this, "No patient found with that name.");
        }else{
            showPatients(results);
        }
    }

    private void scheduleAppointment(){
        int row = tblPatients.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Search and select a patient in the top table first.");
            return;
        }
        try{
            int patientId = Integer.parseInt(String.valueOf(mdlPatients.getValueAt(row, 0)));
            String patientName = String.valueOf(mdlPatients.getValueAt(row, 1));
            LocalDate date = LocalDate.parse(txtDate.getText().trim());

            if(cmbDoctor.getSelectedIndex() < 0){
                JOptionPane.showMessageDialog(this, "There are no doctors yet. Add a doctor first.");
                return;
            }
            // hash table lookup verifies the patient
            if(!patientHash.verify(patientId, patientName)){
                JOptionPane.showMessageDialog(this, "Patient verification failed. Please search the patient again.", "Verification Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if(date.isBefore(LocalDate.now())){
                JOptionPane.showMessageDialog(this, "The appointment date cannot be in the past.");
                return;
            }

            int doctorId = doctors.get(cmbDoctor.getSelectedIndex()).getId();
            int urgency = cmbUrgency.getSelectedIndex() + 1;

            try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("INSERT INTO appointments (patient_id, doctor_id, appt_date, urgency, status) VALUES (?, ?, ?, ?, 'Scheduled')",
                                                             Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1, patientId);
                ps.setInt(2, doctorId);
                ps.setDate(3, java.sql.Date.valueOf(date));
                ps.setInt(4, urgency);
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                int newId = keys.next() ? keys.getInt(1) : 0;

                JOptionPane.showMessageDialog(this, "Patient verified. Appointment #" + newId + " scheduled for " + patientName + ".");
                clearFields();
                loadQueue();
                showQueue();
            }
        }catch(DateTimeParseException ex){
            JOptionPane.showMessageDialog(this, "Date must look like 2026-12-31 (yyyy-mm-dd).");
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not schedule appointment: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // The head of the priority queue is the most urgent appointment
    private void callNextPatient(){
        showQueue();
        if(appointmentQueue.isEmpty()){
            JOptionPane.showMessageDialog(this, "There are no scheduled appointments in the queue.");
        }else{
            tblAppointments.setRowSelectionInterval(0, 0);
            JOptionPane.showMessageDialog(this, "The next patient is selected in the table. Type the treatment notes, then press Complete Visit.");
        }
    }

    private void completeAppointment(){
        int apptId = getSelectedAppointmentId();
        if(apptId == -1){
            return;
        }
        String treatment = txaTreatment.getText().trim();
        if(treatment.isEmpty()){
            JOptionPane.showMessageDialog(this, "Enter the treatment notes before completing the visit.");
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE appointments SET status = 'Completed', treatment = ? WHERE appointment_id = ? AND status = 'Scheduled'")){
            ps.setString(1, treatment);
            ps.setInt(2, apptId);
            int rows = ps.executeUpdate();

            if(rows == 0){
                JOptionPane.showMessageDialog(this, "Only scheduled appointments can be completed.");
            }else{
                JOptionPane.showMessageDialog(this, "Visit completed and treatment saved.");
                clearFields();
                loadQueue();
                showQueue();
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not complete appointment: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelAppointment(){
        int apptId = getSelectedAppointmentId();
        if(apptId == -1){
            return;
        }
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE appointments SET status = 'Cancelled' WHERE appointment_id = ? AND status = 'Scheduled'")){
            ps.setInt(1, apptId);
            int rows = ps.executeUpdate();

            if(rows == 0){
                JOptionPane.showMessageDialog(this, "Only scheduled appointments can be cancelled.");
            }else{
                JOptionPane.showMessageDialog(this, "Appointment cancelled.");
                clearFields();
                loadQueue();
                showQueue();
            }
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not cancel appointment: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Shows the scheduled appointments in priority order (most urgent first)
    private void showQueue(){
        mdlAppointments.setRowCount(0);
        for(Appointment a : appointmentQueue.getOrderedList()){
            mdlAppointments.addRow(new Object[]{a.getAppointmentId(), patientName(a.getPatientId()), doctorName(a.getDoctorId()),
                                                a.getDate(), a.getUrgencyLabel(), a.getStatus(), a.getTreatment()});
        }
    }

    private void showAllAppointments(){
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT a.appointment_id, p.name AS pname, d.name AS dname, a.appt_date, a.urgency, a.status, a.treatment "
                                         + "FROM appointments a JOIN patients p ON a.patient_id = p.id "
                                         + "JOIN doctors d ON a.doctor_id = d.id "
                                         + "ORDER BY a.appt_date DESC, a.appointment_id DESC");
            mdlAppointments.setRowCount(0);
            while(rs.next()){
                mdlAppointments.addRow(new Object[]{rs.getInt("appointment_id"), rs.getString("pname"), rs.getString("dname"),
                                                    rs.getString("appt_date"), Appointment.URGENCY_LEVELS[rs.getInt("urgency") - 1],
                                                    rs.getString("status"), rs.getString("treatment")});
            }
            rs.close();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this, "Could not load appointments: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields(){
        txtSearch.setText("");
        txtDate.setText("");
        txaTreatment.setText("");
        cmbUrgency.setSelectedIndex(0);
        if(cmbDoctor.getItemCount() > 0){
            cmbDoctor.setSelectedIndex(0);
        }
        tblPatients.clearSelection();
        tblAppointments.clearSelection();
        showPatients(patientTree.inorder());
    }
}