package com.example;

public class CustomLinkedList<T> {

    private Node<T> first;
    private Node<T> last;
    private int size;

    private static class Node<T> {
        private T value;
        private Node<T> next;
        private Node<T> prev;
        Node(T value) {
            this.value = value;
        }
        public T getValue() {
            return value;
        }
        public void setValue(T value) {
            this.value = value;
        }
        public Node<T> getNext() {
            return next;
        }
        public void setNext(Node<T> next) {
            this.next = next;
        }
        public Node<T> getPrev() {
            return prev;
        }
        public void setPrev(Node<T> prev) {
            this.prev = prev;
        }
    }


    public int size() {
        return size;
    }

    public void addFirst(T el) {
        Node<T> newNode = new Node<>(el);
        newNode.setNext(first);
        newNode.setPrev(null);
        if (first != null) {
            first.setPrev(newNode);
        }
        first = newNode;
        if (size == 0) {
            last = newNode;
        }
        size++;
    }

    public void addLast(T el) {
        Node<T> newNode = new Node<>(el);
        newNode.setNext(null);
        newNode.setPrev(last);
        if (last != null) {
            last.setNext(newNode);
        }
        last = newNode;
        if (size == 0) {
            first = newNode;
        }
        size++;
    }

    public void add(int index, T el) {
        checkPositionIndex(index);
        if (index == 0) {
            addFirst(el);
            return;
        }
        if (index == size) {
            addLast(el);
            return;
        }
        Node<T> nextNode = getNode(index);
        Node<T> prevNode = nextNode.getPrev();
        Node<T> newNode = new Node<>(el);
        newNode.setPrev(prevNode);
        newNode.setNext(nextNode);
        prevNode.setNext(newNode);
        nextNode.setPrev(newNode);
        size++;
    }

    public T getFirst() {
        checkElementExists();
        return first.getValue();
    }

    public T getLast() {
        checkElementExists();
        return last.getValue();
    }

    public T get(int index) {
        checkElementExists();
        checkElementIndex(index);
        return getNode(index).getValue();
    }

    public T removeFirst() {
        checkElementExists();
        T value = first.getValue();
        first = first.getNext();
        if (first != null) {
            first.setPrev(null);
        } else {
            last = null; // список стал пустым
        }
        size--;
        return value;
    }

    public T removeLast() {
        checkElementExists();
        T value = last.getValue();
        last = last.getPrev();
        if (last != null) {
            last.setNext(null);
        } else {
            first = null;
        }
        size--;
        return value;
    }

    public T remove(int index) {
        checkElementExists();
        checkElementIndex(index);
        if (index == 0) {
            return removeFirst();
        }
        if (index == size - 1) {
            return removeLast();
        }
        Node<T> nodeToRemove = getNode(index);
        Node<T> prevNode = nodeToRemove.getPrev();
        Node<T> nextNode = nodeToRemove.getNext();
        prevNode.setNext(nextNode);
        nextNode.setPrev(prevNode);
        size--;
        return nodeToRemove.getValue();
    }

    private Node<T> getNode(int index) {
        if (index < (size >> 1)) { // size/2
            Node<T> current = first;
            for (int i = 0; i < index; i++) {
                current = current.getNext();
            }
            return current;
        } else {
            Node<T> current = last;
            for (int i = size - 1; i > index; i--) {
                current = current.getPrev();
            }
            return current;
        }
    }

    private void checkElementExists() {
        if (size == 0) {
            throw new IllegalStateException("List is empty");
        }
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkPositionIndex(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}