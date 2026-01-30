import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;

public class TestGS {
    public static void main(String[] args) {
        System.setProperty("org.graphstream.ui", "swing");

        Graph graph = new SingleGraph("Test");
        graph.addNode("A");
        graph.display();
    }
}
