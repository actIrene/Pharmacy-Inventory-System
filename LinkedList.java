public class LinkedList<E> {
    private Node<E> first, current, last;

    public LinkedList() {
        first = current = last = null;
    }

    public boolean isEmpty() {
        return (first == null);
    }

    public void clear() {
        first = current = last = null;
    }

    public void insertAtFront(E insertItem) {
        Node<E> newNode = new Node<>(insertItem);
        if (isEmpty()) {
            first = newNode;
            last = newNode;
        } else {
            newNode.next = first;
            first = newNode;
        }
    }

    public void insertAtBack(E insertItem) {
        Node<E> newNode = new Node<>(insertItem);
        if (isEmpty()) {
            first = newNode;
            last = newNode;
        } else {
            last.next = newNode;
            last = newNode;
        }
    }

    public E removeFromFront() {
        E removeItem = null;
        if (isEmpty()) {
            return removeItem;
        }
        removeItem = first.data;
        if (first == last) {
            first = null;
            last = null;
        } else {
            first = first.next;
        }
        return removeItem;
    }

    public void removeAfter(E targetNo) {
        Node<E> currentNode = first;

        while (currentNode != null) {
            if (currentNode.data.equals(targetNo) && currentNode.next != null) {
                if (currentNode.next == last) {
                    last = currentNode;        // the removed node was the last node
                }
                currentNode.next = currentNode.next.next;
            }
            currentNode = currentNode.next;
        }
    }

    public E getFirst() {
        if (isEmpty()) {
            return null;
        } else {
            current = first;
            return current.data;
        }
    }

    public E getNext() {
        if (current == last || current == null)
            return null;
        else {
            current = current.next;
            return current.data;
        }
    }
}
