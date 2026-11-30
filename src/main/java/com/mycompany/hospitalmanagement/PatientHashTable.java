package com.mycompany.hospitalmanagement;

import java.util.LinkedList;

// Hash table (separate chaining) used for quick patient verification
public class PatientHashTable {

    private LinkedList<Patient>[] table;
    private int capacity;

    @SuppressWarnings("unchecked")
    public PatientHashTable(int capacity){
        this.capacity = capacity;
        table = new LinkedList[capacity];
        for(int i = 0; i < capacity; i++){
            table[i] = new LinkedList<>();
        }
    }

    private int hash(int id){
        return (id & 0x7fffffff) % capacity;
    }

    public void put(Patient patient){
        LinkedList<Patient> bucket = table[hash(patient.getId())];
        for(int i = 0; i < bucket.size(); i++){
            if(bucket.get(i).getId() == patient.getId()){
                bucket.set(i, patient);
                return;
            }
        }
        bucket.add(patient);
    }

    public Patient get(int id){
        for(Patient p : table[hash(id)]){
            if(p.getId() == id){
                return p;
            }
        }
        return null;
    }

    // A patient is verified when the ID exists and the name matches
    public boolean verify(int id, String name){
        Patient p = get(id);
        return p != null && p.getName().equalsIgnoreCase(name.trim());
    }

    public void clear(){
        for(int i = 0; i < capacity; i++){
            table[i].clear();
        }
    }
}