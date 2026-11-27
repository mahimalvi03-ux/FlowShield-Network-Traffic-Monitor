public class TrafficAnalyzer {

    public static class AnalysisResult {
        int riskScore;
        String riskLevel;
        String reason;
        String recommendation;

        AnalysisResult(int riskScore, String riskLevel,
                      String reason, String recommendation) {
            this.riskScore = riskScore;
            this.riskLevel = riskLevel;
            this.reason = reason;
            this.recommendation = recommendation;
        }

        public void display() {
            System.out.println("Risk Score: " + riskScore + "/100");
            System.out.println("Risk Level: " + riskLevel);
            System.out.println("Reason: " + reason);
            System.out.println("Recommendation: " + recommendation);
            System.out.println("--------------------------------");
        }
    }

    public static AnalysisResult analyzeTraffic(
            String protocol, int packetSize) {

        int score = 0;
        String reason = "No unusual pattern detected.";
        String recommendation = "Continue monitoring traffic.";

        if (packetSize > 4000) {
            score += 70;
            reason = "Unusually large packet size detected.";
            recommendation =
                "Investigate the traffic record and verify its source.";
        }
        else if (packetSize > 1500) {
            score += 35;
            reason = "Packet size exceeds the demo threshold.";
            recommendation =
                "Review the traffic and compare it with normal activity.";
        }

        if (protocol.equalsIgnoreCase("UDP")
                && packetSize > 1500) {
            score += 20;
            reason += " UDP traffic with a large packet size.";
        }

        if (score > 100) {
            score = 100;
        }

        String level;

        if (score >= 70) {
            level = "High";
        }
        else if (score >= 30) {
            level = "Medium";
        }
        else {
            level = "Low";
        }

        return new AnalysisResult(score, level,
                reason, recommendation);
    }
}