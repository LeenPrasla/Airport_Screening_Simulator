// CLASS: Event
//
// Author: Leen Prasla, 8016647
//
// REMARKS: 
// This abstract class represents a general event in the Franz Kafka 
// International Airport simulation. Each event (e.g., arrival, start search, 
// finish search, interview, etc.) extends this class and defines its own 
// specific behavior through the processEvent() method.
// 
// Every event has an execution time (the simulation time when it occurs) 
// and an associated Passenger object. The compareTo method ensures events 
// are processed in chronological order within the event list.
//-----------------------------------------
public abstract class Event extends ListItem{
    private Passenger passenger;
    private Agent agent;
    private int executionTime;
    private int personType;
    private final int AGENT = 0;
    private final int PASSENGER = 1;
    // private in

    //------------------------------------------------------
    // Event
    //
    // PURPOSE:
    //     Constructor for the Event class. Initializes the event's execution
    //     time and associated passenger.
    //
    // PARAMETERS:
    //     executionTime - integer time (in simulation units) when the event occurs
    //     passenger     - the Passenger object associated with this event
    //
    // RETURNS:
    //     None
    //------------------------------------------------------
    Event(int executionTime, Passenger passenger) {
        this.passenger = passenger;
        this.executionTime = executionTime;
        personType = PASSENGER;
    }

    Event(int executionTime, Agent agent) {
        this.agent = agent;
        this.executionTime = executionTime;
        personType = AGENT;
    }



    //------------------------------------------------------
    // processEvent
    //
    // PURPOSE:
    //     Abstract method to define behavior for each specific event type.
    //     Each subclass (e.g., ArrivalEvent, FinishSearchEvent) will implement 
    //     its own version of this method to modify simulation state.
    //
    // PARAMETERS:
    //     currentTime              - current simulation time
    //     eventList                - list of upcoming events to be processed
    //     securityLines            - array of queues representing each security line
    //     securityLinesAvailable   - boolean array marking which security lines are available
    //     secondaryAreaQueue       - queue for passengers requiring further screening
    //     numInterviewRoomsAvailable - boolean array for interview room availability
    //     passengersMissedFlight   - list of passengers who missed their flights
    //     passengersArrested       - list of passengers who were arrested
    //     isStaffed                  - per-line staffing flags
    //     securityLineAgents         - per-line agent references
    //     securityLinesStatus        - per-line open/closed status
    //     securityLinesOpenCount     - per-line open count metric
    //     securityLinesLastOpenTime  - per-line last-open timestamps
    //
    // RETURNS:
    //     None (void)
    //------------------------------------------------------
    public abstract void processEvent(int currentTime, LinkedList eventList, LinkedList[] securityLines, boolean[] securityLinesAvailable, LinkedList secondaryAreaQueue, boolean[] numInterviewRoomsAvailable, LinkedList passengersMissedFlight, LinkedList passengersArrested, boolean[] isStaffed, Agent[] securityLineAgents, boolean[] securityLinesStatus, int[] securityLinesOpenCount, int[] securityLinesLastOpenTime);
    
    //------------------------------------------------------
    // getID
    //
    // PURPOSE:
    //     Returns the execution time of the event, used as its ID.
    //
    // RETURNS:
    //     int - execution time of this event
    //------------------------------------------------------
    public int getID() {
        return executionTime;
    }


    //------------------------------------------------------
    // getPassenger
    //
    // PURPOSE:
    //     Returns the passenger associated with this event.
    //
    // RETURNS:
    //     Passenger - the passenger linked to this event
    //------------------------------------------------------
    public Passenger getPassenger() {
        return passenger;
    }

    public Agent getAgent() {
        return agent;
    }

    public int getPersonType() {
        return personType;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //     Compares this event with another event to determine 
    //     their order in the event list.
    //
    // PARAMETERS:
    //     data - ListItem object (expected to be another Event)
    //
    // RETURNS:
    //     int - returns:
    //           1 if this event occurs later than the other,
    //          -1 if it occurs earlier,
    //           0 if both occur at the same time (resolved by passenger ID)
    //------------------------------------------------------
    public int compareTo(ListItem data) {
        int returnable = 0;
        if (data instanceof Event) {
            Event otherEvent = (Event) data;

            if (executionTime > otherEvent.getID()) {
                returnable = 1;
            } else if (executionTime < otherEvent.getID()) {
                returnable = -1;
            } else {
                if (personType > otherEvent.getPersonType()) {
                    returnable = 1;
                } else if (personType < otherEvent.getPersonType()) {
                    returnable = -1;
                }  else {
                    if (personType == AGENT) {
                        returnable = this.agent.compareTo(otherEvent.getAgent());
                    } else {
                        returnable = this.passenger.compareTo(otherEvent.getPassenger());
                    }
                }
            }
        }
        return returnable;
    }

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Compare this event’s execution time against a raw integer key.
    //
    // PARAMETERS:
    //   data - an integer time to compare with
    //
    // RETURNS:
    //   int - negative if this event occurs before 'data',
    //         positive if after, zero if equal
    //------------------------------------------------------
     public int compareTo(int data) {
        int returnable = 0;
        if (executionTime > data) {
            returnable = 1;
        } else if (executionTime < data) {
            returnable = -1;
        }
        return returnable;
    }
}
