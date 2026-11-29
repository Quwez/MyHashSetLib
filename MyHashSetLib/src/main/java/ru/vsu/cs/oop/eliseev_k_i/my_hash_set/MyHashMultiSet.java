package ru.vsu.cs.oop.eliseev_k_i.my_hash_set;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyHashMultiSet<T> implements Iterable<T> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private static class Node<T> {
        T value;
        int count;

        Node(T value, int count) {
            this.value = value;
            this.count = count;
        }
    }

    private LinkedList<Node<T>>[] buckets;
    private int totalSize;
    private int uniqueSize;

    public MyHashMultiSet() {
        initBuckets(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    private void initBuckets(int capacity) {
        buckets = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++) {
            buckets[i] = new LinkedList<>();
        }
        totalSize = 0;
        uniqueSize = 0;
    }

    private int getIndex(T element, int capacity) {
        if (element == null) {
            return 0;
        }
        return (element.hashCode() & 0x7fffffff) % capacity;
    }

    private void resize() {
        LinkedList<Node<T>>[] oldBuckets = buckets;
        int newCapacity = oldBuckets.length * 2;
        initBuckets(newCapacity);

        for (LinkedList<Node<T>> bucket : oldBuckets) {
            for (Node<T> node : bucket) {
                int index = getIndex(node.value, newCapacity);
                buckets[index].add(new Node<>(node.value, node.count));
                totalSize += node.count;
                uniqueSize++;
            }
        }
    }

    public void add(T element) {
        int index = getIndex(element, buckets.length);
        for (Node<T> node : buckets[index]) {
            if (Objects.equals(node.value, element)) {
                node.count++;
                totalSize++;
                return;
            }
        }

        if (uniqueSize >= buckets.length * LOAD_FACTOR) {
            resize();
            index = getIndex(element, buckets.length);
        }

        buckets[index].add(new Node<>(element, 1));
        totalSize++;
        uniqueSize++;
    }

    public boolean remove(T element) {
        int index = getIndex(element, buckets.length);
        for (int i = 0; i < buckets[index].size(); i++) {
            Node<T> node = buckets[index].get(i);
            if (Objects.equals(node.value, element)) {
                if (node.count > 1) {
                    node.count--;
                } else {
                    buckets[index].remove(i);
                    uniqueSize--;
                }
                totalSize--;
                return true;
            }
        }
        return false;
    }

    public int count(T element) {
        int index = getIndex(element, buckets.length);
        for (Node<T> node : buckets[index]) {
            if (Objects.equals(node.value, element)) {
                return node.count;
            }
        }
        return 0;
    }

    public boolean contains(T element) {
        return count(element) > 0;
    }

    public int size() {
        return totalSize;
    }

    public int uniqueSize() {
        return uniqueSize;
    }

    public boolean isEmpty() {
        return totalSize == 0;
    }

    public void clear() {
        initBuckets(DEFAULT_CAPACITY);
    }

    public MyHashMultiSet<T> union(MyHashMultiSet<T> other) {
        Objects.requireNonNull(other);
        MyHashMultiSet<T> result = new MyHashMultiSet<>();
        for (T item : this) {
            result.add(item);
        }
        for (T item : other) {
            result.add(item);
        }
        return result;
    }

    public MyHashMultiSet<T> intersection(MyHashMultiSet<T> other) {
        Objects.requireNonNull(other);
        MyHashMultiSet<T> result = new MyHashMultiSet<>();
        for (LinkedList<Node<T>> bucket : buckets) {
            for (Node<T> node : bucket) {
                int minCount = Math.min(node.count, other.count(node.value));
                for (int i = 0; i < minCount; i++) {
                    result.add(node.value);
                }
            }
        }
        return result;
    }

    public MyHashMultiSet<T> difference(MyHashMultiSet<T> other) {
        Objects.requireNonNull(other);
        MyHashMultiSet<T> result = new MyHashMultiSet<>();
        for (LinkedList<Node<T>> bucket : buckets) {
            for (Node<T> node : bucket) {
                int diffCount = node.count - other.count(node.value);
                for (int i = 0; i < diffCount; i++) {
                    result.add(node.value);
                }
            }
        }
        return result;
    }

    private class MultiSetIterator implements Iterator<T> {
        private int bucketIndex = 0;
        private int nodeIndex = 0;
        private int remainingCount = 0;

        MultiSetIterator() {
            advanceToNextNode();
        }

        private void advanceToNextNode() {
            while (bucketIndex < buckets.length) {
                if (nodeIndex < buckets[bucketIndex].size()) {
                    remainingCount = buckets[bucketIndex].get(nodeIndex).count;
                    return;
                }
                bucketIndex++;
                nodeIndex = 0;
            }
            remainingCount = 0;
        }

        @Override
        public boolean hasNext() {
            return remainingCount > 0;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            T value = buckets[bucketIndex].get(nodeIndex).value;
            remainingCount--;
            if (remainingCount == 0) {
                nodeIndex++;
                advanceToNextNode();
            }
            return value;
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new MultiSetIterator();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MyHashMultiSet<?> that = (MyHashMultiSet<?>) o;
        if (this.totalSize != that.totalSize || this.uniqueSize != that.uniqueSize) {
            return false;
        }
        for (LinkedList<Node<T>> bucket : buckets) {
            for (Node<T> node : bucket) {
                @SuppressWarnings("unchecked")
                MyHashMultiSet<T> typedThat = (MyHashMultiSet<T>) that;
                if (typedThat.count(node.value) != node.count) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 0;
        for (LinkedList<Node<T>> bucket : buckets) {
            for (Node<T> node : bucket) {
                result += Objects.hashCode(node.value) ^ node.count;
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (LinkedList<Node<T>> bucket : buckets) {
            for (Node<T> node : bucket) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(node.value).append(" (x").append(node.count).append(")");
                first = false;
            }
        }
        sb.append("]");
        return sb.toString();
    }
}