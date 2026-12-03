package dsa;

// Basic Binary Search Tree for laptop IDs.
public class LaptopBST {
    private class Node {
        int id;
        Node left;
        Node right;

        Node(int id) {
            this.id = id;
        }
    }

    private Node root;

    public void insert(int id) {
        root = insertNode(root, id);
    }

    private Node insertNode(Node node, int id) {
        if (node == null) {
            return new Node(id);
        }

        if (id < node.id) {
            node.left = insertNode(node.left, id);
        } else if (id > node.id) {
            node.right = insertNode(node.right, id);
        }

        return node;
    }

    public boolean search(int id) {
        Node current = root;

        while (current != null) {
            if (current.id == id) {
                return true;
            }

            if (id < current.id) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return false;
    }
}
