// CLASS: Agent
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents a security-line agent in the airport simulation.
// Tracks shift times, workload counters, and working status,
// and supports ordering by agent ID.
//-----------------------------------------

public class Agent extends ListItem{
    private int timeOfArrival;
    private int endShiftTime;
    private int suspicionThreshold;
    private int agentSecurityLineToWork;
    private boolean isWorking;
    private int totalTimeSpent;
    private int numPassengerSearched;
    private int numCarryOnsRejected;
    private static int agentCount = 1;
    private int agentID;

    //------------------------------------------------------
    // Agent
    //
    // PURPOSE:
    //   Construct an Agent assigned to a security line with
    //   a given arrival/shift window and suspicion threshold.
    //
    // PARAMETERS:
    //   timeOfArrival        - time the agent begins shift
    //   endShiftTime         - time the agent ends shift
    //   suspicionThreshold   - threshold used to flag passengers
    //   securityLineOpen     - index of the security line to work
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public Agent(int timeOfArrival, int endShiftTime, int suspicionThreshold, int securityLineOpen) {
        this.timeOfArrival = timeOfArrival;
        this.endShiftTime = endShiftTime;
        this.suspicionThreshold = suspicionThreshold;
        this.agentSecurityLineToWork = securityLineOpen;
        this.agentID = agentCount++;
        this.totalTimeSpent = endShiftTime - timeOfArrival;
        this.numPassengerSearched = 0;
        this.numCarryOnsRejected = 0;
    }


    //------------------------------------------------------
    // calculateTotalTimeSpent
    //
    // PURPOSE:
    //   Recompute total time spent on shift up to currentTime.
    //
    // PARAMETERS:
    //   currentTime - current simulation time
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void calculateTotalTimeSpent(int currentTime) {
        totalTimeSpent = currentTime - timeOfArrival;
    }

    //------------------------------------------------------
    // getAgentSecurityLineToWork
    //
    // PURPOSE:
    //   Get the index of the security line this agent works on.
    //
    // RETURNS:
    //   int - security line index
    //------------------------------------------------------
    public int getAgentSecurityLineToWork() {
        return agentSecurityLineToWork;
    }
    
    //------------------------------------------------------
    // addPassengeSearched
    //
    // PURPOSE:
    //   Increment the counter of passengers searched by this agent.
    //
    // RETURNS:
    //   None
    //
    // NOTE:
    //   Method name kept as provided (typo preserved).
    //------------------------------------------------------
    public void addPassengeSearched() {
        numPassengerSearched++;
    }

    //------------------------------------------------------
    // getNumPassengerSearched
    //
    // PURPOSE:
    //   Get the number of passengers searched by this agent.
    //
    // RETURNS:
    //   int - count of passengers searched
    //------------------------------------------------------
    public int getNumPassengerSearched() {
        return numPassengerSearched;
    }

    //------------------------------------------------------
    // getNumCarryOnsRejected
    //
    // PURPOSE:
    //   Get the number of carry-ons rejected by this agent.
    //
    // RETURNS:
    //   int - count of rejected carry-ons
    //------------------------------------------------------
    public int getNumCarryOnsRejected() {
        return numCarryOnsRejected;
    }

    //------------------------------------------------------
    // addCarryOnRejected
    //
    // PURPOSE:
    //   Increment the rejected carry-on counter.
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void addCarryOnRejected() {
        numCarryOnsRejected++;
    }

    //------------------------------------------------------
    // getEndShiftTime
    //
    // PURPOSE:
    //   Get the time this agent’s shift ends.
    //
    // RETURNS:
    //   int - end-of-shift time
    //------------------------------------------------------
    public int getEndShiftTime() {
        return endShiftTime;
    }

    //------------------------------------------------------
    // getIsWorking
    //
    // PURPOSE:
    //   Determine whether the agent is currently working.
    //
    // RETURNS:
    //   boolean - true if working; false otherwise
    //------------------------------------------------------
    public boolean getIsWorking() {
        return isWorking;
    }

    //------------------------------------------------------
    // setIsWorking
    //
    // PURPOSE:
    //   Set the agent's working status.
    //
    // PARAMETERS:
    //   isWorking - true if agent is now working; false otherwise
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void setIsWorking(boolean isWorking) {
        this.isWorking = isWorking;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Define ordering of Agent objects by agent ID.
    //
    // PARAMETERS:
    //   data - another ListItem (expected to be an Agent)
    //
    // RETURNS:
    //   int - negative if this agent precedes the other,
    //         positive if it follows, zero if equal
    //------------------------------------------------------
    public int compareTo(ListItem data) {
        int returnable = 0;
        if (data instanceof Agent) {
            Agent otherAgent = (Agent) data;

            if (agentID > otherAgent.getID()) {
                returnable = 1;
            } else if (agentID < otherAgent.getID()) {
                returnable = -1;
            }

        }
        return returnable;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Compare this agent’s ID against a raw integer ID.
    //
    // PARAMETERS:
    //   data - an integer agent ID to compare with
    //
    // RETURNS:
    //   int - negative if this agent precedes the given ID,
    //         positive if it follows, zero if equal
    //------------------------------------------------------
    public int compareTo(int data) {
        int returnable = 0;
        if (agentID > data) {
            returnable = 1;
        } else if (agentID < data) {
            returnable = -1;
        }
        return returnable;
    }

    //------------------------------------------------------
    // getID
    //
    // PURPOSE:
    //   Get this agent’s unique identifier.
    //
    // RETURNS:
    //   int - agent ID
    //------------------------------------------------------
    public int getID() {
        return agentID;
    }

     //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Produce a compact, column-friendly summary of this agent’s
    //   key statistics for reporting.
    //
    // RETURNS:
    //   String - formatted line: "id  arrival  totalTime  searched  rejected"
    //------------------------------------------------------
    public String toString() {
        String s = agentID + "   " + timeOfArrival + "   " + totalTimeSpent + "   " + numPassengerSearched + "   " + numCarryOnsRejected + "\n";
        return s;
    }

    //------------------------------------------------------
    // getThreshold
    //
    // PURPOSE:
    //   Get the suspicion threshold used by this agent.
    //
    // RETURNS:
    //   int - suspicion threshold value
    //------------------------------------------------------
    public int getThreshold() {
        return suspicionThreshold;
    }
}
