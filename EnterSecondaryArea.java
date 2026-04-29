// CLASS: EnterSecondaryArea
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Represents the event where a passenger enters the secondary screening area.
// If an interview room is available, this immediately schedules a
// StartInterviewEvent (at the same time) and marks the room busy.
// Otherwise, the passenger is placed into the secondary-area waiting queue
// until a room becomes free.
//-----------------------------------------
public class EnterSecondaryArea extends Event{
    int availableRoom; // Keeps track of which room index is assinged

    //------------------------------------------------------
    // EnterSecondaryArea
    //
    // PURPOSE:
    //   Construct an EnterSecondaryArea event.
    //
    // PARAMETERS:
    //   executionTime - time the passenger reaches secondary area
    //   passenger     - the passenger
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public EnterSecondaryArea(int executionTime, Passenger passenger){
        super(executionTime, passenger);
        availableRoom = -1;
    }

    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //   Attempt to assign an interview room. If a room is available,
    //   schedule StartInterviewEvent now and mark the room as occupied.
    //   If no room is available, queue this event into the secondary
    //   area waiting queue to be retried later.
    //
    // PARAMETERS:
    //   currentTime                - current simulation time
    //   eventList                  - ordered list of events
    //   securityLines              - security lines 
    //   securityLinesAvailable     - line availability 
    //   secondaryAreaQueue         - queue for waiting to enter a room
    //   numInterviewRoomsAvailable - availability flags for interview rooms
    //   passengersMissedFlight     - list of missed-flight passengers 
    //   passengersArrested         - list of arrested passengers 
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime) {
        StartInterviewEvent sie = new StartInterviewEvent(currentTime, getPassenger(), availableRoom, calculateWaitTime(currentTime));
        eventList.appendOrderly(sie);
        numInterviewRoomsAvailable[availableRoom] = false;

        System.out.println("Time   " + currentTime + ": " + this.toString());

    }

    //------------------------------------------------------
    // setAvailableRoom
    //
    // PURPOSE:
    //   Pre-assign an interview room index before processing.
    //
    // PARAMETERS:
    //   availableRoom - index of the room (>=0), or -1 for none
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void setAvailableRoom(int availableRoom) {
        this.availableRoom = availableRoom;
    }

    //------------------------------------------------------
    // calculateWaitTime
    //
    // PURPOSE:
    //   How long since this event was scheduled to now.
    //
    // PARAMETERS:
    //   currentTime - now
    //
    // RETURNS:
    //   int - non-negative wait
    //------------------------------------------------------
    public int calculateWaitTime(int currentTime) {
        return currentTime - this.getID();
    }

    
    //------------------------------------------------------
    // toString
    //
    // PURPOSE:
    //   Description of the Entering Secondary Area event for logging.
    //
    // PARAMETERS:
    //   None
    //
    // RETURNS:
    //   String - formatted event message
    //------------------------------------------------------
    public String toString() {
        String s = "";
        s = "Passenger "+ getPassenger().getID() + " enters secondary security area waiting room";
                        
        return s;
    }
}
