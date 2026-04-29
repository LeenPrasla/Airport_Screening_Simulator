//-----------------------------------------
// CLASS: ListItem
//
// Author: Leen Prasla, 8016647
//
// REMARKS:
// Abstract base class for items that can be stored in the custom LinkedList.
//-----------------------------------------
public abstract class ListItem {
    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE: Compares this object with another ListItem object.
    // PARAMETERS:
    //   data - the ListItem to compare against
    // RETURNS: int - negative if this < data, 0 if equal, positive if this > data
    //------------------------------------------------------
    public abstract int compareTo(ListItem data);

    //------------------------------------------------------
    // compareTo
    //
    // PURPOSE:
    //   Compare this object against a raw integer key (e.g., ID or time).
    //
    // PARAMETERS:
    //   data - integer key to compare with
    //
    // RETURNS:
    //   int - negative if this < data,
    //         zero     if this == data,
    //         positive if this > data
    //------------------------------------------------------
    public abstract int compareTo(int data);

    //------------------------------------------------------
    // getID
    //
    // PURPOSE: Returns the unique identifier of the item.
    // RETURNS: int - unique ID of the object
    //------------------------------------------------------
    public abstract int getID();

    //------------------------------------------------------
    // toString
    //
    // PURPOSE: Returns details of the object.
    // RETURNS: String
    //-----------------------------------------------------
    public abstract String toString();
}
