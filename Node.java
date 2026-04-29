//-----------------------------------------
// CLASS: Node
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// A node in the linked list. Each node stores a ListItem and a reference to the next node in the list.
//-----------------------------------------
public class Node {
    private ListItem data; // The data stored in this node
    private Node next; // Reference to the next node in the list

    //------------------------------------------------------
    // Node (Constructor)
    //
    // PURPOSE: Initialize a new node with given data. Next is set to null by default.
    // PARAMETERS:
    //   data - the ListItem object to store
    //------------------------------------------------------
    public Node(ListItem data) {
        this.data = data;
        this.next = null;
    }

    //------------------------------------------------------
    // getData
    //
    // PURPOSE: Returns the ListItem stored in this node.
    // RETURNS: ListItem - the data stored in the node
    //------------------------------------------------------
    public ListItem getData() {
        return data;
    }

    //------------------------------------------------------
    // setData
    //
    // PURPOSE: Sets the data stored in this node.
    // PARAMETERS:
    //   data - the ListItem to store
    // RETURNS: void
    //------------------------------------------------------
    public void setData(ListItem data) {
        this.data = data;
    }

    //------------------------------------------------------
    // getNext
    //
    // PURPOSE: Returns the next node in the list.
    // RETURNS: Node - the next node (or null if none)
    //------------------------------------------------------
    public Node getNext() {
        return next;
    }

    //------------------------------------------------------
    // setNext
    //
    // PURPOSE: Sets the next node reference.
    // PARAMETERS:
    //   next - the Node to link to
    // RETURNS: void
    //------------------------------------------------------
    public void setNext(Node next) {
        this.next = next;
    }

    //------------------------------------------------------
    // toString
    //
    // PURPOSE: Returns a string representation of this node and the rest of the list.
    // RETURNS: String - concatenated string representation
    //------------------------------------------------------
    public String toString() {
        String s = "";
        s += data.toString();
        if (next != null) {
            s += next.toString();
        }
        return s;
    }

}
