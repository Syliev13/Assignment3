import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class BST<K extends Comparable<K>, V> implements Iterable<BST.Entry<K, V>> {

    public static class Entry<K, V> {
        private K key;
        private V value;

        Entry(K key, V value) {
            this.key   = key;
            this.value = value;
        }

        public K getKey()   { return key; }
        public V getValue() { return value; }

        @Override
        public String toString() {
            return "{" + key + " -> " + value + "}";
        }
    }

    private class Node {
        K    key;
        V    val;
        Node left, right;

        Node(K key, V val) {
            this.key = key;
            this.val = val;
        }
    }

    private Node root;
    private int  size;

    public int size() { return size; }

    public void put(K key, V val) {
        Node newNode = new Node(key, val);

        if (root == null) {
            root = newNode;
            size++;
            return;
        }

        Node current = root;
        while (true) {
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                if (current.left == null) {
                    current.left = newNode;
                    size++;
                    return;
                }
                current = current.left;
            } else if (cmp > 0) {
                if (current.right == null) {
                    current.right = newNode;
                    size++;
                    return;
                }
                current = current.right;
            } else {
                // key already exists → update value only
                current.val = val;
                return;
            }
        }
    }

    public V get(K key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if      (cmp < 0) current = current.left;
            else if (cmp > 0) current = current.right;
            else              return current.val;
        }
        return null;
    }

    public void delete(K key) {
        Node parent  = null;
        Node current = root;
        boolean isLeftChild = false;

        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                parent      = current;
                isLeftChild = true;
                current     = current.left;
            } else if (cmp > 0) {
                parent      = current;
                isLeftChild = false;
                current     = current.right;
            } else {
                break;
            }
        }

        if (current == null) return;

        if (current.left == null && current.right == null) {
            replaceChild(parent, isLeftChild, null);

        } else if (current.left == null) {
            replaceChild(parent, isLeftChild, current.right);

        } else if (current.right == null) {
            replaceChild(parent, isLeftChild, current.left);

        } else {
            Node successorParent = current;
            Node successor       = current.right;

            while (successor.left != null) {
                successorParent = successor;
                successor       = successor.left;
            }

            current.key = successor.key;
            current.val = successor.val;

            if (successorParent == current) {
                successorParent.right = successor.right;
            } else {
                successorParent.left  = successor.right;
            }
        }
        size--;
    }

    /** Helper: attach `child` to `parent` on the correct side. */
    private void replaceChild(Node parent, boolean isLeftChild, Node child) {
        if (parent == null) {
            root = child;
        } else if (isLeftChild) {
            parent.left  = child;
        } else {
            parent.right = child;
        }
    }


    @Override
    public Iterator<Entry<K, V>> iterator() {
        return new InOrderIterator();
    }

    private class InOrderIterator implements Iterator<Entry<K, V>> {

        private final Deque<Node> stack = new ArrayDeque<>();

        InOrderIterator() {
            pushLeft(root);
        }

        /** Push the node and all of its left descendants onto the stack. */
        private void pushLeft(Node node) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public Entry<K, V> next() {
            if (!hasNext()) throw new NoSuchElementException();

            Node visited = stack.pop();
            // Prepare the right subtree for future calls
            pushLeft(visited.right);

            return new Entry<>(visited.key, visited.val);
        }
    }

    public static void main(String[] args) {
        BST<Integer, String> tree = new BST<>();

        tree.put(5,  "five");
        tree.put(3,  "three");
        tree.put(7,  "seven");
        tree.put(1,  "one");
        tree.put(4,  "four");
        tree.put(6,  "six");
        tree.put(9,  "nine");

        System.out.println("size = " + tree.size());   // 7

        System.out.println("\n── In-order traversal ──");
        for (var elem : tree) {
            System.out.println("key is " + elem.getKey() + " and value is " + elem.getValue());
        }

        System.out.println("\nget(4)  = " + tree.get(4));
        System.out.println("get(99) = " + tree.get(99));

        tree.delete(3);
        System.out.println("\nAfter deleting key 3, size = " + tree.size());
        System.out.println("── In-order traversal ──");
        for (var elem : tree) {
            System.out.println("key is " + elem.getKey() + " and value is " + elem.getValue());
        }
    }
}