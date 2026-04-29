// CLASS: StartSearchEvent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents the moment a passenger begins their security search.
// Computes how long the search will take based on carry-ons and suspicion,
// schedules a FinishSearchEvent, and logs the action.
//-----------------------------------------
public class StartSearchEvent extends Event{

    private final int SEARCH_TIME_PER_PERSON = 1;
    private final int SEARCH_TIME_PER_CARRYON = 1;
    private final int SUSPICIOUS_FACTOR = 4;
    private int waitTime; // How long this passenger waited before search started
    private int totalTimeTaken; // total search duration computed for this passenger
    
    //------------------------------------------------------
    // StartSearchEvent
    //
    // PURPOSE:
    //   Construct a StartSearchEvent for a passenger at a given time.
    //
    // PARAMETERS:
    //   currentTime - simulation time when search starts
    //   p           - passenger starting the search
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public StartSearchEvent(int currentTime, Passenger p) {
        super(currentTime, p);
        this.waitTime = 0;
        this.totalTimeTaken = 0;

    }


    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Compute the search duration (carry-ons + base time, multiplied by
    //   a suspicion factor if applicable), compute the passenger's wait,
    //   and enqueue a FinishSearchEvent at the appropriate future time.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - ordered list of pending events
    //   securityLines              - array of queues for security lines 
    //   securityLinesAvailable     - availability of security lines
    //   secondaryAreaQueue         - queue for secondary screening 
    //   numInterviewRoomsAvailable - interview room availability 
    //   passengersMissedFlight     - list of passengers who miss flights 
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
        totalTimeTaken = (this.getPassenger().getNumCarryOns() * SEARCH_TIME_PER_CARRYON) + (SEARCH_TIME_PER_PERSON * getPassenger().getSuspicionTime());
        waitTime = calculateWaitTime(currentTime);
        FinishSearchEvent fse = new FinishSearchEvent(currentTime + totalTimeTaken,  getPassenger(), waitTime);
        eventList.appendOrderly(fse);
        securityLineAgents[this.getPassenger().getSecurityLineNum()].addPassengeSearched();

        System.out.println("Time   " + currentTime + ": " + this.toString());
    }

    //------------------------------------------------------
    // calculateWaitTime
    //
    // PURPOSE:
    //   Compute how long the passenger waited in line before the search started.
    //   We subtract 1 for the "lay bags out" delay as per spec.
    //
    // PARAMETERS:
    //   currentTime - time when search starts
    //
    // RETURNS:
    //   int - non-negative wait time
    //------------------------------------------------------
    public int calculateWaitTime(int currentTime) {
        return currentTime - getPassenger().getTimeOfArrival() - 1;
    }

    
    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Log message describing the start of the search.
    //
    // RETURNS:
    //   String - formatted description
    //------------------------------------------------------
    public String toString() {
        String s = "";
        s += "Passenger " + getPassenger().getID() + " starts search (line " + getPassenger().getSecurityLineNum() + ", waited " + waitTime;
        s += " with " + getPassenger().getNumCarryOns() + " carryons plus suspicion, requires "+ totalTimeTaken + " units)";
        return s;
    }
}
