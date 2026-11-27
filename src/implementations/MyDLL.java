package implementations;

import java.util.Arrays;
import java.util.NoSuchElementException;
import utilities.Iterator;
import utilities.ListADT;

/**
 * A doubly linked list (DLL) implementation of the {@link ListADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class stores {@link String} elements in a chain of {@link MyDLLNode}
 * objects, each of which holds a reference to both its predecessor ({@code pred})
 * and its successor ({@code succ}). The list maintains explicit {@code head}
 * and {@code tail} references for O(1) access to both ends of the chain.
 * Insertions and removals at arbitrary positions require O(n) traversal.
 * All index parameters are zero-based unless otherwise noted.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyDLL<E>}), allowing any object type to be stored in the list.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */

public class MyDLL implements ListADT {

    private MyDLLNode head;
    private MyDLLNode tail;
    private int size;

    /**
     * Creates an empty doubly linked list.
     */
    public MyDLL() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Returns the number of elements in the list.
     *
     * @return The current size of the list.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Removes all elements from the list.
     */
    @Override
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Adds an element at the specified index.
     *
     * @param index The position to insert the element.
     * @param toAdd The String to add.
     * @return True if the element was added.
     * @throws NullPointerException If the element is null.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    @Override
    public boolean add(int index, String toAdd) {

        if (toAdd == null) {
            throw new NullPointerException();
        }

        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException();
        }

        MyDLLNode newNode = new MyDLLNode(toAdd);

        if (size == 0) {
            head = newNode;
            tail = newNode;

        } else if (index == 0) {
            newNode.setSucc(head);
            head.setPred(newNode);
            head = newNode;

        } else if (index == size) {
            newNode.setPred(tail);
            tail.setSucc(newNode);
            tail = newNode;

        } else {
            MyDLLNode current = getNode(index);
            MyDLLNode previous = current.getPred();

            newNode.setPred(previous);
            newNode.setSucc(current);

            previous.setSucc(newNode);
            current.setPred(newNode);
        }

        size++;
        return true;
    }

    /**
     * Adds an element to the end of the list.
     *
     * @param toAdd The String to add.
     * @return True if the element was added.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public boolean add(String toAdd) {
        return add(size, toAdd);
    }

    /**
     * Adds all elements from another list to this list.
     *
     * @param toAdd The list containing elements to add.
     * @return True if this list was changed.
     * @throws NullPointerException If the list or an element is null.
     */
    @Override
    public boolean addAll(ListADT toAdd) {

        if (toAdd == null) {
            throw new NullPointerException();
        }

        Iterator it = toAdd.iterator();
        int count = toAdd.size();
        boolean changed = false;

        for (int i = 0; i < count; i++) {
            add(it.next());
            changed = true;
        }

        return changed;
    }

    /**
     * Returns the element at the specified index.
     *
     * @param index The position of the element.
     * @return The String stored at the index.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    @Override
    public String get(int index) {
        return getNode(index).getElement();
    }

    /**
     * Removes the element at the specified index.
     *
     * @param index The position of the element to remove.
     * @return The String that was removed.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    @Override
    public String remove(int index) {

        MyDLLNode current = getNode(index);

        MyDLLNode previous = current.getPred();
        MyDLLNode next = current.getSucc();

        if (previous == null) {
            head = next;
        } else {
            previous.setSucc(next);
        }

        if (next == null) {
            tail = previous;
        } else {
            next.setPred(previous);
        }

        size--;

        return current.getElement();
    }

    /**
     * Removes the first occurrence of the specified element.
     *
     * @param toRemove The String to remove.
     * @return The removed element or null if not found.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public String remove(String toRemove) {

        int index = indexOf(toRemove);

        if (index == -1) {
            return null;
        }

        return remove(index);
    }

    /**
     * Replaces an element at the specified index.
     *
     * @param index The position of the element.
     * @param toChange The new String to store.
     * @return The previous element.
     * @throws NullPointerException If the new element is null.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    @Override
    public String set(int index, String toChange) {

        if (toChange == null) {
            throw new NullPointerException();
        }

        MyDLLNode current = getNode(index);
        String previous = current.getElement();

        current.setElement(toChange);

        return previous;
    }

    /**
     * Checks whether the list is empty.
     *
     * @return True if the list contains no elements.
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Checks whether an element exists in the list.
     *
     * @param toFind The String to search for.
     * @return True if the element is found.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public boolean contains(String toFind) {
        return indexOf(toFind) != -1;
    }

    /**
     * Finds the index of the first matching element.
     *
     * @param toFind The String to search for.
     * @return The index of the element or -1 if not found.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public int indexOf(String toFind) {

        if (toFind == null) {
            throw new NullPointerException();
        }

        MyDLLNode current = head;
        int index = 0;

        while (current != null) {

            if (current.getElement().equals(toFind)) {
                return index;
            }

            current = current.getSucc();
            index++;
        }

        return -1;
    }

    /**
     * Copies the elements of the list into an array.
     *
     * @param toHold The array used to store the elements.
     * @return An array containing the list elements.
     * @throws NullPointerException If the array is null.
     */
    @Override
    public String[] toArray(String[] toHold) {

        if (toHold == null) {
            throw new NullPointerException();
        }

        if (toHold.length < size) {
            toHold = new String[size];
        }

        MyDLLNode current = head;

        for (int i = 0; i < size; i++) {
            toHold[i] = current.getElement();
            current = current.getSucc();
        }

        if (toHold.length > size) {
            toHold[size] = null;
        }

        return toHold;
    }

    /**
     * Creates an iterator that traverses the list.
     *
     * @return An iterator starting at the first element.
     */
    @Override
    public Iterator iterator() {
        return new DLLIterator();
    }

    /**
     * Finds the node at the specified index.
     *
     * @param index The position of the node.
     * @return The node at the given index.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    private MyDLLNode getNode(int index) {

        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException();
        }

        MyDLLNode current;

        if (index < size / 2) {
            current = head;

            for (int i = 0; i < index; i++) {
                current = current.getSucc();
            }

        } else {
            current = tail;

            for (int i = size - 1; i > index; i--) {
                current = current.getPred();
            }
        }

        return current;
    }

    /**
     * An iterator used to traverse the doubly linked list
     * from the first element to the last element.
     */
    private class DLLIterator implements Iterator {

        private MyDLLNode current = head;

        /**
         * Checks whether another element is available.
         *
         * @return True if another element exists.
         */
        @Override
        public boolean hasNext() {
            return current != null;
        }

        /**
         * Returns the next element and moves the iterator forward.
         *
         * @return The next String in the list.
         * @throws NoSuchElementException If no elements remain.
         */
        @Override
        public String next() {

            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            String element = current.getElement();
            current = current.getSucc();

            return element;
        }
    }
}
