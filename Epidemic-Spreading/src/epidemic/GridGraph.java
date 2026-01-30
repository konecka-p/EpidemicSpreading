package epidemic;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

import java.util.Random;
import java.util.Iterator;

public class GridGraph {
    private int size;
    private Graph graph;
    private int neighborhoodType; // 0 = von Neumann, 1 = Moore

    public GridGraph(int size, int neighborhoodType) {
        this.size = size;
        this.neighborhoodType = neighborhoodType;
        graph = new SingleGraph("Grid");

        buildGrid();
        addEdges();
    }

    public Graph getGraph() {
        return graph;
    }

    private void buildGrid() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                String nodeId = i + "_" + j;
                graph.addNode(nodeId);
                Node node = graph.getNode(nodeId);
                node.setAttribute("xy", i, j);
                node.setAttribute("state", PersonState.SUSCEPTIBLE);
                node.setAttribute("ui.style", "fill-color: #87CEFA; size:4px;");
            }
        }
    }

    // Creating vertices
    private void addNodes() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                String id = nodeId(i, j);
                Node node = graph.addNode(id);

                node.setAttribute("xy", i, -j);

                node.setAttribute("state", PersonState.SUSCEPTIBLE);
            }
        }
    }

    private void addEdges() {
        int[][] offsets;

        if (neighborhoodType == 0) {
            offsets = new int[][] { {1,0}, {-1,0}, {0,1}, {0,-1} }; // Nemann
        } else {
            offsets = new int[][] { {1,0}, {-1,0}, {0,1}, {0,-1}, {1,1}, {1,-1}, {-1,1}, {-1,-1} }; // Moore
        }

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                String nodeA = i + "_" + j;
                for (int[] offset : offsets) {
                    int nx = (i + offset[0] + size) % size;
                    int ny = (j + offset[1] + size) % size;
                    String nodeB = nx + "_" + ny;

                    String edgeId = nodeA.compareTo(nodeB) < 0 ? nodeA + "-" + nodeB : nodeB + "-" + nodeA;

                    if (graph.getEdge(edgeId) == null) {
                        graph.addEdge(edgeId, nodeA, nodeB);
                    }
                }
            }
        }
    }


    private void addVonNeumannEdges() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {

                int up    = (i - 1 + size) % size;
                int down  = (i + 1) % size;
                int left  = (j - 1 + size) % size;
                int right = (j + 1) % size;

//                addEdge(i, j, up, j);
//                addEdge(i, j, down, j);
//                addEdge(i, j, i, left);
//                addEdge(i, j, i, right);
                addEdge(i,j, i+1,j+1);
                addEdge(i,j, i+1,j-1);
                addEdge(i,j, i-1,j+1);
                addEdge(i,j, i-1,j-1);
            }
        }
    }

    private void addEdge(int i1, int j1, int i2, int j2) {
        String id1 = nodeId(i1, j1);
        String id2 = nodeId(i2, j2);

        String edgeId;
        if (id1.compareTo(id2) < 0) {
            edgeId = id1 + "-" + id2;
        } else {
            edgeId = id2 + "-" + id1;
        }

        if (graph.getEdge(edgeId) == null) {
            graph.addEdge(edgeId, id1, id2);
        }
    }

    private String nodeId(int i, int j) {
        return i + "_" + j;
    }

    public void updateNodeColors() {
        for (org.graphstream.graph.Node node : graph) {
            PersonState state = node.getAttribute("state");
            switch (state) {
                case SUSCEPTIBLE -> node.setAttribute("ui.style", "fill-color: #87CEFA; size: 4px;");
                case INFECTED    -> node.setAttribute("ui.style", "fill-color: #FF7F7F; size: 4px;");
                case RECOVERED   -> node.setAttribute("ui.style", "fill-color: #90EE90; size: 4px;");
            }
        }
    }

    public void infectRandom() {
        int i = new Random().nextInt(size);
        int j = new Random().nextInt(size);
        String id = nodeId(i, j);
        graph.getNode(id).setAttribute("state", PersonState.INFECTED);
        updateNodeColors();
    }

    public void step(double pi, double pr, int T) {
        Random rand = new Random();

        for (org.graphstream.graph.Node node : graph) {
            PersonState state = node.getAttribute("state");

            if (state == PersonState.INFECTED) {
                Iterator<org.graphstream.graph.Node> neighbors = node.getNeighborNodeIterator();
                while (neighbors.hasNext()) {
                    org.graphstream.graph.Node neighbor = neighbors.next();
                    PersonState nState = neighbor.getAttribute("state");
                    if (nState == PersonState.SUSCEPTIBLE) {
                        if (rand.nextDouble() < pi) {
                            neighbor.setAttribute("state", PersonState.INFECTED);
                        }
                    }
                }

                if (rand.nextDouble() < pr) {
                    node.setAttribute("state", PersonState.RECOVERED);
                }
            } else if (state == PersonState.RECOVERED) {
                if (rand.nextDouble() < 1.0 / T) {
                    node.setAttribute("state", PersonState.SUSCEPTIBLE);
                }
            }
        }

        updateNodeColors();
    }

    public int[] countStates() {
        int s = 0, i = 0, r = 0;
        for (org.graphstream.graph.Node node : graph) {
            PersonState state = node.getAttribute("state");
            switch (state) {
                case SUSCEPTIBLE -> s++;
                case INFECTED    -> i++;
                case RECOVERED   -> r++;
            }
        }
        return new int[]{s, i, r};
    }

}