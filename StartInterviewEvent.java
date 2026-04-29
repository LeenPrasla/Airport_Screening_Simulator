// CLASS: StartInterviewEvent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents the moment a passenger begins a secondary interview.
// Schedules a FinishInterviewEvent after a fixed duration and logs how many
// interview rooms remain available at the start time.
//-----------------------------------------
public class StartInterviewEvent extends Event {
    private int availableRoom; // Room index assigned to this interview
    private final int INTERVIEW_TIME = 5;
    private int waitTime; // Time spent waiting before interview
    private int countInterviewRoomsAvailable; // used for printing

    //------------------------------------------------------
    // StartInterviewEvent
    //
    // PURPOSE:
    //   Construct a StartInterviewEvent with assigned room and wait time.
    //
    // PARAMETERS:
    //   executionTime - time the interview starts
    //   passenger     - passenger being interviewed
    //   availableRoom - index of the interview room (>= 0)
    //   waitTime      - time the passenger waited before interview
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public StartInterviewEvent(int executionTime, Passenger passenger, int availableRoom, int waitTime){
        super(executionTime, passenger);
        this.availableRoom = availableRoom;
        this.waitTime = waitTime;
        countInterviewRoomsAvailable = 0;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Schedule the corresponding FinishInterviewEvent and log the start.
    //   Assumes the room has already been marked occupied elsewhere
    //   (e.g., in EnterSecondaryArea).
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - ordered list of future events
    //   securityLines              - security lines 
    //   securityLinesAvailable     - availability of security lines 
    //   secondaryAreaQueue         - waiting queue for secondary area 
    //   numInterviewRoomsAvailable - room availability flags
    //   passengersMissedFlight     - list of missed-flight passengers 
    //   passengersArrested         - list of arrested passengers 
    //   isStaffed                  - per-line staffing flags
    //   securityLineAgents         - per-line agent references
    //   securityLinesStatus        - per-line open/closed status
    //   securityLinesOpenCount     - per-line open count metric (unused here)
    //   securityLinesLastOpenTime  - per-line last-open timestamps (unused here)
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime) {
        FinishInterviewEvent fie = new FinishInterviewEvent(currentTime + getPassenger().getSuspicionTime(), getPassenger(), availableRoom, waitTime);
        eventList.appendOrderly(fie);

        countInterviewRoomsAvailable = calculateRoomsAvailable(numInterviewRoomsAvailable);
        System.out.println("Time   " + currentTime + ": " + this.toString());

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
    // toString
    //
    // PURPOSE:
    //   Log line for the start of a secondary interview.
    //
    // RETURNS:
    //   String - formatted description including wait and rooms remaining
    //------------------------------------------------------
    public String toString() {
        String s = "Passenger " + getPassenger().getID() + " starts interview (waited " + waitTime + ", " + countInterviewRoomsAvailable + " rm(s) remain)";
        return s;
    }
}
