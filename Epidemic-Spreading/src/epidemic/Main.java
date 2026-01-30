package epidemic;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.setProperty("org.graphstream.ui", "swing");

        int size = 60;
        int neighborhood = 1; // 0 = Neumann, 1 = Moore
        GridGraph grid = new GridGraph(size, neighborhood);

        grid.infectRandom();
        grid.getGraph().display();

        // (i) infects all the people and finally stops
        double pi = 0.5; // infect probability
        double pr = 0.06; //  person can recover probability
        int T = 100; //immune
        int steps = 1000;

        // (ii) stops before infecting all the people
//        double pi = 0.1; // infect probability
//        double pr = 0.1; //  person can recover probability
//        int T = 30; //immune
//        int steps = 1000;

        // (iii) never stops
//        double pi = 0.1; // infect probability
//        double pr = 0.1; //  person can recover probability
//        int T = 10; //immune
//        int steps = 1000;

        System.out.println("Step\tS\tI\tR");
        EpidemicSwingChart chart = EpidemicSwingChart.createAndShow();

        for (int t = 0; t < steps; t++) {
            grid.step(pi, pr, T);

            int[] counts = grid.countStates();

            chart.addData(counts[0], counts[1], counts[2]);
            System.out.printf("%d\t%d\t%d\t%d%n", t, counts[0], counts[1], counts[2]);
            Thread.sleep(100);
        }
    }
}
