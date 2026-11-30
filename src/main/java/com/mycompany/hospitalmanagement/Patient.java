package com.mycompany.hospitalmanagement;

import java.util.LinkedList;

public class Patient {

    private int id;
    private String name;
    private int age;
    private String medicalHistory;
    private LinkedList<Appointment> appointments;

    public Patient(int id, String name, int age, String medicalHistory){
        this.id = id;
        this.name = name;
        this.age = age;
        this.medicalHistory = (medicalHistory == null) ? "" : medicalHistory;
        this.appointments = new LinkedList<>();
    }

    public int getId(){ return id; }
    public String getName(){ return name; }
    public int getAge(){ return age; }
    public String getMedicalHistory(){ return medicalHistory; }
    public LinkedList<Appointment> getAppointments(){ return appointments; }

    public void setName(String name){ this.name = name; }
    public void setAge(int age){ this.age = age; }
    public void setMedicalHistory(String medicalHistory){ this.medicalHistory = medicalHistory; }
    public void setAppointments(LinkedList<Appointment> appointments){ this.appointments = appointments; }

    public void addAppointment(Appointment appointment){
        appointments.add(appointment);
    }

    @Override
    public String toString(){
        return "ID: " + id + " | Name: " + name + " | Age: " + age + " | Appointments: " + appointments.size() + "\n"
             + "    History: " + (medicalHistory.isEmpty() ? "(none)" : medicalHistory) + "\n";
    }
}