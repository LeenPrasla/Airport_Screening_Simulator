// CLASS: ShiftCompleteEvent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents the moment an agent’s shift ends. If the agent is still working
// on a passenger at this instant, the line remains closed to new arrivals but
// the agent finishes the current work; otherwise the line is marked unstaffed,
// closed, and the agent reference is cleared. Triggers a ChangeLineUpEvent to
// redistribute any remaining passengers in the line.
//-----------------------------------------
public class ShiftCompleteEvent extends Event {
    private int securityLineOpen;
    
    //------------------------------------------------------
    // ShiftCompleteEvent
    //
    // PURPOSE:
    //   Construct a ShiftCompleteEvent for a specific line/agent at a time.
    //
    // PARAMETERS:
    //   currentTime      - simulation time for this shift-completion event
    //   securityLineOpen - index of the impacted security line
    //   agent            - agent whose shift is completing
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public ShiftCompleteEvent(int currentTime, int securityLineOpen, Agent agent) {
        super(currentTime, agent);

        this.securityLineOpen = securityLineOpen;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Finalize the agent’s shift and update line status:
    //     - If agent is still working: prevent new arrivals and mark line closed,
    //       but keep it staffed until the current passenger finishes.
    //     - Else: mark unstaffed, closed to arrivals, and clear the agent ref.
    //   Then schedule a ChangeLineUpEvent (currentTime + 1) to redistribute
    //   any queued passengers from this line.
    //   Finally, print a log message.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - global future events list
    //   securityLines              - array of per-line queues
    //   securityLinesAvailable     - per-line availability flags (true = idle)
    //   secondaryAreaQueue         - queue for secondary screening
    //   numInterviewRoomsAvailable - interview room availability
    //   passengersMissedFlight     - collection for missed flights
    //   passengersArrested         - collection for arrest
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
        if (this.getAgent().getIsWorking()) {
            securityLinesAvailable[securityLineOpen] = false; // no more passengers can come
            securityLinesStatus[securityLineOpen] = false;
        } else {
            isStaffed[securityLineOpen] = false;
            securityLinesAvailable[securityLineOpen] = false; // no more passengers can come
            securityLinesStatus[securityLineOpen] = false;
            securityLineAgents[securityLineOpen] = null;

        }
        
        ChangeLineUpEvent clup = new ChangeLineUpEvent(currentTime + 1, securityLineOpen, getAgent());
        eventList.appendOrderly(clup);

        System.out.printf("Time   " + currentTime + this.toString() + " Is working?: " + this.getAgent().getIsWorking() + " ********** \n");
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Create a human-readable description of this shift completion.
    //
    // RETURNS:
    //   String - formatted message for logs
    //------------------------------------------------------
    public String toString() {
        String s = " Agent " + this.getAgent().getID() + " completed shift.";
        return s;
    }

}
