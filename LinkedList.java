//-----------------------------------------
// CLASS: LinkedList
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// A linked list that stores ListItem objects. 
// Supports insertion in sorted order, deletion, and printing of list contents.
//-----------------------------------------
public class LinkedList {
    private Node top; // Reference to the first node in the list
    private int size ;

    //------------------------------------------------------
    // LinkedList (Constructor)
    //
    // PURPOSE: Initializes an empty linked list.
    // RETURNS: none
    //------------------------------------------------------
    public LinkedList() {
        top = null;
        size = 0;
    }

    //------------------------------------------------------
    // getSize
    //
    // PURPOSE:
    //     Returns the number of elements currently stored in the list.
    //
    // PARAMETERS:
    //     None
    //
    // RETURNS:
    //     int - the current size (number of elements) in the list
    //------------------------------------------------------
    public int getSize() {
        return size;
    }

    //------------------------------------------------------
    // appendOrderly
    //
    // PURPOSE: Inserts a new node into the list in sorted order.
    // PARAMETERS:
    //   data - the ListItem to insert
    // RETURNS: void
    //------------------------------------------------------
    public void appendOrderly(ListItem data) {
        Node newNode = new Node(data);

        // If no first node is present
        if (top == null) {
            top = newNode;
        } else { // Traverse until correct location to add is reached
            Node curr = top;
            Node prev = null;
            while (curr != null && curr.getData().compareTo(data) < 0) {
                prev = curr;
                curr = curr.getNext();
            }

            // If insertion is required at head
            if (prev == null) {
                newNode.setNext(top);
                top = newNode;
            } else {
                prev.setNext(newNode);
                newNode.setNext(curr);
            }

        }

        size++;
    }

    //------------------------------------------------------
    // dequeue
    //
    // PURPOSE:
    //     Removes and returns the first (front) element from the list or queue.
    //     If the list is empty, it returns null.
    //
    // PARAMETERS:
    //     None
    //
    // RETURNS:
    //     ListItem - the data stored at the front of the list
    //------------------------------------------------------
    public ListItem dequeue() {
        Node curr = top;
        if (top != null) {
            top = top.getNext();
        }
        size--;
        return curr.getData();
    }

    //------------------------------------------------------
    // peek
    //
    // PURPOSE:
    //     Returns (without removing) the first (front) element of the list.
    //
    // PARAMETERS:
    //     None
    //
    // RETURNS:
    //     ListItem - the data at the front of the list, or null if empty
    //------------------------------------------------------
    public ListItem peek() {
        return top.getData();
    }

    //------------------------------------------------------
    // isEmpty
    //
    // PURPOSE:
    //     Checks whether the list is empty.
    //
    // PARAMETERS:
    //     None
    //
    // RETURNS:
    //     boolean - true if the list has no elements, false otherwise
    //------------------------------------------------------
    public boolean isEmpty() {
        return top == null;
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE: Returns the string representation of the list.
    // RETURNS: String - list contents as string
    //------------------------------------------------------
    public String toString() {
        String s = "";
        if (top != null) {
            s += top.toString();
        }
        return s;
    }

    //------------------------------------------------------
    // search
    //
    // PURPOSE:
    //   Find and return the list item whose value compares equal
    //   to the given integer key using ListItem.compareTo(int).
    //   (Current behavior returns the last matching item if
    //   multiple items compare equal.)
    //
    // PARAMETERS:
    //   data - integer key to search for
    //
    // RETURNS:
    //   ListItem - the matching item if found; otherwise null
    //------------------------------------------------------
    public ListItem search(int data) {
        Node curr = top;
        ListItem answer = null;
        while (curr != null) {
            if (curr.getData().compareTo(data) == 0) {
                answer = curr.getData();
            }
            curr = curr.getNext();
        }

        return answer;
    }
}
