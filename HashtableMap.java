import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * HashtableMap implements a generic hash table using chaining for collision resolution.
 */
public class HashtableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

    /**
     * Inner class representing a key-value pair.
     */
    protected class Pair {
        public KeyType key;
        public ValueType value;

        public Pair(KeyType key, ValueType value) {
            this.key = key;
            this.value = value;
        }
    }

    protected LinkedList<Pair>[] table; // array of linked lists
    protected int size;                 // number of key-value pairs
    protected int capacity;             // size of table array

    /**
     * Constructor with custom capacity
     */
    @SuppressWarnings("unchecked")
    public HashtableMap(int capacity) {
        this.capacity = capacity;
        this.table = (LinkedList<Pair>[]) new LinkedList[capacity];
        this.size = 0;
    }

    /**
     * Default constructor with capacity 64
     */
    public HashtableMap() {
        this(64);
    }

    /**
     * Adds a key-value pair to the map.
     * Throws NullPointerException if key is null.
     * Throws IllegalArgumentException if key already exists.
     * Triggers resize when load factor exceeds 0.8.
     */
    public void put(KeyType key, ValueType value) {
        if (key == null)
            throw new NullPointerException("Key cannot be null.");

        if ((double) (size + 1) / capacity >= 0.8) {
            resize();
        }

        int index = Math.abs(key.hashCode()) % capacity;

        if (table[index] == null) {
            table[index] = new LinkedList<>();
        }

        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                throw new IllegalArgumentException("Duplicate key.");
            }
        }

        table[index].add(new Pair(key, value));
        size++;
    }

    /**
     * Retrieves the value associated with the key.
     * Throws NoSuchElementException if key not found.
     */
    public ValueType get(KeyType key) {
        int index = Math.abs(key.hashCode()) % capacity;
        if (table[index] != null) {
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    return pair.value;
                }
            }
        }
        throw new NoSuchElementException("Key not found.");
    }

    /**
     * Removes and returns the value associated with the key.
     * Throws NoSuchElementException if key not found.
     */
    public ValueType remove(KeyType key) {
        int index = Math.abs(key.hashCode()) % capacity;
        if (table[index] != null) {
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    ValueType val = pair.value;
                    table[index].remove(pair);
                    size--;
                    return val;
                }
            }
        }
        throw new NoSuchElementException("Key not found.");
    }

    /**
     * Clears the map without changing capacity.
     */
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Checks if the map contains the specified key.
     */
    public boolean containsKey(KeyType key) {
        int index = Math.abs(key.hashCode()) % capacity;
        if (table[index] != null) {
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the number of key-value pairs in the map.
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the current capacity of the map.
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Doubles capacity and rehashes all key-value pairs.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        int oldCapacity = capacity;
        capacity *= 2;
        LinkedList<Pair>[] oldTable = table;
        table = (LinkedList<Pair>[]) new LinkedList[capacity];
        size = 0;

        for (int i = 0; i < oldCapacity; i++) {
            if (oldTable[i] != null) {
                for (Pair pair : oldTable[i]) {
                    put(pair.key, pair.value);
                }
            }
        }
    }

    //////////////////////////
    //   JUnit5 Test Cases  //
    //////////////////////////

    /**
     * Tests basic insertion and retrieval.
     */
    @Test
    public void testPutAndGet() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        map.put("apple", 10);
        assert map.get("apple") == 10;
    }

    /**
     * Tests if removing a key returns correct value.
     */
    @Test
    public void testRemove() {
        HashtableMap<String, String> map = new HashtableMap<>();
        map.put("hello", "world");
        String val = map.remove("hello");
        assert val.equals("world");
    }

    /**
     * Tests clear() resets size.
     */
    @Test
    public void testClear() {
        HashtableMap<String, String> map = new HashtableMap<>();
        map.put("a", "x");
        map.put("b", "y");
        map.clear();
        assert map.getSize() == 0;
    }

    /**
     * Tests containsKey() returns true when key is present.
     */
    @Test
    public void testContainsKey() {
        HashtableMap<Integer, String> map = new HashtableMap<>();
        map.put(123, "yes");
        assert map.containsKey(123);
    }

    /**
     * Tests that inserting duplicate key throws exception.
     */
    @Test
    public void testDuplicateKey() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        map.put("dup", 1);
        try {
            map.put("dup", 2);
            assert false; // Should not reach here
        } catch (IllegalArgumentException e) {
            assert true;
        }
    }
}
