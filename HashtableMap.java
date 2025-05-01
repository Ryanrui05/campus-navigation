import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;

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

    @Override
    public void put(KeyType key, ValueType value) {
        if (key == null) throw new NullPointerException("Key cannot be null.");

        if ((double)(size + 1) / capacity >= 0.8)
            resize();

        int index = (key.hashCode() & 0x7fffffff) % capacity;

        if (table[index] == null)
            table[index] = new LinkedList<>();

        for (Pair pair : table[index]) {
            if (pair.key.equals(key))
                throw new IllegalArgumentException("Duplicate key.");
        }

        table[index].add(new Pair(key, value));
        size++;
    }

    @Override
    public ValueType get(KeyType key) {
        int index = (key.hashCode() & 0x7fffffff) % capacity;
        LinkedList<Pair> bucket = table[index];

        if (bucket == null)
            throw new NoSuchElementException("Key not found.");

        for (Pair pair : bucket) {
            if (pair.key.equals(key)) {
                return pair.value;
            }
        }

        throw new NoSuchElementException("Key not found.");
    }

    @Override
    public ValueType remove(KeyType key) {
        int index = (key.hashCode() & 0x7fffffff) % capacity;
        LinkedList<Pair> bucket = table[index];

        if (bucket != null) {
            for (Pair pair : bucket) {
                if (pair.key.equals(key)) {
                    ValueType val = pair.value;
                    bucket.remove(pair);
                    size--;
                    return val;
                }
            }
        }

        throw new NoSuchElementException("Key not found.");
    }

    @Override
    public boolean containsKey(KeyType key) {
        int index = (key.hashCode() & 0x7fffffff) % capacity;
        LinkedList<Pair> bucket = table[index];

        if (bucket != null) {
            for (Pair pair : bucket) {
                if (pair.key.equals(key))
                    return true;
            }
        }

        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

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

        for (LinkedList<Pair> bucket : oldTable) {
            if (bucket != null) {
                for (Pair pair : bucket) {
                    put(pair.key, pair.value);
                }
            }
        }
    }
}
