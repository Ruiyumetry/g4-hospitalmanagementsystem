package com.mycompany.hospitalmanagement;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Appointment {

    // Urgency level 1 = most urgent (used by the priority queue)
    public static final String[] URGENCY_LEVELS = {"Critical", "High", "Medium", "Low"};

    private int appointmentId;
    private int patientId;
    private int doctorId;
    private String date;
    private int urgency;
    private String status;
    private String treatment;

    public Appointment(int appointmentId, int patientId, int doctorId, String date, int urgency, String status, String treatment){
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.urgency = urgency;
        this.status = status;
        this.treatment = (treatment == null) ? "" : treatment;
    }

    // Builds an Appointment from the current row of a ResultSet
    public static Appointment fromResultSet(ResultSet rs) throws SQLException {
        return new Appointment(rs.getInt("appointment_id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                               rs.getString("appt_date"), rs.getInt("urgency"), rs.getString("status"),
                               rs.getString("treatment"));
    }

    public int getAppointmentId(){ return appointmentId; }
    public int getPatientId(){ return patientId; }
    public int getDoctorId(){ return doctorId; }
    public String getDate(){ return date; }
    public int getUrgency(){ return urgency; }
    public String getStatus(){ return status; }
    public String getTreatment(){ return treatment; }

    public String getUrgencyLabel(){
        return URGENCY_LEVELS[urgency - 1];
    }

    @Override
    public String toString(){
        return "Appointment #" + appointmentId + " | Patient ID: " + patientId + " | Doctor ID: " + doctorId
             + " | Date: " + date + " | Urgency: " + getUrgencyLabel() + " | Status: " + status + "\n";
    }
}