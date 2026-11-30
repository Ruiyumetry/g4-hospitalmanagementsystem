package com.mycompany.hospitalmanagement;

import java.util.LinkedList;

// Binary search tree that organizes patients by ID
public class PatientBST {

    private static class Node {
        Patient data;
        Node left;
        Node right;

        Node(Patient data){
            this.data = data;
        }
    }

    private Node root;
    private int size = 0;

    public void insert(Patient patient){
        root = insert(root, patient);
    }

    private Node insert(Node node, Patient patient){
        if(node == null){
            size++;
            return new Node(patient);
        }
        if(patient.getId() < node.data.getId()){
            node.left = insert(node.left, patient);
        }else if(patient.getId() > node.data.getId()){
            node.right = insert(node.right, patient);
        }else{
            node.data = patient; // same ID: replace the old record
        }
        return node;
    }

    public Patient search(int id){
        Node current = root;
        while(current != null){
            if(id == current.data.getId()){
                return current.data;
            }else if(id < current.data.getId()){
                current = current.left;
            }else{
                current = current.right;
            }
        }
        return null;
    }

    public boolean delete(int id){
        if(search(id) == null){
            return false;
        }
        root = delete(root, id);
        size--;
        return true;
    }

    private Node delete(Node node, int id){
        if(node == null){
            return null;
        }
        if(id < node.data.getId()){
            node.left = delete(node.left, id);
        }else if(id > node.data.getId()){
            node.right = delete(node.right, id);
        }else{
            if(node.left == null){
                return node.right;
            }
            if(node.right == null){
                return node.left;
            }
            // two children: replace with the smallest node of the right subtree
            Node smallest = node.right;
            while(smallest.left != null){
                smallest = smallest.left;
            }
            node.data = smallest.data;
            node.right = delete(node.right, smallest.data.getId());
        }
        return node;
    }

    // In-order traversal gives patients sorted by ID
    public LinkedList<Patient> inorder(){
        LinkedList<Patient> list = new LinkedList<>();
        inorder(root, list);
        return list;
    }

    private void inorder(Node node, LinkedList<Patient> list){
        if(node != null){
            inorder(node.left, list);
            list.add(node.data);
            inorder(node.right, list);
        }
    }

    public LinkedList<Patient> searchByName(String keyword){
        LinkedList<Patient> results = new LinkedList<>();
        for(Patient p : inorder()){
            if(p.getName().toLowerCase().contains(keyword.toLowerCase())){
                results.add(p);
            }
        }
        return results;
    }

    public void clear(){
        root = null;
        size = 0;
    }

    public int getSize(){
        return size;
    }
}