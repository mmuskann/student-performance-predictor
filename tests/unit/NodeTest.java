package unit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tree.Node;

import static org.junit.jupiter.api.Assertions.*;

class NodeTest {
    @Test
    @DisplayName("Leaf stores its band without children")
    void leaf() {
        Node node = new Node("Low");
        assertTrue(node.isLeaf());
        assertEquals("Low", node.band);
        assertNull(node.left);
        assertNull(node.right);
    }

    @Test
    @DisplayName("Split stores the feature, threshold, and children in order")
    void split() {
        Node left = new Node("Low");
        Node right = new Node("High");
        Node node = new Node("studyHours", 5.0, left, right);
        assertFalse(node.isLeaf());
        assertEquals("studyHours", node.feature);
        assertEquals(5.0, node.threshold);
        assertSame(left, node.left);
        assertSame(right, node.right);
    }
}
