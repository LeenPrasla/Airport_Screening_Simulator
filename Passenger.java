import java.util.Random;
// CLASS: Passenger
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents a single passenger in the Kafka Airport simulation. Tracks
// identity, arrival/flight times, carry-on count, flags for suspicion
// and inappropriate items, class of travel, assigned security line,
// criminality (randomly assigned), and timing stats (first finish, wait,
// and exit times).
//-----------------------------------------
public class Passenger extends ListItem {
    private int timeOfArrival; // Time of arrival of the passenger
    private static int passengerCount = 42; // Static Passenger count to keep give passengerID when initializing
    private int passengerID; // Passenger id
    private int numCarryOns; // Number of carryons
    private int flightTime; // Flight time
    private int suspiciousFactor;
    private int suspicionTime;
    // private boolean suspicious; // Is the passenger suspicious
    private boolean inappropriateCarryon; // Is the passenger carrying inappropriate carryon
    private boolean hadInappropriateCarryon; // Use for printing 
    private boolean firstClassPassenger; // Is the passenger from first class
    private int securityLineNum; // Security Line number passenger is in
    private boolean criminal; // Is the passenger a criminal
    private static Random criminalGenerator = new Random(1001);
    private static Random suspicousGenerator = new Random(1001);
    private static Random inappropriateCarryonGenerator = new Random(1001);
    private final int CRIME_PERCENT = 20;
    private final int MAX_SUSPICION = 100;
    
    private int firstSearchFinishTime; // First finish time of passenger
    private int totalWaitTime; // Total wait time
    private int exitTime; // Exit Time

    //------------------------------------------------------
    // Passenger
    //
    // PURPOSE:
    //   Construct a passenger with attributes from input.
    //
    // PARAMETERS:
    //   timeOfArrival         - when passenger arrives
    //   numCarryOns           - number of carry-on items
    //   flightTime            - scheduled flight time (deadline)
    //   suspicious            - whether flagged as suspicious
    //   inappropriateCarryon  - arrives with an inappropriate carry-on
    //   firstClassPassenger   - true if first class, else coach
    //
    // RETURNS:
    //   None
    //------------------------------------------------------

    public Passenger(int timeOfArrival, int numCarryOns, int flightTime,boolean firstClassPassenger) {
        this.timeOfArrival = timeOfArrival;
        this.numCarryOns = numCarryOns;
        this.flightTime = flightTime;
        this.hadInappropriateCarryon = inappropriateCarryon;
        this.firstClassPassenger = firstClassPassenger;
        this.passengerID = passengerCount++;
        this.suspiciousFactor = suspicousGenerator.nextInt(100)+1;
        this.suspicionTime = (int) Math.ceil((double) suspiciousFactor / 10.0);
        if (this.suspicionTime == 0) {
            suspicionTime = 1;
        }
        this.securityLineNum = -1;
        if ((criminalGenerator.nextInt(100)+1) < CRIME_PERCENT) {
            criminal = true;
        } else {
            criminal = false;
        }
        this.firstSearchFinishTime = -1;
        this.exitTime = -1;
        this.totalWaitTime = 0;
        
    }

    //------------------------------------------------------
    // getID
    //
    // RETURNS: passenger unique integer ID
    //------------------------------------------------------
    public int getID() {
        return passengerID;
    }

    //------------------------------------------------------
    // getFlightTime
    //
    // RETURNS: flight departure time
    //------------------------------------------------------
    public int getFlightTime() {
        return flightTime;
    }

    //------------------------------------------------------
    // setFirstSearchFinishTime
    //
    // PURPOSE: Record when this passenger first finished a security search.
    //
    // PARAMETERS:
    //   firstSearchFinishTime – simulation time of first search completion
    //
    // RETURNS: None
    //------------------------------------------------------
    public void setFirstSearchFinishTime(int firstSearchFinishTime) {
        this.firstSearchFinishTime = firstSearchFinishTime;
    }

    //------------------------------------------------------
    // getFirstSearchFinishTime
    //
    // PURPOSE: Return the time of the first security search completion.
    //
    // RETURNS:
    //   int – time of first search finish, or -1 if none
    //------------------------------------------------------
    public int getFirstSearchFinishTime() {
        return firstSearchFinishTime;
    }

    //------------------------------------------------------
    // setExitTime
    //
    // PURPOSE: Record the time this passenger exited the system.
    //
    // PARAMETERS:
    //   exitTime – simulation time when passenger exits
    //
    // RETURNS: None
    //------------------------------------------------------
    public void setExitTime(int exitTime) {
        this.exitTime = exitTime;
    }

    //------------------------------------------------------
    // addWaitTime
    //
    // PURPOSE: Accumulate additional waiting time for this passenger.
    //
    // PARAMETERS:
    //   waitTime – amount of waiting time to add
    //
    // RETURNS: None
    //------------------------------------------------------
    public void addWaitTime(int waitTime) {
        this.totalWaitTime += waitTime;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE: Compare passengers by ID number for ordering.
    //
    // PARAMETERS:
    //   data – another ListItem (expected Passenger)
    //
    // RETURNS:
    //   int – 1 if this passenger has higher ID,
    //         -1 if lower,
    //          0 if equal or non-Passenger
    //------------------------------------------------------
    public int compareTo(ListItem data) {
        int returnable = 0;
        if (data instanceof Passenger) {
            Passenger otherPassenger = (Passenger) data;

            if (!firstClassPassenger && otherPassenger.getFirstClassPassenger()) {
                returnable = 1;
            } else if (firstClassPassenger && !otherPassenger.getFirstClassPassenger()) {
                returnable = -1;
            } else {
                if (passengerID > otherPassenger.getID()) {
                    returnable = 1;
                } else if (passengerID < otherPassenger.getID()) {
                    returnable = -1;
                }
            }

        }
        return returnable;
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE: Format this passenger's information as one row
    //           of the summary table printed at the end.
    //
    // PARAMETERS: None
    //
    // RETURNS:
    //   String – formatted record line
    //------------------------------------------------------
    public String toString() {
        String s = passengerID + "   " + flightTime + "   ";
        if (firstClassPassenger) {
            s += "First";
        } else {
            s += "Coach";
        }

        s += "   " + numCarryOns + "   ";
        // if (suspicious) {
        //     s += "S";
        // }
        s+= suspiciousFactor;
        
        if (hadInappropriateCarryon) {
            s += "C";
        }

        s += "   " + timeOfArrival;
        s += "   " + firstSearchFinishTime;
        s += "   " + exitTime;
        s += "   " + totalWaitTime + "\n";
        return s;
    }

    //------------------------------------------------------
    // isCriminal
    //
    // PURPOSE: Indicate whether this passenger is a criminal.
    //
    // RETURNS:
    //   boolean – true if passenger is criminal, false otherwise
    //------------------------------------------------------
    public boolean isCriminal() {
        return criminal;
    }

    //------------------------------------------------------
    // isSuspicious
    //
    // PURPOSE: Indicate whether this passenger is suspicious.
    //
    // RETURNS:
    //   boolean – true if suspicious, false otherwise
    //------------------------------------------------------
    public int getSuspicionTime() {
        return suspicionTime;
    }
    
    //------------------------------------------------------
    // getInapproriateCarryon
    //
    // PURPOSE:
    //   Randomly determine whether the passenger is carrying
    //   an inappropriate/banned item. Returns a value from 1–100.
    //   (Simulation logic considers values < 50 as inappropriate.)
    //
    // RETURNS:
    //   int - random value in range [1,100]
    //------------------------------------------------------
    public int getInapproriateCarryon() {
        return inappropriateCarryonGenerator.nextInt(100)+1;
    }

    //------------------------------------------------------
    // getTimeOfArrival
    //
    // PURPOSE: Return the arrival time for this passenger.
    //
    // RETURNS:
    //   int – simulation time of arrival
    //------------------------------------------------------
    public int getTimeOfArrival() {
        return timeOfArrival;
    }

    //------------------------------------------------------
    // setInapproriate
    //
    // PURPOSE: Update whether this passenger has an inappropriate carry-on.
    //
    // PARAMETERS:
    //   inappropriateCarryon – true to mark as inappropriate, false to clear
    //
    // RETURNS: None
    //------------------------------------------------------
    public void setInapproriate(boolean inappropriateCarryon) {
        this.inappropriateCarryon = inappropriateCarryon;
    }

    //------------------------------------------------------
    // getFirstClassPassenger
    //
    // PURPOSE: Indicate whether this passenger travels in first class.
    //
    // RETURNS:
    //   boolean – true if first class, false if coach
    //------------------------------------------------------
    public boolean getFirstClassPassenger() {
        return firstClassPassenger;
    }

    //------------------------------------------------------
    // getNumCarryOns
    //
    // PURPOSE: Retrieve how many carry-on items this passenger has.
    //
    // RETURNS:
    //   int – number of carry-on bags
    //------------------------------------------------------
    public int getNumCarryOns() {
        return numCarryOns;
    }

    //------------------------------------------------------
    // setNumCarryOns
    //
    // PURPOSE: Update the number of carry-on items this passenger has.
    //
    // PARAMETERS:
    //   numCarryOns – new number of carry-ons
    //
    // RETURNS: None
    //------------------------------------------------------
    public void setNumCarryOns(int numCarryOns) {
        this.numCarryOns = numCarryOns;
    }

    //------------------------------------------------------
    // getSecurityLineNum
    //
    // PURPOSE: Retrieve which security line number this passenger is in.
    //
    // PARAMETERS: None
    //
    // RETURNS:
    //   int – index of the security line, or -1 if unassigned
    //------------------------------------------------------
    public int getSecurityLineNum() {
        return securityLineNum;
    }

    //------------------------------------------------------
    // setSecurityLineNum
    //
    // PURPOSE: Assign this passenger to a security line.
    //
    // PARAMETERS:
    //   securityLineNum – index of the security line
    //
    // RETURNS: None
    //------------------------------------------------------
    public void setSecurityLineNum(int securityLineNum) {
        this.securityLineNum = securityLineNum;
    }

    //------------------------------------------------------
    // addSuspicionFactor
    //
    // PURPOSE:
    //   Increase the passenger's suspicion factor by the given amount,
    //   without exceeding the MAX_SUSPICION cap.
    //
    // PARAMETERS:
    //   time - amount to add to the suspicion factor
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
        public void addSuspicionFactor(int time) {
        if (suspiciousFactor <= MAX_SUSPICION - time) {
            suspiciousFactor += time;
        } else {
            suspiciousFactor = MAX_SUSPICION;
        }
    }

    //------------------------------------------------------
    // getSuspiciousFactor
    //
    // PURPOSE:
    //   Retrieve the current suspicion factor for this passenger.
    //
    // RETURNS:
    //   int - current suspicion factor
    //------------------------------------------------------
    public int getSuspiciousFactor() {
        return suspiciousFactor;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Compare this passenger's ID against a raw integer key.
    //   Useful for searching/sorting by numeric ID.
    //
    // PARAMETERS:
    //   data - integer ID to compare with
    //
    // RETURNS:
    //   int - negative if this ID < data,
    //         zero     if this ID == data,
    //         positive if this ID > data
    //------------------------------------------------------
     public int compareTo(int data) {
        int returnable = 0;
        if (passengerID > data) {
            returnable = 1;
        } else if (passengerID < data) {
            returnable = -1;
        }
        return returnable;
    }
}
