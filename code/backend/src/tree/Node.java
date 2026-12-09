package tree;

public class Node implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    public final String feature;
    public final double threshold;
    public final Node left;
    public final Node right;
    public final String band;

  
    public Node(String band) {
        
        this.band = band;
        this.feature = null;
        this.threshold = 0.0;
        this.left = null;
        this.right = null;
    }

    public Node(String feature, double threshold, Node left, Node right) {
        this.feature = feature;
        this.threshold = threshold;
        this.left = left;
        this.right = right;
        this.band = null;
    }

    public boolean isLeaf() {
        return band != null;
    }
}