package implementations;

import java.util.EmptyStackException;
import java.util.NoSuchElementException;
import utilities.Iterator;
import utilities.StackADT;

/**
 * An array-backed implementation of the {@link StackADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class delegates all storage to an internal {@link MyArrayList},
 * treating the end of the list as the top of the stack. {@link #push(String)}
 * appends to the end; {@link #pop()} and {@link #peek()} access the last
 * element. A stack follows a <strong>Last-In, First-Out (LIFO)</strong>
 * ordering policy: the last element pushed is the first one returned.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyStack<E>}), allowing any object type to be stored in the stack.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 *
 * @author Yassine Ouzzi
 */
public class MyStack implements StackADT
{
    private MyArrayList list;

    /**
     * Constructs an empty stack backed by a {@link MyArrayList}.
     */
    public MyStack()
    {
        this.list = new MyArrayList();
    }

    /**
     * Constructs an empty stack backed by a {@link MyArrayList} with the
     * specified initial capacity.
     *
     * @param initialCapacity the initial capacity of the underlying array list
     * @throws IllegalArgumentException if {@code initialCapacity} is less than or equal to 0
     */
    public MyStack(int initialCapacity)
    {
        this.list = new MyArrayList(initialCapacity);
    }

    /**
     * Constructs an empty stack backed by a {@link MyArrayList} with the
     * specified initial capacity and growth rate.
     *
     * @param initialCapacity the initial capacity of the underlying array list
     * @param growthRate      the decimal percentage growth rate
     * @throws IllegalArgumentException if {@code initialCapacity <= 0} or {@code growthRate <= 0}
     */
    public MyStack(int initialCapacity, double growthRate)
    {
        this.list = new MyArrayList(initialCapacity, growthRate);
    }

    @Override
    public void push(String toAdd) throws NullPointerException
    {
        if (toAdd == null)
        {
            throw new NullPointerException("Cannot push null element onto the stack.");
        }
        this.list.add(toAdd);
    }

    @Override
    public String pop() throws EmptyStackException
    {
        if (isEmpty())
        {
            throw new EmptyStackException();
        }
        return this.list.remove(this.list.size() - 1);
    }

    @Override
    public String peek() throws EmptyStackException
    {
        if (isEmpty())
        {
            throw new EmptyStackException();
        }
        return this.list.get(this.list.size() - 1);
    }

    @Override
    public void clear()
    {
        this.list.clear();
    }

    @Override
    public boolean isEmpty()
    {
        return this.list.isEmpty();
    }

    @Override
    public String[] toArray(String[] holder) throws NullPointerException
    {
        if (holder == null)
        {
            throw new NullPointerException("Destination array cannot be null.");
        }
        return this.list.toArray(holder);
    }

    @Override
    public boolean contains(String toFind) throws NullPointerException
    {
        if (toFind == null)
        {
            throw new NullPointerException("Cannot search for a null element.");
        }
        return this.list.contains(toFind);
    }

    @Override
    public int search(String toFind)
    {
        if (toFind == null)
        {
            return -1;
        }

        int n = this.list.size();
        for (int i = n - 1; i >= 0; i--)
        {
            if (toFind.equals(this.list.get(i)))
            {
                return n - i;
            }
        }
        return -1;
    }

    @Override
    public Iterator iterator()
    {
        return new StackIterator();
    }

    @Override
    public boolean equals(StackADT that)
    {
        if (that == null || this.size() != that.size())
        {
            return false;
        }

        Iterator thisIt = this.iterator();
        Iterator thatIt = that.iterator();

        while (thisIt.hasNext() && thatIt.hasNext())
        {
            String a = thisIt.next();
            String b = thatIt.next();
            if (!a.equals(b))
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public int size()
    {
        return this.list.size();
    }

    /**
     * Private iterator implementation that traverses the stack from bottom to top.
     */
    private class StackIterator implements Iterator
    {
        private int cursor = 0;

        @Override
        public boolean hasNext()
        {
            return this.cursor < list.size();
        }

        @Override
        public String next() throws NoSuchElementException
        {
            if (!hasNext())
            {
                throw new NoSuchElementException("No more elements in the stack.");
            }
            return list.get(this.cursor++);
        }
    }
}