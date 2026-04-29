// CLASS: ChangeLineUpEvent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents the event where an agent finishes a line and its queued passengers
// are redistributed to other staffed/open security lines. Passengers are moved
// to the shortest eligible line, preferring currently-available lines; if the
// chosen line is available, a StartSearchEvent is scheduled immediately (+1).
//-----------------------------------------
public class ChangeLineUpEvent extends Event{
    private int securityLineOpen;

    //------------------------------------------------------
    // ChangeLineUpEvent
    //
    // PURPOSE:
    //   Construct a ChangeLineUpEvent for a given line at a given time,
    //   triggered by a specific agent finishing that line.
    //
    // PARAMETERS:
    //   currentTime      - simulation time for this event
    //   securityLineOpen - index of the line to drain/redistribute
    //   agent            - agent associated with the changeover
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public ChangeLineUpEvent(int currentTime, int securityLineOpen, Agent agent) {
        super(currentTime, agent);

        this.securityLineOpen = securityLineOpen; 
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Drain the closing line by moving its waiting passengers to other
    //   staffed/open lines, choosing the shortest destination. If the target
    //   line is available, schedule a StartSearchEvent for currentTime + 1;
    //   otherwise enqueue the passenger there. Print a log message afterward.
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
        while(!securityLines[securityLineOpen].isEmpty()) {
            if (securityLines[securityLineOpen].peek() instanceof ArrivalEventPassenger) {
                ArrivalEventPassenger aep = (ArrivalEventPassenger) securityLines[securityLineOpen].dequeue();
                int index = chooseShortLine(securityLines, securityLinesAvailable, isStaffed, securityLinesStatus);
                aep.getPassenger().setSecurityLineNum(index);
                if (securityLinesAvailable[index]) {
                    StartSearchEvent sse = new StartSearchEvent(currentTime + 1, aep.getPassenger());
                    securityLineAgents[index].setIsWorking(true);
                    securityLinesAvailable[index] = false;
                    eventList.appendOrderly(sse);

                } else {
                    securityLines[index].appendOrderly(aep);
                }
            }
        }

        System.out.printf("Time   " + currentTime + this.toString());
    }

    //------------------------------------------------------
    // chooseShortLine
    //
    // PURPOSE:
    //   Select the best destination line for redistribution.
    //   Preference order:
    //     1) Among eligible lines (staffed, open, not the closing line),
    //        prefer lines that are currently available, picking the one with
    //        the smallest queue size.
    //     2) If no available lines exist, pick the shortest eligible line.
    //
    // PARAMETERS:
    //   securityLines          - array of per-line queues
    //   securityLinesAvailable - per-line availability flags
    //   isStaffed              - per-line staffing flags
    //   securityLinesStatus    - per-line open/closed status
    //
    // RETURNS:
    //   int - index of the chosen line (or -1 if none found)
    //------------------------------------------------------
    private int chooseShortLine(LinkedList[] securityLines, boolean[] securityLinesAvailable, boolean[] isStaffed, boolean[] securityLinesStatus) {
        int min = Integer.MAX_VALUE;
        int index = -1;
        boolean foundAvailable = false;

        for (int i = 0; i < securityLines.length; i++) {
            // First priority given if there are available lines
            if (securityLinesAvailable[i] && isStaffed[i] && i != securityLineOpen && securityLinesStatus[i]) {
                if (!foundAvailable || securityLines[i].getSize() < min) {
                    min = securityLines[i].getSize();
                    index = i;
                    foundAvailable = true;
                }
            }
            // If no available lines are found, pick shortest one
            else if (!foundAvailable && securityLines[i].getSize() < min && isStaffed[i] && i != securityLineOpen && securityLinesStatus[i]) {
                min = securityLines[i].getSize();
                index = i;
            }
        }
        return index;
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Create a human-readable description of this change-line event.
    //
    // RETURNS:
    //   String - formatted message for logs
    //------------------------------------------------------
    public String toString() {
        return ": Agent " + this.getAgent().getID() + " done with the shift, completed all passengers enqueue. Line " + securityLineOpen + "freed\n";
    }
}
