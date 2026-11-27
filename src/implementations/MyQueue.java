package implementations;

import exceptions.EmptyQueueException;
import utilities.Iterator;
import utilities.QueueADT;

/**
 * A doubly linked list-backed implementation of the {@link QueueADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class delegates all storage to an internal {@link MyDLL}, treating
 * index {@code 0} as the front of the queue and the last index as the back.
 * {@link #enqueue(String)} appends to the back; {@link #dequeue()} and
 * {@link #peek()} access the front. A queue follows a
 * <strong>First-In, First-Out (FIFO)</strong> ordering policy: the first
 * element enqueued is the first one returned.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyQueue<E>}), allowing any object type to be stored in the queue.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 */

/**
 * Implements a queue using a doubly linked list.
 * The queue follows First-In, First-Out (FIFO) ordering.
 */
public class MyQueue implements QueueADT {

    private MyDLL list;

    /**
     * Creates an empty queue.
     */
    public MyQueue() {
        list = new MyDLL();
    }

    /**
     * Adds an element to the end of the queue.
     *
     * @param toAdd The String to add.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public void enqueue(String toAdd) {

        if (toAdd == null) {
            throw new NullPointerException();
        }

        list.add(toAdd);
    }

    /**
     * Removes and returns the first element in the queue.
     *
     * @return The removed element.
     * @throws EmptyQueueException If the queue is empty.
     */
    @Override
    public String dequeue() throws EmptyQueueException {

        if (isEmpty()) {
            throw new EmptyQueueException("Queue is empty.");
        }

        return list.remove(0);
    }

    /**
     * Returns the first element without removing it.
     *
     * @return The first element in the queue.
     * @throws EmptyQueueException If the queue is empty.
     */
    @Override
    public String peek() throws EmptyQueueException {

        if (isEmpty()) {
            throw new EmptyQueueException("Queue is empty.");
        }

        return list.get(0);
    }

    /**
     * Removes all elements from the queue.
     */
    @Override
    public void dequeueAll() {
        list.clear();
    }

    /**
     * Checks whether the queue is empty.
     *
     * @return True if the queue is empty.
     */
    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    /**
     * Checks whether an element exists in the queue.
     *
     * @param toFind The String to search for.
     * @return True if the element is found.
     * @throws NullPointerException If the element is null.
     */
    @Override
    public boolean contains(String toFind) {
        return list.contains(toFind);
    }

    /**
     * Searches for an element in the queue.
     * The front of the queue starts at position 1.
     *
     * @param toFind The String to search for.
     * @return The position of the element or -1 if not found.
     */
    @Override
    public int search(String toFind) {

        if (toFind == null) {
            return -1;
        }

        int index = list.indexOf(toFind);

        if (index == -1) {
            return -1;
        }

        return index + 1;
    }

    /**
     * Returns an iterator that traverses the queue
     * from front to back.
     *
     * @return An iterator for the queue.
     */
    @Override
    public Iterator iterator() {
        return list.iterator();
    }

    /**
     * Compares this queue with another queue.
     * Both queues must contain the same elements
     * in the same order to be equal.
     *
     * @param that The queue to compare.
     * @return True if both queues are equal.
     */
    @Override
    public boolean equals(QueueADT that) {

        if (that == null || size() != that.size()) {
            return false;
        }

        Iterator first = iterator();
        Iterator second = that.iterator();

        while (first.hasNext()) {

            if (!first.next().equals(second.next())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Copies the queue elements into an array
     * from front to back.
     *
     * @param holder The array used to store the elements.
     * @return An array containing the queue elements.
     * @throws NullPointerException If the array is null.
     */
    @Override
    public String[] toArray(String[] holder) {
        return list.toArray(holder);
    }

    /**
     * Returns the number of elements in the queue.
     *
     * @return The current size of the queue.
     */
    @Override
    public int size() {
        return list.size();
    }
}
