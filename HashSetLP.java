import java.util.Iterator;

public class HashSetLP<T> implements Set<T> {

    // We'll set the alpha threshold to 1.0.  If it's good enough for Java,
    // it's good enough for us.
    private final double maxAlpha = 0.75;

    // Since we double the table size with each resizing operation, but
    // we want to keep the table size prime, we'll just create a list of
    // "good" prime numbers. In the real world we'd go up to the max possible
    // integer, but this will be good enough for our purposes.
    private final int[] sizes = { 11, 23, 47, 97, 197, 397, 797, 1597, 3203, 6421,
            12853, 25717, 51437, 102877, 205759, 411527, 823117, 1646237, 3292489 };
    private int curSizeIdx = 0;

    @SuppressWarnings("unchecked")
    private T[] ht = (T[]) new Object[sizes[0]];

    private int numItems = 0;

    // Computes the hash index using the division method.
    private int hash(T item) {
        int hc = item.hashCode();
        return (hc & 0x7FFFFFFF) % sizes[curSizeIdx];
    }

    @SuppressWarnings("unchecked")
    private void resize() {

        // Store the old hash table.
        T[] htOld = ht;

        // Increment to the next size, and allocate the new table.
        curSizeIdx += 1;
        ht = (T[]) new Object[sizes[curSizeIdx]];
        numItems = 0;

        // Rehash all the existing elements.  This could be sped up
        // by caching the hashcode for each item, but would
        // complicate the logic.  Note that add() is guaranteed not
        // to require another resize.
        for (T item : htOld) {
            if (item != null) {
                add(item);
            }
        }
    }

    @Override
    public void add(T item) {
        double alpha = (double)(numItems + 1) / ht.length;
        if (alpha > maxAlpha) {
            resize();
        }

        int idx = hash(item);
        while (ht[idx] != null) {
            if (ht[idx].equals(item)) {
                return;
            }
            idx++;
            if (idx == ht.length) {
                idx = 0;
            }
        }
        ht[idx] = item;
        numItems++;
    }

    @Override
    public boolean contains(T item) {
        int idx = hash(item);
        while (ht[idx] != null) {
            if (ht[idx].equals(item)) {
                return true;
            }
            
            idx++;
            if (idx == ht.length) {
                idx = 0;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return numItems;
    }

    @Override
    public boolean isEmpty() {
        return numItems == 0;
    }

    private class HashTableIterator implements Iterator<T> {

        // Invariant: curIndex is ht.lenght, or it indexes a non-null entry.
        int curIndex = 0;
    
        private void findNextItem() {
            while (curIndex != ht.length && ht[curIndex] == null) {
                curIndex += 1;
            }
        }

        public HashTableIterator() {
            curIndex = 0;
            findNextItem();
        }

        @Override
        public boolean hasNext() {
            return curIndex != ht.length;
        }

        @Override
        public T next() {
            T ret = ht[curIndex++];
            findNextItem();
            return ret;
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new HashTableIterator();
    }
}
