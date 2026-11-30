package com.mycompany.hospitalmanagement;

import java.util.LinkedList;

public class Doctor {

    private int id;
    private String name;
    private String specialty;
    private LinkedList<Patient> patients;

    public Doctor(int id, String name, String specialty){
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.patients = new LinkedList<>();
    }

    public int getId(){ return id; }
    public String getName(){ return name; }
    public String getSpecialty(){ return specialty; }
    public LinkedList<Patient> getPatients(){ return patients; }

    public void setName(String name){ this.name = name; }
    public void setSpecialty(String specialty){ this.specialty = specialty; }

    public void addPatient(Patient patient){
        for(Patient p : patients){
            if(p.getId() == patient.getId()){
                return;
            }
        }
        patients.add(patient);
    }

    @Override
    public String toString(){
        StringBuilder names = new StringBuilder();
        for(Patient p : patients){
            if(names.length() > 0){
                names.append(", ");
            }
            names.append(p.getName());
        }
        return "ID: " + id + " | Name: " + name + " | Specialty: " + specialty + "\n"
             + "    Patients (" + patients.size() + "): " + (patients.isEmpty() ? "(none)" : names) + "\n";
    }
}