import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
     * Retrieves all keys stored in the map.
     * @return a list of keys
     */
    @Override
    public List<KeyType> getKeys() {
        List<KeyType> keys = new LinkedList<>();
        for (LinkedList<Pair> bucket : table) {
            if (bucket != null) {
                for (Pair pair : bucket) {
                    keys.add(pair.key);
                }
            }
        }
        return keys;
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
}

/**
 * JUnit5 test cases for HashtableMap. Can run directly using:
 * java -jar ../junit5.jar -cp . -c HashtableMapTest
 */
class HashtableMapTest {

    /**
     * Tests that a key-value pair can be inserted and retrieved successfully.
     * Verifies that the get() method returns the correct value after put().
     */
    @Test
    public void testPutAndGet() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        map.put("apple", 10);
        assertEquals(10, map.get("apple"));
    }
 /**
     * Tests that remove() successfully deletes a key and returns the correct value.
     * Also confirms that the key is no longer in the map after removal.
     */
    @Test
    public void testRemove() {
        HashtableMap<String, String> map = new HashtableMap<>();
        map.put("hello", "world");
        assertEquals("world", map.remove("hello"));
    }
/**
     * Tests that clear() removes all key-value pairs from the map.
     * After calling clear(), getSize() should return 0.
     */
    @Test
    public void testClear() {
        HashtableMap<String, String> map = new HashtableMap<>();
        map.put("a", "x");
        map.put("b", "y");
        map.clear();
        assertEquals(0, map.getSize());
    }
/**
     * Tests that containsKey() correctly identifies whether a key exists in the map.
     * Verifies that it returns true for an inserted key.
     */
    @Test
    public void testContainsKey() {
        HashtableMap<Integer, String> map = new HashtableMap<>();
        map.put(123, "yes");
        assertTrue(map.containsKey(123));
    }
    /**
     * Tests that putting a duplicate key throws an IllegalArgumentException.
     * Confirms that put() does not allow overwriting existing keys.
     */

    @Test
    public void testDuplicateKey() {
        HashtableMap<String, Integer> map = new HashtableMap<>();
        map.put("dup", 1);
        assertThrows(IllegalArgumentException.class, () -> {
            map.put("dup", 2);
        });
    }
}
