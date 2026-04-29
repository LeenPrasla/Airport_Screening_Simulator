import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;
// CLASS: Simulation
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Drives the Franz Kafka Airport event-driven simulation.
// Reads the first line of the input file to configure the number of
// security lines and interview rooms, then steps time forward, processing:
//   - event list (arrivals, start/finish search, secondary, interviews),
//   - ready passengers in each security line when scanners are free,
//   - secondary-area queue when interview rooms open.
// Produces a final summary with arrests, missed flights, totals, and averages.
//-----------------------------------------
public class Simulation {
    private Scanner s;
    private final int START_TIME;
    private final int NO_PASSENGERS_IN_FILE;
    private int numLines; // Number of security lines
    private int numInterviewRooms; // number of interview rooms
    private LinkedList eventList; // Event List
    private LinkedList secondaryAreaQueue; // Secondary Area Queue
    private LinkedList securityLines[];
    private boolean isStaffed[]; // Array for Security Line Queue
    private Agent securityLineAgents[];
    // to recitfy if security line is open or close open = true and close = false
    private boolean securityLinesAvailable[]; // Array to see when a security line is available for next passenger
    private boolean securityLinesStatus[]; // Array to see if a security line is available to take new passengers
    private boolean numInterviewRoomsAvailable[]; // Array to see if an interview room is avaiable.
    private LinkedList passengersArrested; // List to store arrested passengers
    private LinkedList passengersMissedFlight; // List to store passengers who missed their flights
    private LinkedList agentsInfo;
    private int totalPassengerCount; // Passenger count
    private int totalWaitingTime; // Total waiting time for all passengers
    private int securityLinesOpenCount[];
    private int securityLinesLastOpenTime[];
    
    //------------------------------------------------------
    // Simulation
    //
    // PURPOSE:
    //   Construct the simulation, open the input file, read the first line
    //   to set numbers of security lines and interview rooms, and initialize
    //   all queues, lists, and availability arrays.
    //
    // PARAMETERS:
    //   filename - path to the input file
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public Simulation(Scanner scan, String filename) {
        START_TIME = 0;
        NO_PASSENGERS_IN_FILE = -1;
        try {
            this.s = scan;
            s = new Scanner(new FileReader(filename));
            // s = new Scanner(new FileReader(filename));
            String line = s.nextLine();
            String[] lineArray = line.split("\\s+");
            numLines = Integer.parseInt(lineArray[0]);
            numInterviewRooms = Integer.parseInt(lineArray[1]);
            securityLines = new LinkedList[numLines];
            securityLinesAvailable = new boolean[numLines];
            securityLinesStatus = new boolean[numLines];
            secondaryAreaQueue = new LinkedList();
            eventList = new LinkedList();
            numInterviewRoomsAvailable = new boolean[numInterviewRooms];
            securityLineAgents = new Agent[numLines];
            isStaffed = new boolean[numLines];
            securityLinesLastOpenTime = new int[numLines];
            securityLinesOpenCount = new int[numLines];
            passengersArrested = new LinkedList();
            passengersMissedFlight = new LinkedList();
            agentsInfo = new LinkedList();
            totalPassengerCount = 0;
            totalWaitingTime = 0;


            for(int i=0; i<numLines; i++) {
                securityLinesAvailable[i] = false; //????
                securityLinesStatus[i] = false;
                securityLines[i] = new LinkedList();
                isStaffed[i] = false;
                securityLineAgents[i] = null;
                securityLinesLastOpenTime[i] = 0;
                securityLinesOpenCount[i] = 0;
            }

            for(int i=0; i<numInterviewRooms; i++) {
                numInterviewRoomsAvailable[i] = true;
            }
            




        } catch (IOException ioe) {
            System.out.println("Error while reading file");
        }
    }

     //------------------------------------------------------
    // startSimulation
    //
    // PURPOSE:
    //   Run the main simulation loop:
    //     - uses nextEventTime from the next input arrival,
    //     - each tick: process due events, then consume all arrivals at this time,
    //     - advance time until no events, no arrivals, and queues are empty,
    //     - print final summary statistics.
    //
    // PARAMETERS:
    //   None
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void startSimulation() {
        System.out.println("Welcome to the Franz Kafka Airport!\n");
         System.out.println("We have " + numLines + " security lines and " + numInterviewRooms + " interview rooms for your inconvenience.\n");
        
        int currentTime = START_TIME;
        int nextEventTime = NO_PASSENGERS_IN_FILE;

        // Used to get first time for first passenger
        String line = "";
        if (s.hasNextLine()) {
            line = s.nextLine();
            int timeOfArrival = Integer.parseInt(line.split("\\s+")[1]);
            nextEventTime = timeOfArrival;
        }


        while (!eventList.isEmpty() || nextEventTime != NO_PASSENGERS_IN_FILE || !secondaryAreaQueue.isEmpty()) {
            processEventList(currentTime);
            while(currentTime == nextEventTime) {
                processRequest(currentTime, line);

                // Get time for next passenger
                if (s.hasNextLine()) {
                    line = s.nextLine();
                    int timeOfArrival = Integer.parseInt(line.split("\\s+")[1]);
                    nextEventTime = timeOfArrival;
                } else {
                    // If no other passengers in the file
                    nextEventTime = NO_PASSENGERS_IN_FILE;
                }

            }
            currentTime++;
        }

        System.out.println("\n\nFinal Summary:");

        System.out.println("Agent Details:\n");
        System.out.println("Agent ID   Time Arrived   Time Worked   Passengers Searched   Carryon Rejected");
        System.out.println(agentsInfo.toString());
        System.out.println("\nSecurity Line Details:\n");
        System.out.println("Line Number   Time Open   Employee Count Worked   Passengers Searched   Carryon Rejected");
        for (int i = 0; i < numLines; i++) {
            int totalAgentWorkedOnLine = calculateAgentWorkedOnLine(i);
            int totalPassengerSearchedOnLine = calculatePassengersSearchedOnLine(i);
            int totalCarryOnsRejectedOnLine = calculateCarryOnRejectedOnLine(i);

            System.out.println((i + 1) + "   " + securityLinesOpenCount[i] + "   " +totalAgentWorkedOnLine + "   " + totalPassengerSearchedOnLine + "   " + totalCarryOnsRejectedOnLine);

        }
        System.out.println("\nPassengers Arrested:\n");
        System.out.println("ID Number   Flight Time   Class   Carryons   Status   Arrival Time   Searched Time   Exit Time   Waiting Time");
        System.out.println(passengersArrested.toString());
        System.out.println("\nPassengers Missing Their Flights:\n");
        System.out.println("ID Number   Flight Time   Class   Carryons   Suspicion Factor   Arrival Time   Searched Time   Exit Time   Waiting Time");
        System.out.println(passengersMissedFlight.toString());
        System.out.println("\nTotal Passengers: " + totalPassengerCount);
        System.out.println("Average Time Spent Waiting per Passenger: " + (totalWaitingTime / totalPassengerCount));
        
        
    }

    //------------------------------------------------------
    // processSecondaryAreaQueue
    //
    // PURPOSE:
    //   While there is at least one waiting secondary-area event whose
    //   scheduled time has arrived and at least one interview room is free,
    //   assign a room and process the event immediately.
    //
    // PARAMETERS:
    //   currentTime - current simulation time
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processSecondaryAreaQueue(int currentTime) {
        int availableRoom = getAvailableRoomNum(numInterviewRoomsAvailable);
        while (!secondaryAreaQueue.isEmpty() && secondaryAreaQueue.peek() instanceof EnterSecondaryArea && availableRoom != -1 && secondaryAreaQueue.peek().getID() <= currentTime) {
            EnterSecondaryArea esa = (EnterSecondaryArea) secondaryAreaQueue.dequeue();
            esa.setAvailableRoom(availableRoom);
            esa.processEvent(currentTime, eventList, securityLines, securityLinesAvailable, secondaryAreaQueue, numInterviewRoomsAvailable, passengersMissedFlight, passengersArrested, isStaffed, securityLineAgents, securityLinesStatus, securityLinesOpenCount, securityLinesLastOpenTime);
        
        }
    }

    //------------------------------------------------------
    // processSecurityLines
    //
    // PURPOSE:
    //   For each security line, if the security line is available and someone is
    //   queued, dequeue the front event (ArrivalEvent) and process it now.
    //
    // PARAMETERS:
    //   currentTime - current simulation time
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processSecurityLines(int currentTime) {
        for(int i=0; i < securityLines.length; i++) {
            if (securityLinesAvailable[i] && !securityLines[i].isEmpty()) {
                Event ev = (Event) securityLines[i].dequeue();
                ev.processEvent(currentTime, eventList, securityLines, securityLinesAvailable, secondaryAreaQueue, numInterviewRoomsAvailable, passengersMissedFlight, passengersArrested, isStaffed, securityLineAgents, securityLinesStatus, securityLinesOpenCount, securityLinesLastOpenTime);
            }
        }
    }

     //------------------------------------------------------
    // processEventList
    //
    // PURPOSE:
    //   Process all due events from the ordered event list (time <= current).
    //   After each event, attempt to start searches/interviews by calling the
    //   line and secondary processors. Also accumulates total waiting time
    //   using FinishSearchEvent / FinishInterviewEvent accessors.
    //
    // PARAMETERS:
    //   currentTime - current simulation time
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processEventList(int currentTime) {
        while (!eventList.isEmpty() && eventList.peek() instanceof Event && eventList.peek().getID() <= currentTime) {
            Event ev = (Event)eventList.dequeue();
            ev.processEvent(currentTime, eventList, securityLines, securityLinesAvailable, secondaryAreaQueue, numInterviewRoomsAvailable, passengersMissedFlight, passengersArrested, isStaffed, securityLineAgents, securityLinesStatus, securityLinesOpenCount, securityLinesLastOpenTime);
            if (ev instanceof FinishSearchEvent) {
                totalWaitingTime += ((FinishSearchEvent) ev).getFinishWaitTime();
            } else if (ev instanceof FinishInterviewEvent) {
                totalWaitingTime += ((FinishInterviewEvent) ev).getFinishWaitTime();
            }
            processSecurityLines(currentTime);
            processSecondaryAreaQueue(currentTime);
        }
        
        processSecurityLines(currentTime);
        processSecondaryAreaQueue(currentTime);
        // if (eventList.isEmpty()) {
        //     processSecurityLines(currentTime);
        //     processSecondaryAreaQueue(currentTime);
        // }
    } 

    //------------------------------------------------------
    // processRequest
    //
    // PURPOSE:
    //   Parse one input line (arrival record), construct a Passenger,
    //   choose a security line, and immediately process an ArrivalEvent
    //   at the current time.
    //
    // PARAMETERS:
    //   currentTime - now
    //   line        - the raw line from the file for this arrival
    //
    // RETURNS:
    //   None
    //------------------------------------------------------
    public void processRequest(int currentTime, String line) {
        String[] lineArray = line.split("\\s+");

        String isPassengerOrAgent = lineArray[0];

        if (isPassengerOrAgent.equalsIgnoreCase("P")) {
            int timeOfArrival = Integer.parseInt(lineArray[1]);
            int numCarryOns = Integer.parseInt(lineArray[2]);
            int flightTime = Integer.parseInt(lineArray[3]);
            boolean F = false;

            if (lineArray.length > 4) {
                String attribute = lineArray[4];

                if (attribute.equalsIgnoreCase("F")) {
                    F = true;
                }
            }
            totalPassengerCount++;
            int index = chooseShortLine(securityLines, securityLinesAvailable, isStaffed, securityLinesStatus);
            Passenger p = new Passenger(timeOfArrival, numCarryOns, flightTime, F);
            p.setSecurityLineNum(index);
            ArrivalEventPassenger AEP = new ArrivalEventPassenger(currentTime, p, index, true);
            AEP.processEvent(currentTime, eventList, securityLines, securityLinesAvailable, secondaryAreaQueue, numInterviewRoomsAvailable, passengersMissedFlight, passengersArrested, isStaffed, securityLineAgents, securityLinesStatus, securityLinesOpenCount, securityLinesLastOpenTime);

        } else if (isPassengerOrAgent.equalsIgnoreCase("A")) {
            int timeOfArrival = Integer.parseInt(lineArray[1]);
            int endShiftTime = Integer.parseInt(lineArray[2]);
            int suspicionThreshold = Integer.parseInt(lineArray[3]);

            int securityLineOpen = chooseOpenSecurityLine();
            Agent a = new Agent(timeOfArrival, endShiftTime, suspicionThreshold, securityLineOpen);
            agentsInfo.appendOrderly(a);
            securityLineAgents[securityLineOpen] = a;
            ArrivalEventAgent AEA = new ArrivalEventAgent(currentTime, a, securityLineOpen);
            AEA.processEvent(currentTime, eventList, securityLines, securityLinesAvailable, secondaryAreaQueue, numInterviewRoomsAvailable, passengersMissedFlight, passengersArrested, isStaffed, securityLineAgents, securityLinesStatus, securityLinesOpenCount, securityLinesLastOpenTime);

        }
        

    }

    //------------------------------------------------------
    // calculateAgentWorkedOnLine
    //
    // PURPOSE:
    //   Count how many agents were assigned to the specified security line.
    //
    // PARAMETERS:
    //   lineNum - index of the security line
    //
    // RETURNS:
    //   int - number of agents who worked on that line
    //------------------------------------------------------
    public int calculateAgentWorkedOnLine(int lineNum) {
        int returnable = 0;
        int size = agentsInfo.getSize();

        for (int i = 1; i <= size; i++) {
            ListItem answer = agentsInfo.search(i);
            if (answer instanceof Agent) {
                Agent agent = (Agent) answer;
                if (agent.getAgentSecurityLineToWork() == lineNum) {
                    returnable++;
                }
            }
        }

        return returnable;
    }

    //------------------------------------------------------
    // calculatePassengersSearchedOnLine
    //
    // PURPOSE:
    //   Sum the total number of passengers searched by all agents
    //   assigned to the specified security line.
    //
    // PARAMETERS:
    //   lineNum - index of the security line
    //
    // RETURNS:
    //   int - total passengers searched on that line
    //------------------------------------------------------
    public int calculatePassengersSearchedOnLine(int lineNum) {
        int returnable = 0;
        int size = agentsInfo.getSize();

        for (int i = 1; i <= size; i++) {
            ListItem answer = agentsInfo.search(i);
            if (answer instanceof Agent) {
                Agent agent = (Agent) answer;
                if (agent.getAgentSecurityLineToWork() == lineNum) {
                    returnable += agent.getNumPassengerSearched();
                }
            }
        }

        return returnable;
    }

    //------------------------------------------------------
    // calculateCarryOnRejectedOnLine
    //
    // PURPOSE:
    //   Sum the total number of rejected carry-ons by all agents
    //   assigned to the specified security line.
    //
    // PARAMETERS:
    //   lineNum - index of the security line
    //
    // RETURNS:
    //   int - total rejected carry-ons on that line
    //------------------------------------------------------
    public int calculateCarryOnRejectedOnLine(int lineNum) {
        int returnable = 0;
        int size = agentsInfo.getSize();

        for (int i = 1; i <= size; i++) {
            ListItem answer = agentsInfo.search(i);
            if (answer instanceof Agent) {
                Agent agent = (Agent) answer;
                if (agent.getAgentSecurityLineToWork() == lineNum) {
                    returnable += agent.getNumCarryOnsRejected();
                }
            }
        }

        return returnable;
    }

    //------------------------------------------------------
    // chooseOpenSecurityLine
    //
    // PURPOSE:
    //   Find a line that is currently closed, unstaffed, and unavailable,
    //   which can be selected to open next.
    //
    // RETURNS:
    //   int - index of the first matching line found, or -1 if none
    //------------------------------------------------------
    public int chooseOpenSecurityLine() {
        int index = -1;
        boolean flag = false;

        for(int i = 0; i < securityLinesAvailable.length; i++) {
            if (!securityLinesAvailable[i] && !flag && !isStaffed[i] && !securityLinesStatus[i]) {
                index = i;
                flag = true;
            }
        }

        return index;
    }

    //------------------------------------------------------
    // chooseShortLine
    //
    // PURPOSE:
    //   Select a security line index. Prefer lines that are currently
    //   available, among them choose the one with the shortest queue.
    //   If none are available, choose the overall shortest queue.
    //
    // PARAMETERS:
    //   securityLines          - array of line queues
    //   securityLinesAvailable - availability flags for each line
    //
    // RETURNS:
    //   int - chosen line index (>=0), or -1 if none (should not happen)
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
    // getAvailableRoomNum
    //
    // PURPOSE:
    //   Return the index of the first available interview room.
    //
    // PARAMETERS:
    //   numInterviewRoomsAvailable - boolean array where true means free
    //
    // RETURNS:
    //   int - room index (>=0) if found, otherwise -1
    //------------------------------------------------------
    private int getAvailableRoomNum(boolean[] numInterviewRoomsAvailable ) {
        int index = -1;
        boolean flag = false;
        for(int i=0; i<numInterviewRoomsAvailable.length; i++) {
            if (numInterviewRoomsAvailable[i] && !flag) {
                index = i;
                flag = true;
            }
        }
        return index;
    }
}
