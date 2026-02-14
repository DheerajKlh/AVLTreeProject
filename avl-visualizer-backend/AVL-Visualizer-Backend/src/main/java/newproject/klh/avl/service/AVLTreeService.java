package newproject.klh.avl.service; // Use your actual package name

import org.springframework.stereotype.Service;
import newproject.klh.avl.model.TreeJson;
import java.util.ArrayList;
import java.util.List;

class TreeNode {
    int data;
    int height = 1;
    TreeNode left, right;

    public TreeNode(int data) {
        this.data = data;
    }
}

@Service
public class AVLTreeService {
    private TreeNode root = null;

    // --- MAIN INSERT: Returns Steps (List of Trees) ---
    public List<TreeJson> insert(int value) {
        List<TreeJson> steps = new ArrayList<>();

        // STEP 1: Simulate a "Bad" Insert (Standard BST without balancing)
        // We make a COPY so we don't mess up the real tree yet.
        if (root != null) {
            TreeNode tempRoot = deepCopy(root);
            tempRoot = insertBSTOnly(tempRoot, value); 
            steps.add(convertToJson(tempRoot)); // Snapshot 1: Unbalanced
        } else {
            // First node ever is always balanced, but let's add it for consistency
            TreeNode temp = new TreeNode(value);
            steps.add(convertToJson(temp));
        }

        // STEP 2: The Real AVL Insert (With Balancing)
        root = insert_Node(root, value);
        steps.add(convertToJson(root)); // Snapshot 2: Balanced

        return steps;
    }

    // --- OTHER PUBLIC METHODS ---
    public TreeJson delete(int value) {
        root = delete_Node(root, value);
        return convertToJson(root);
    }

    public TreeJson getTree() {
        return convertToJson(root);
    }

    public void resetTree() {
        root = null;
    }

    public List<String> getSearchPath(int value) {
        List<String> path = new ArrayList<>();
        TreeNode current = root;
        while (current != null) {
            path.add(String.valueOf(current.data));
            if (value == current.data) return path;
            if (value < current.data) current = current.left;
            else current = current.right;
        }
        return path;
    }

    // --- HELPER: Deep Copy (Crucial for Snapshot 1) ---
    private TreeNode deepCopy(TreeNode node) {
        if (node == null) return null;
        TreeNode newNode = new TreeNode(node.data);
        newNode.height = node.height;
        newNode.left = deepCopy(node.left);
        newNode.right = deepCopy(node.right);
        return newNode;
    }

    // --- HELPER: Standard BST Insert (Crucial for Snapshot 1) ---
    private TreeNode insertBSTOnly(TreeNode node, int data) {
        if (node == null) return new TreeNode(data);
        if (data < node.data) node.left = insertBSTOnly(node.left, data);
        else node.right = insertBSTOnly(node.right, data);
        
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        return node;
    }

    // --- JSON CONVERTER (With Red Color for Imbalance) ---
    private TreeJson convertToJson(TreeNode node) {
        if (node == null) return null;

        TreeJson json = new TreeJson(String.valueOf(node.data));
        json.attributes.put("Height", String.valueOf(node.height));

        // Check if unbalanced to color it RED
        int balance = getBalance(node);
        if (Math.abs(balance) > 1) {
            json.attributes.put("color", "#ff0000"); // Red
            json.attributes.put("status", "Unbalanced (" + balance + ")");
        }

        if (node.left != null) json.children.add(convertToJson(node.left));
        if (node.right != null) json.children.add(convertToJson(node.right));

        return json;
    }

    // --- CORE AVL ALGORITHMS ---
    private int getHeight(TreeNode node) {
        return (node == null) ? 0 : node.height;
    }

    private int getBalance(TreeNode node) {
        if (node == null) return 0;
        return getHeight(node.left) - getHeight(node.right);
    }

    private void updateHeight(TreeNode node) {
        if (node != null) node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
    }

    private TreeNode rightRotate(TreeNode y) {
        TreeNode x = y.left;
        TreeNode T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private TreeNode leftRotate(TreeNode x) {
        TreeNode y = x.right;
        TreeNode T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private TreeNode insert_Node(TreeNode node, int data) {
        if (node == null) return new TreeNode(data);

        if (data < node.data) node.left = insert_Node(node.left, data);
        else node.right = insert_Node(node.right, data);

        updateHeight(node);
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) return rightRotate(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    private TreeNode delete_Node(TreeNode root, int data) {
        if (root == null) return root;
        if (data < root.data) root.left = delete_Node(root.left, data);
        else if (data > root.data) root.right = delete_Node(root.right, data);
        else {
            if ((root.left == null) || (root.right == null)) {
                TreeNode temp = (root.left != null) ? root.left : root.right;
                if (temp == null) { temp = root; root = null; } 
                else root = temp;
            } else {
                TreeNode temp = minValueNode(root.right);
                root.data = temp.data;
                root.right = delete_Node(root.right, temp.data);
            }
        }
        if (root == null) return root;
        updateHeight(root);
        int balance = getBalance(root);

        if (balance > 1 && getBalance(root.left) >= 0) return rightRotate(root);
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }
        if (balance < -1 && getBalance(root.right) <= 0) return leftRotate(root);
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }
        return root;
    }

    private TreeNode minValueNode(TreeNode node) {
        TreeNode current = node;
        while (current.left != null) current = current.left;
        return current;
    }
}