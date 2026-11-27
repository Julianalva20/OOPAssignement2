package implementations;

import java.util.Arrays;
import java.util.NoSuchElementException;

import utilities.Iterator;
import utilities.ListADT;

/**
 * A dynamic array-based implementation of the {@link ListADT} interface,
 * for use in CPRG 304 at SAIT.
 * <p>
 * This class stores {@link String} elements in an internally managed array
 * that grows automatically when capacity is reached. The growth amount is
 * determined by a configurable growth rate expressed as a decimal percentage
 * of the current array length (e.g., {@code 0.25} means 25% growth).
 * All index parameters are zero-based unless otherwise noted.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code MyArrayList<E>}), allowing any object type to be stored in the list.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its implementations.
 * </p>
 *
 * @author Yassine Ouzzi
 */
public class MyArrayList implements ListADT
{
    private static final int DEFAULT_CAPACITY = 10;
    private static final double DEFAULT_GROWTH_RATE = 0.5;

    private String[] array;
    private int size;
    private double growthRate;

    /**
     * Constructs an empty list with a default initial capacity of 10
     * and a default growth rate of 0.5 (50%).
     */
    public MyArrayList()
    {
        this(DEFAULT_CAPACITY, DEFAULT_GROWTH_RATE);
    }

    /**
     * Constructs an empty list with the specified initial capacity and
     * a default growth rate of 0.5 (50%).
     *
     * @param initialCapacity the initial capacity of the backing array
     * @throws IllegalArgumentException if {@code initialCapacity} is less than or equal to 0
     */
    public MyArrayList(int initialCapacity)
    {
        this(initialCapacity, DEFAULT_GROWTH_RATE);
    }

    /**
     * Constructs an empty list with the specified initial capacity and growth rate.
     *
     * @param initialCapacity the initial capacity of the backing array
     * @param growthRate      the decimal percentage growth rate (must be greater than 0)
     * @throws IllegalArgumentException if {@code initialCapacity <= 0} or {@code growthRate <= 0}
     */
    public MyArrayList(int initialCapacity, double growthRate)
    {
        if (initialCapacity <= 0)
        {
            throw new IllegalArgumentException("Initial capacity must be greater than 0.");
        }
        if (growthRate <= 0)
        {
            throw new IllegalArgumentException("Growth rate must be greater than 0.");
        }
        this.array = new String[initialCapacity];
        this.growthRate = growthRate;
        this.size = 0;
    }

    /**
     * Increases the capacity of the backing array based on the configured growth rate
     * whenever the array reaches full capacity.
     */
    private void ensureCapacity()
    {
        if (this.size == this.array.length)
        {
            int growthAmount = Math.max(1, (int) Math.ceil(this.array.length * this.growthRate));
            this.array = Arrays.copyOf(this.array, this.array.length + growthAmount);
        }
    }

    @Override
    public int size()
    {
        return this.size;
    }

    @Override
    public void clear()
    {
        for (int i = 0; i < this.size; i++)
        {
            this.array[i] = null;
        }
        this.size = 0;
    }

    @Override
    public boolean add(int index, String toAdd) throws NullPointerException, IndexOutOfBoundsException
    {
        if (toAdd == null)
        {
            throw new NullPointerException("Cannot add null element to the list.");
        }
        if (index < 0 || index > this.size)
        {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.size);
        }

        ensureCapacity();

        if (index < this.size)
        {
            System.arraycopy(this.array, index, this.array, index + 1, this.size - index);
        }

        this.array[index] = toAdd;
        this.size++;
        return true;
    }

    @Override
    public boolean add(String toAdd) throws NullPointerException
    {
        if (toAdd == null)
        {
            throw new NullPointerException("Cannot add null element to the list.");
        }

        ensureCapacity();
        this.array[this.size++] = toAdd;
        return true;
    }

    @Override
    public boolean addAll(ListADT toAdd) throws NullPointerException
    {
        if (toAdd == null)
        {
            throw new NullPointerException("Cannot add elements from a null list.");
        }

        boolean changed = false;
        Iterator it = toAdd.iterator();
        while (it.hasNext())
        {
            add(it.next());
            changed = true;
        }
        return changed;
    }

    @Override
    public String get(int index) throws IndexOutOfBoundsException
    {
        if (index < 0 || index >= this.size)
        {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.size);
        }
        return this.array[index];
    }

    @Override
    public String remove(int index) throws IndexOutOfBoundsException
    {
        if (index < 0 || index >= this.size)
        {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.size);
        }

        String removed = this.array[index];
        int numMoved = this.size - index - 1;
        if (numMoved > 0)
        {
            System.arraycopy(this.array, index + 1, this.array, index, numMoved);
        }
        this.array[--this.size] = null;
        return removed;
    }

    @Override
    public String remove(String toRemove) throws NullPointerException
    {
        if (toRemove == null)
        {
            throw new NullPointerException("Cannot remove a null element.");
        }

        int index = indexOf(toRemove);
        if (index != -1)
        {
            return remove(index);
        }
        return null;
    }

    @Override
    public String set(int index, String toChange) throws NullPointerException, IndexOutOfBoundsException
    {
        if (toChange == null)
        {
            throw new NullPointerException("Cannot set a null element in the list.");
        }
        if (index < 0 || index >= this.size)
        {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.size);
        }

        String old = this.array[index];
        this.array[index] = toChange;
        return old;
    }

    @Override
    public boolean isEmpty()
    {
        return this.size == 0;
    }

    @Override
    public boolean contains(String toFind) throws NullPointerException
    {
        if (toFind == null)
        {
            throw new NullPointerException("Cannot search for a null element.");
        }
        return indexOf(toFind) != -1;
    }

    @Override
    public int indexOf(String toFind) throws NullPointerException
    {
        if (toFind == null)
        {
            throw new NullPointerException("Cannot search for a null element.");
        }

        for (int i = 0; i < this.size; i++)
        {
            if (toFind.equals(this.array[i]))
            {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String[] toArray(String[] toHold) throws NullPointerException
    {
        if (toHold == null)
        {
            throw new NullPointerException("Destination array cannot be null.");
        }

        if (toHold.length < this.size)
        {
            return Arrays.copyOf(this.array, this.size);
        }

        System.arraycopy(this.array, 0, toHold, 0, this.size);
        if (toHold.length > this.size)
        {
            toHold[this.size] = null;
        }
        return toHold;
    }

    @Override
    public Iterator iterator()
    {
        return new ArrayListIterator();
    }

    /**
     * Private iterator implementation that traverses the list from index 0 to size - 1.
     */
    private class ArrayListIterator implements Iterator
    {
        private int cursor = 0;

        @Override
        public boolean hasNext()
        {
            return this.cursor < size;
        }

        @Override
        public String next() throws NoSuchElementException
        {
            if (!hasNext())
            {
                throw new NoSuchElementException("No more elements in the list.");
            }
            return array[this.cursor++];
        }
    }
}