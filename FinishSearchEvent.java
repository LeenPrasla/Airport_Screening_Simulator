// CLASS: FinishSearchEvent
//
// Author: Leen Prasla, 80164647
//
// REMARKS:
// Represents the moment a passenger finishes primary security screening.
// Depending on the outcome, the passenger may:
//   - rejoin a line after a fixed delay (improper carry-on found),
//   - be escorted to secondary screening (suspicious),
//   - or be released (and possibly recorded as having missed a flight).
// Also frees the originating security line so the next search may start.

public class FinishSearchEvent extends Event {

    private final int QUEUE_REJOIN_INAPPROPRIATE_CARRYON_TIME = 8;
    private final int ESCORT_TIME = 2; 
    private final int SUSPICION_TIME_INCREASE = 10; 
    private boolean hadInappropriateItem; // Tracks if in appropriate item was carried for printing
    private boolean wasSuspicious;
    private int waitTime; // How long this passenger waited before search started

    //------------------------------------------------------
    // FinishSearchEvent
    //
    // PURPOSE:
    //   Construct a FinishSearchEvent.
    //
    // PARAMETERS:
    //   executionTime - simulation time when this finish occurs
    //   passenger     - passenger who just finished the search
    //   waitTime      - time the passenger waited before their search
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public FinishSearchEvent(int executionTime, Passenger passenger, int waitTime){
        super(executionTime, passenger);
        this.hadInappropriateItem = false;
        this.wasSuspicious = false;
        this.waitTime = waitTime;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Handle outcomes after primary search:
    //     1) If improper carry-on found:
    //          - increment agent carry-on rejection count,
    //          - choose a (short/available) line,
    //          - schedule a re-arrival after a fixed delay,
    //          - add suspicion factor.
    //     2) Else if suspicious:
    //          - schedule an EnterSecondaryArea after escort time.
    //     3) Else:
    //          - release passenger; record missed flight if applicable.
    //   Also updates passenger timing stats and frees the line if staffed.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - ordered future events list
    //   securityLines              - per-line queues
    //   securityLinesAvailable     - line availability flags (true = idle)
    //   secondaryAreaQueue         - queue for secondary screening entries
    //   numInterviewRoomsAvailable - interview room availability
    //   passengersMissedFlight     - collection for missed flights
    //   passengersArrested         - collection for arrests
    //   isStaffed                  - per-line staffing flags
    //   securityLineAgents         - per-line agent references
    //   securityLinesStatus        - per-line open/closed status
    //   securityLinesOpenCount     - per-line open duration accumulator
    //   securityLinesLastOpenTime  - per-line last-open timestamp
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime) {
        securityLineAgents[this.getPassenger().getSecurityLineNum()].setIsWorking(false);
        boolean flag = false;
        if (securityLineAgents[this.getPassenger().getSecurityLineNum()].getEndShiftTime() < currentTime) {
            isStaffed[this.getPassenger().getSecurityLineNum()] = false;
            securityLinesOpenCount[this.getPassenger().getSecurityLineNum()] += (currentTime - securityLinesLastOpenTime[this.getPassenger().getSecurityLineNum()]);
            flag = true;
        }

        int origSecurityLine = getPassenger().getSecurityLineNum();

        if (getPassenger().getInapproriateCarryon() < 50) {
            securityLineAgents[origSecurityLine].addCarryOnRejected();
            int index = this.chooseShortLine(securityLines, securityLinesAvailable, isStaffed, securityLinesStatus);
            ArrivalEventPassenger ae = new ArrivalEventPassenger(currentTime + QUEUE_REJOIN_INAPPROPRIATE_CARRYON_TIME, getPassenger(), index, false);
            ae.setArrivingAgain(true);
            ae.getPassenger().setSecurityLineNum(index);
            securityLines[index].appendOrderly(ae);
            getPassenger().addSuspicionFactor(SUSPICION_TIME_INCREASE);
            hadInappropriateItem = true;
        } else if (getPassenger().getSuspiciousFactor() > securityLineAgents[getPassenger().getSecurityLineNum()].getThreshold()) {
            // If suspicious then schedule an EnterSecondaryArea event after escort
            wasSuspicious = true;
            EnterSecondaryArea esa = new EnterSecondaryArea(currentTime + ESCORT_TIME, this.getPassenger());
            secondaryAreaQueue.appendOrderly(esa);
        } else {
            // Otherwise, release passenger and record missed flight if applicable.
            getPassenger().setExitTime(currentTime);
            if (currentTime > getPassenger().getFlightTime()) {
                passengersMissedFlight.appendOrderly(getPassenger());
            }
        }

        // Calculate First Finish Time
        if (getPassenger().getFirstSearchFinishTime() == -1) {
            getPassenger().setFirstSearchFinishTime(currentTime);
        }
        // Add wait time to the passenger's total wait time
        getPassenger().addWaitTime(waitTime);
        
        if (isStaffed[origSecurityLine]) {
            securityLinesAvailable[origSecurityLine] = true;

        }
        System.out.println("Time   " + currentTime + ": " + this.toString());
        if (flag) {
            securityLineAgents[origSecurityLine].calculateTotalTimeSpent(currentTime);
            securityLineAgents[origSecurityLine] = null;
        }
    }

    //------------------------------------------------------
    // getFinishWaitTime
    //
    // PURPOSE:
    //   Return the wait time recorded for this passenger's search.
    //
    // RETURNS:
    //   int - wait time
    //------------------------------------------------------
    public int getFinishWaitTime() {
        return waitTime;
    }

    //------------------------------------------------------
    // chooseShortLine
    //
    // PURPOSE:
    //   Choose the best destination line:
    //     - Prefer any staffed & open line that is currently available,
    //       picking the fewest-queued among them.
    //     - If none are available, choose the overall shortest staffed & open line.
    //
    // PARAMETERS:
    //   securityLines          - array of per-line queues
    //   securityLinesAvailable - availability flags per line
    //   isStaffed              - staffing flags per line
    //   securityLinesStatus    - open/closed status per line
    //
    // RETURNS:
    //   int - index of chosen line (or -1 if none found)
    //------------------------------------------------------
    private int chooseShortLine(LinkedList[] securityLines, boolean[] securityLinesAvailable, boolean[] isStaffed, boolean[] securityLinesStatus) {
        int min = Integer.MAX_VALUE;
        int index = -1;
        boolean foundAvailable = false;

        for (int i = 0; i < securityLines.length; i++) {
            // First priority given if there are available lines
            if (securityLinesAvailable[i] && isStaffed[i] && securityLinesStatus[i]) {
                if (!foundAvailable || securityLines[i].getSize() < min) {
                    min = securityLines[i].getSize();
                    index = i;
                    foundAvailable = true;
                }
            }
            // If no available lines are found, pick shortest one
            else if (!foundAvailable && securityLines[i].getSize() < min && isStaffed[i] && securityLinesStatus[i]) {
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
    //   Log of the finish outcome (rejected, secondary, or released).
    //
    // RETURNS:
    //   String - formatted description
    //------------------------------------------------------
    public String toString() {
        String s = "Passenger "+ getPassenger().getID() + " finishes search (line " + getPassenger().getSecurityLineNum();
        if(hadInappropriateItem) {
            s +=  " - result: improper checked baggage found, passenger rejected)";
            hadInappropriateItem = false;
        } else if(wasSuspicious) {
            s += " - result: passenger is suspicious, secondary screening needed)";
            wasSuspicious = false;
        } 
        else {
            s += " - result: released, spent "+ waitTime +" units waiting)";
        }
        return s;
    }
}
