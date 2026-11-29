package ru.vsu.cs.oop.eliseev_k_i.my_hash_set;

import java.util.Iterator;
import java.util.Objects;

public class MyHashSet<T> implements Iterable<T> {
    private final MyHashMultiSet<T> storage;

    public MyHashSet() {
        this.storage = new MyHashMultiSet<>();
    }

    public boolean add(T element) {
        if (storage.contains(element)) {
            return false;
        }
        storage.add(element);
        return true;
    }

    public boolean remove(T element) {
        return storage.remove(element);
    }

    public boolean contains(T element) {
        return storage.contains(element);
    }

    public int size() {
        return storage.size();
    }

    public boolean isEmpty() {
        return storage.isEmpty();
    }

    public void clear() {
        storage.clear();
    }

    public MyHashSet<T> union(MyHashSet<T> other) {
        Objects.requireNonNull(other);
        MyHashSet<T> result = new MyHashSet<>();
        for (T item : this) {
            result.add(item);
        }
        for (T item : other) {
            result.add(item);
        }
        return result;
    }

    public MyHashSet<T> intersection(MyHashSet<T> other) {
        Objects.requireNonNull(other);
        MyHashSet<T> result = new MyHashSet<>();
        for (T item : this) {
            if (other.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public MyHashSet<T> difference(MyHashSet<T> other) {
        Objects.requireNonNull(other);
        MyHashSet<T> result = new MyHashSet<>();
        for (T item : this) {
            if (!other.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public Iterator<T> iterator() {
        return storage.iterator();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MyHashSet<?> that = (MyHashSet<?>) o;
        return Objects.equals(this.storage, that.storage);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(storage);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<T> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext()) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}