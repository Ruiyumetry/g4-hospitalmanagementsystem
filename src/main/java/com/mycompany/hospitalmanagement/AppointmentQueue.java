package com.mycompany.hospitalmanagement;

import java.util.LinkedList;
import java.util.PriorityQueue;

// Priority queue: most urgent appointment first, then earliest date, then lowest ID
public class AppointmentQueue {

    private PriorityQueue<Appointment> queue;

    public AppointmentQueue(){
        queue = new PriorityQueue<>((a, b) -> {
            if(a.getUrgency() != b.getUrgency()){
                return Integer.compare(a.getUrgency(), b.getUrgency());
            }
            int byDate = a.getDate().compareTo(b.getDate());
            if(byDate != 0){
                return byDate;
            }
            return Integer.compare(a.getAppointmentId(), b.getAppointmentId());
        });
    }

    public void add(Appointment appointment){
        queue.add(appointment);
    }

    public Appointment peek(){
        return queue.peek();
    }

    public Appointment poll(){
        return queue.poll();
    }

    public boolean isEmpty(){
        return queue.isEmpty();
    }

    public int size(){
        return queue.size();
    }

    public void clear(){
        queue.clear();
    }

    // Returns the appointments in priority order without emptying the real queue
    public LinkedList<Appointment> getOrderedList(){
        PriorityQueue<Appointment> copy = new PriorityQueue<>(queue);
        LinkedList<Appointment> list = new LinkedList<>();
        while(!copy.isEmpty()){
            list.add(copy.poll());
        }
        return list;
    }
}