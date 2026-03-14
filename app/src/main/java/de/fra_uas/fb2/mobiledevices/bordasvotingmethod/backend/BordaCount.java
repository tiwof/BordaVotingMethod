package de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class BordaCount {
    private Map<String, Integer> bordaScores; // Map to store Borda scores for each option

    // Constructor to initialize the Borda scores map
    public BordaCount() {
        bordaScores = new HashMap<>();
    }

    /**
     * Adds a vote to the Borda count.
     * Only adds the vote if the vote is unique.
     *
     * @param voteManager the VoteManager object containing the vote
     */
    public void addVote(VoteManager voteManager) {
        if (!voteManager.isUnique()) return; // Check if the vote is unique

        // Calculate Borda points from the vote
        Map<String, Integer> voteResult = voteManager.calculateBordaPoints();
        for (Map.Entry<String, Integer> entry : voteResult.entrySet()) {
            // Add the Borda points to the overall scores
            bordaScores.put(entry.getKey(), bordaScores.getOrDefault(entry.getKey(), 0) + entry.getValue());
        }
    }

    // Resets the Borda scores
    public void reset() {
        bordaScores.clear();
    }

    /**
     * Gets the formatted results as a string.
     * The option with the highest score is highlighted.
     *
     * @return the formatted results string
     */
    public String getFormattedResults() {
        // Sort the options by their scores in descending order
        ArrayList<Map.Entry<String, Integer>> sortedOptions = new ArrayList<>(bordaScores.entrySet());
        sortedOptions.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));

        StringBuilder resultsText = new StringBuilder();
        int highestScore = Integer.MIN_VALUE;
        String bestOption = "";

        // Find the option with the highest score
        for (Map.Entry<String, Integer> entry : sortedOptions) {
            if (entry.getValue() > highestScore) {
                highestScore = entry.getValue();
                bestOption = entry.getKey();
            }
        }

        // Append the formatted results to the StringBuilder
        for (Map.Entry<String, Integer> entry : sortedOptions) {
            if (entry.getKey().equals(bestOption)) {
                resultsText.append("*** ").append(entry.getKey()).append(" -> ").append(entry.getValue()).append(" points ***\n");
            } else {
                resultsText.append(entry.getKey()).append(" -> ").append(entry.getValue()).append(" points\n");
            }
        }

        return resultsText.toString();
    }
}
