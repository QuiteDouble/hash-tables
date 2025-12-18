import java.util.ArrayList;
import java.util.Iterator;

class HashSetSC<T> implements Set<T> {

    // We'll set the alpha threshold to 1.0, just to force resizes more often.
    // In the real world, I'd probably set it higher.
    private final double maxAlpha = 1.0;

    // Since we double the table size with each resizing operation, but
    // we want to keep the table size prime, we'll just create a list of
    // "good" prime numbers. In the real world we'd go up to the max possible
    // integer, but this will be good enough for our purposes.
    private final int[] sizes = { 5, 11, 23, 47, 97, 197, 397, 797, 1597, 3203, 6421,
            12853, 25717, 51437, 102877, 205759, 411527, 823117, 1646237, 3292489 };
    private int curSizeIdx = 0;

    // https://stackoverflow.com/questions/8559092/how-can-i-create-an-array-of-arraylists
    // See the answer from Marcus.
    @SuppressWarnings("unchecked")
    private ArrayList<T>[] ht = (ArrayList<T>[]) new ArrayList[sizes[0]];

    private int numItems = 0;

    // Computes the hash index using the division method.
    private int hash(T item) {
        int hc = item.hashCode();
        return (hc & 0x7FFFFFFF) % sizes[curSizeIdx];
    }

    @SuppressWarnings("unchecked")
    private void resize() {

        // Store the old hash table.
        ArrayList<T>[] htOld = ht;

        // Increment to the next size, and allocate the new table.
        curSizeIdx += 1;
        ht = (ArrayList<T>[]) new ArrayList[sizes[curSizeIdx]];
        numItems = 0;

        // Rehash all the existing elements.  This could be sped up
        // by caching the hashcode for each item, but would
        // complicate the logic.  Note that add() is guaranteed not
        // to require another resize.
        for (ArrayList<T> a : htOld) {
            if (a != null) {
                for (T item : a) {
                    add(item);
                }
            }
        }

    }

    @Override
    public void add(T item) {
        int idx = hash(item);
        if (ht[idx] == null) {
            ht[idx] = new ArrayList<>();
        }
        if (!ht[idx].contains(item)) {
            ht[idx].add(item);
            numItems++;
    
            // Check alpha (load factor)
            double alpha = (double) numItems / sizes[curSizeIdx];
            if (alpha > maxAlpha) {
                resize();
            }
        }
    }

    @Override
    public boolean contains(T item) {
        int idx = hash(item);
    ArrayList<T> bucket = ht[idx];

    if (bucket == null) return false;
    return bucket.contains(item);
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

        // Invariant: curBucket is either ht.length, or indexes a non-empty bucket.
        int curBucket;
        int curIndex = 0;
    
        private void findNextBucket() {
            while (curBucket != ht.length && ht[curBucket] == null) {
                curBucket += 1;
            }
        }

        public HashTableIterator() {
            curBucket = 0;
            findNextBucket();
        }

        @Override
        public boolean hasNext() {
            return curBucket != ht.length;
        }

        @Override
        public T next() {
            T ret = ht[curBucket].get(curIndex++);
            if (curIndex == ht[curBucket].size()) {
                curBucket += 1;
                findNextBucket();
                curIndex = 0;
            }
            return ret;
        }

    }
    @Override
    public Iterator<T> iterator() {
        return new HashTableIterator();
    }
}
