import java.util.Scanner;
//-----------------------------------------
// NAME        : Leen Prasla
// STUDENT NUMBER : 8016647
// COURSE       : COMP 2150
// INSTRUCTOR   : John Anderson
// ASSIGNMENT   : Assignment 3
// QUESTION     : Question 1     
// 
// REMARKS: 
// This program simulates the operation of security lines at the 
// Franz Kafka International Airport using an event-driven simulation.
// It reads passenger arrival data from a file, processes various events
// (arrivals, searches, and interviews), and outputs simulation results 
// showing how much passengers waited in the system.
//-----------------------------------------

public class Main {
    public static void main(String[] args) {
        // InputStreamReader inStream;
        // inStream = new InputStreamReader(System.in);
        Scanner s = new Scanner(System.in);
        System.out.println("Please enter input file name:");
        String filename = s.nextLine();

        Simulation sim = new Simulation(s, filename);
        sim.startSimulation();    
        s.close();

    }

}