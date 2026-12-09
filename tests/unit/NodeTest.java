package unit;
import tree.Node;

public class NodeTest {
    public static void main(String[] args) {
        Node lowNode = new Node("Low");

        if (!"Low".equals(lowNode.band)) {
            throw new AssertionError("Expected band to be Low, but got " + lowNode.band);
        } else {
            System.out.println("Band test passed");
        }

        if (!lowNode.isLeaf()) {
            throw new AssertionError("Expected the Low node to be a leaf.");
        } else {
            System.out.println("Leaf test passed");
        }

        Node highNode = new Node("High");
        Node notLeafNode = new Node("studyHours", 5.0, lowNode, highNode);

        if (notLeafNode.isLeaf()) {
            throw new AssertionError("Expected isLeaf() to return false for the non-leaf node.");
        } else {
            System.out.println("Non-leaf test passed");
        }

        if (!"studyHours".equals(notLeafNode.feature) || notLeafNode.threshold != 5.0) {
            throw new AssertionError("Expected the non-leaf node to use studyHours and 5.0.");
        } else {
            System.out.println("Feature and threshold test passed");
        }

        if (notLeafNode.left != lowNode || notLeafNode.right != highNode) {
            throw new AssertionError("Expected lowNode on the left and highNode on the right.");
        } else {
            System.out.println("Children test passed");
        }
    }
}