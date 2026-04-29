// CLASS: ArrivalEventAgent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents an agent’s shift arrival in the airport simulation.
// When processed, the target security line is marked staffed/available/open,
// its last-open time is updated, and a ShiftCompleteEvent is scheduled
// at the agent’s end-of-shift time. A log message is printed.
//-----------------------------------------
public class ArrivalEventAgent extends Event {
    private int securityLineOpen;

    //------------------------------------------------------
    // ArrivalEventAgent
    //
    // PURPOSE:
    //   Construct an ArrivalEventAgent at a given time for a given agent
    //   assigned to a specific security line.
    //
    // PARAMETERS:
    //   currentTime      - simulation time for this agent arrival event
    //   agent            - the agent starting their shift
    //   securityLineOpen - index of the security line to open/staff
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public ArrivalEventAgent(int currentTime, Agent agent, int securityLineOpen) {
        super(currentTime , agent);

        this.securityLineOpen = securityLineOpen;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Activate staffing for the specified security line:
    //   1) Mark line staffed/available/open and record last open time.
    //   2) Schedule a ShiftCompleteEvent at the agent’s end-of-shift time.
    //   3) Print an arrival log message.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - global future events list
    //   securityLines              - array of per-line queues
    //   securityLinesAvailable     - per-line availability flags (true = free)
    //   secondaryAreaQueue         - queue for secondary screening 
    //   numInterviewRoomsAvailable - interview room availability 
    //   passengersMissedFlight     - collection for missed flights
    //   passengersArrested         - collection for arrests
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
        isStaffed[securityLineOpen] = true;
        securityLinesAvailable[securityLineOpen] = true;
        securityLinesStatus[securityLineOpen] = true;
        securityLinesLastOpenTime[securityLineOpen] = currentTime;

        ShiftCompleteEvent sce = new ShiftCompleteEvent(getAgent().getEndShiftTime(), securityLineOpen, getAgent());
        eventList.appendOrderly(sce);

        System.out.printf("Time   " + currentTime + this.toString());
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Create a human-readable description of this agent’s arrival.
    //
    // RETURNS:
    //   String - formatted message for logs
    //------------------------------------------------------
    public String toString() {
        return ": Agent " + this.getAgent().getID() + " arrives working on line " + securityLineOpen + " will be done at " + this.getAgent().getEndShiftTime() + "******\n"; 
    }
}
