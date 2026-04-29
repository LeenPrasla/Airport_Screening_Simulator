import java.util.Random;
// CLASS: FinishInterviewEvent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents completion of a secondary interview. With a fixed probability,
// a criminal passenger is arrested; otherwise the passenger is released.
// Records wait/exit times, updates room availability, and logs the outcome.
//-----------------------------------------
public class FinishInterviewEvent extends Event {
    private int availableRoom; // room index used for this interview
    private static Random crimeCatcher = new Random(1001);
    private final int CAUGHT_PERCENT = 50;
    private boolean isArrested;
    private int waitTime; // Time spent waiting before interview
    private int countInterviewRoomsAvailable; // used for printing


    //------------------------------------------------------
    // FinishInterviewEvent
    //
    // PURPOSE:
    //   Construct a FinishInterviewEvent.
    //
    // PARAMETERS:
    //   executionTime - time the interview ends
    //   passenger     - passenger being interviewed
    //   availableRoom - index of the interview room (>= 0)
    //   waitTime      - time the passenger waited before interview
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public FinishInterviewEvent(int executionTime, Passenger passenger, int availableRoom, int waitTime){
        super(executionTime, passenger);
        this.availableRoom = availableRoom;
        this.isArrested = false;
        this.waitTime = waitTime;
        countInterviewRoomsAvailable = 0;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Decide outcome (arrest vs release), record timings, free the room,
    //   and log a message. If released and past flight time, mark as missed.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - ordered list of future events 
    //   securityLines              - security lines 
    //   securityLinesAvailable     - security line availability 
    //   secondaryAreaQueue         - secondary waiting queue 
    //   numInterviewRoomsAvailable - room availability flags; this room is freed here
    //   passengersMissedFlight     - collection of passengers who missed flights
    //   passengersArrested         - collection of arrested passengers
    //   isStaffed                  - per-line staffing flags
    //   securityLineAgents         - per-line agent references
    //   securityLinesStatus        - per-line open/closed status
    //   securityLinesOpenCount     - per-line open count metric
    //   securityLinesLastOpenTime  - per-line last-open timestamps
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime) {
        if (getPassenger().isCriminal() && (crimeCatcher.nextInt(100)+1) < CAUGHT_PERCENT) {
            // If criminal is caught
            isArrested = true;
            passengersArrested.appendOrderly(getPassenger());
        } else {
            // If not caught then check if flight missed
            if (currentTime > getPassenger().getFlightTime()) {
                passengersMissedFlight.appendOrderly(getPassenger());
            }
            
        }
        
        getPassenger().setExitTime(currentTime);
        // Add wait time to the passenger's total wait time
        getPassenger().addWaitTime(waitTime);
        countInterviewRoomsAvailable = calculateRoomsAvailable(numInterviewRoomsAvailable);
        System.out.println("Time   " + currentTime + ": " + this.toString());
        numInterviewRoomsAvailable[availableRoom] = true;
    }

    //------------------------------------------------------
    // calculateRoomsAvailable
    //
    // PURPOSE:
    //   Count how many interview rooms are currently free.
    //
    // PARAMETERS:
    //   numInterviewRoomsAvailable - boolean array of room availability
    //
    // RETURNS:
    //   int - number of rooms with value true
    //------------------------------------------------------
    public int calculateRoomsAvailable(boolean[] numInterviewRoomsAvailable) {
        int count = 0;
        for(int i = 0; i < numInterviewRoomsAvailable.length; i++) {
            if (numInterviewRoomsAvailable[i]) {
                count++;
            }
        }
        return count;
    }

    //------------------------------------------------------
    // getFinishWaitTime
    //
    // PURPOSE:
    //   Return the wait time recorded for this interview.
    //
    // RETURNS:
    //   int - wait time
    //------------------------------------------------------
    public int getFinishWaitTime() {
        return waitTime;
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Log of the interview result (arrested or released).
    //
    // RETURNS:
    //   String - formatted description
    //------------------------------------------------------
    public String toString() {
        String s = "Passenger " + getPassenger().getID() + " finishes interview (result:";

        if (isArrested) {
            s += "arrested, spent " + waitTime + " units waiting, " + countInterviewRoomsAvailable + " rm(s) remain)";
        } else {
            s += "released, spent " + waitTime + " units waiting, " + countInterviewRoomsAvailable + " rm(s) remain)";
        }
        return s;
    }
}
