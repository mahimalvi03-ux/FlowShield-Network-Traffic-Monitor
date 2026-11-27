public class AnalyzerTest {

    public static void main(String[] args) {

        TrafficAnalyzer.AnalysisResult result1 =
            TrafficAnalyzer.analyzeTraffic("TCP", 500);

        TrafficAnalyzer.AnalysisResult result2 =
            TrafficAnalyzer.analyzeTraffic("TCP", 2000);

        TrafficAnalyzer.AnalysisResult result3 =
            TrafficAnalyzer.analyzeTraffic("UDP", 5000);

        System.out.println("TEST 1");
        result1.display();

        System.out.println("TEST 2");
        result2.display();

        System.out.println("TEST 3");
        result3.display();
    }
}