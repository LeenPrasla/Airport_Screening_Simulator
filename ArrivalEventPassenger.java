// CLASS: ArrivalEventPassenger
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents a passenger arrival in the Franz Kafka Airport simulation.
// On processing, the passenger is enqueued into their chosen security line.
// If that line is currently free, the passenger is dequeued immediately and a
// StartSearchEvent is scheduled 1 time unit later. A message prints the first
// time the passenger arrives, and again if they re-arrive.
//-----------------------------------------
public class ArrivalEventPassenger extends Event{
    private int index; // Shortest line index chosen for this arrival
    private boolean arrivedFirstTime; // Print only the first-time arrival message once
    private boolean arrivingAgain; // Tracks “arriving again” messaging


    //------------------------------------------------------
    // ArrivalEventPassenger
    //
    // PURPOSE:
    //   Construct an ArrivalEvent for a passenger at a given time.
    //
    // PARAMETERS:
    //   currentTime       - simulation time for this arrival
    //   passenger         - arriving passenger
    //   index             - security line index chosen for this passenger
    //   arrivingFirstTime - true iff this is the first arrival for this passenger
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public ArrivalEventPassenger(int currentTime, Passenger passenger, int index, boolean arrivingFirstTime){
        super(currentTime, passenger);
        this.index = index;
        this.arrivedFirstTime = arrivingFirstTime;
        this.arrivingAgain = !arrivingFirstTime;
    }

    //------------------------------------------------------
    // setArrivingAgain
    //
    // PURPOSE:
    //   Update whether this passenger is considered to be arriving again.
    //
    // PARAMETERS:
    //   status - true to mark as arriving again; false otherwise
    //
    // RETURNS:
    //   None
    //------------------------------------------------------    
    public void setArrivingAgain(boolean status) {
        this.arrivingAgain = true;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Execute the arrival:
    //   1) Enqueue this event into the designated security line.
    //   2) If the line is free, dequeue immediately and schedule a StartSearchEvent
    //      for currentTime + 1. Also mark the agent/line as busy.
    //   3) Print an arrival log message (first-time or *again*).
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - global future events list
    //   securityLines              - array of per-line queues
    //   securityLinesAvailable     - per-line availability flags (true = free)
    //   secondaryAreaQueue         - queue for secondary screening
    //   numInterviewRoomsAvailable - interview room availability (unused here)
    //   passengersMissedFlight     - collection for passengers who miss flights
    //   passengersArrested         - collection for passengers who are arrested
    //   isStaffed                  - per-line staffing flags
    //   securityLineAgents         - per-line agent references
    //   securityLinesStatus        - per-line open/closed status
    //   securityLinesOpenCount     - per-line open count metric
    //   securityLinesLastOpenTime  - per-line last-open timestamp
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime) {
        // this.getPassenger().setSecurityLineNum(index);
        this.index = this.getPassenger().getSecurityLineNum();
        securityLines[index].appendOrderly(this);
        if (securityLinesAvailable[index]) {
            Event e = (Event)securityLines[index].dequeue();
            StartSearchEvent sse = new StartSearchEvent(currentTime + 1, e.getPassenger());
            securityLineAgents[index].setIsWorking(true);
            securityLinesAvailable[index] = false;
            eventList.appendOrderly(sse);

        }

        if (arrivedFirstTime) {
            System.out.println("Time   " + currentTime + ": " + this.toString());
            arrivedFirstTime = false;
        } else if (arrivingAgain) {
            System.out.println("Time   " + currentTime + ": " + this.toString());
            arrivingAgain = false;
        }

    }

    
    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Description of the arrival event for logging.
    //
    // PARAMETERS:
    //   None
    //
    // RETURNS:
    //   String - formatted event message
    //------------------------------------------------------
    public String toString() {
        String s = "Passenger " + getPassenger().getID() + " arrives";
        if (arrivingAgain) {
            s += " *again*";
        }
        if (getPassenger().isCriminal()) {
            s += " (a criminal - " + getPassenger().getNumCarryOns() +  " carryons, enters security line " + index + ")";
        } else {
            s += " (" + getPassenger().getNumCarryOns() + " carryons, enters security line " + index + ")";

        }
        return s;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Define the ordering of ArrivalEventPassenger objects in event queues.
    //   Events are ordered first by event ID (i.e., simulation time / event order),
    //   and if equal, ties are broken by comparing their passengers.
    //
    // PARAMETERS:
    //   data - another ListItem (expected to be an Event)
    //
    // RETURNS:
    //   int - negative if this event should come before the other,
    //         positive if after, zero if equal
    //------------------------------------------------------
    public int compareTo(ListItem data) {
        int returnable = 0;
        if (data instanceof Event) {
            Event otherEvent = (Event) data;

            if (super.getID() > otherEvent.getID()) {
                returnable = 1;
            } else if (super.getID() < otherEvent.getID()) {
                returnable = -1;
            } else {
                returnable = this.getPassenger().compareTo(otherEvent.getPassenger());
            }
        }
        return returnable;
    }
}
