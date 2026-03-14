package de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.List;

public class VoteManager implements Serializable {
    private ArrayList<VotingOption> options; // List of voting options
    private boolean isUnique;
    private boolean useSecondMethod;

    /**
     * Constructor to initialize the VoteManager with a list of voting options.
     * Checks the uniqueness of the vote.
     *
     * @param options the list of voting options
     * @param useSecondMethod flag to indicate which voting method to use
     */
    public VoteManager(ArrayList<VotingOption> options, boolean useSecondMethod) {
        this.options = options;
        this.useSecondMethod = useSecondMethod;
        this.isUnique = checkUniqueness(); // Check if the vote is unique
    }

    /**
     * Checks if all voting options have unique vote counts.
     *
     * @return true if all vote counts are unique, false otherwise
     */
    private boolean checkUniqueness() {
        ArrayList<Integer> voteCounts = new ArrayList<>();
        for (VotingOption option : options) {
            int voteCount = option.getVoteCount();
            if (voteCounts.contains(voteCount)) {
                return false; // Duplicate value found
            }
            voteCounts.add(voteCount);
        }
        return true; // All values are unique
    }

    /**
     * Returns whether the vote is unique.
     *
     * @return true if the vote is unique, false otherwise
     */
    public boolean isUnique() {
        return isUnique;
    }

    /**
     * Calculates the Borda points for each voting option.
     *
     * @return a map of option names to their Borda points
     */
    public Map<String, Integer> calculateBordaPoints() {
        Map<String, Integer> bordaPoints = new HashMap<>(); // initializes HashMap to store Borda points
        if (!useSecondMethod) {
            // Sort options by voteCount in ascending order
            List<VotingOption> sortedOptions = new ArrayList<>(options);
            Collections.sort(sortedOptions, (o1, o2) -> Integer.compare(o1.getVoteCount(), o2.getVoteCount()));

            int n = options.size();
            for (int i = 0; i < sortedOptions.size(); i++) {
                VotingOption option = sortedOptions.get(i);
                bordaPoints.put(option.getName(), n - i - 1);
            }
        } else {
            for (VotingOption option : options) {
                bordaPoints.put(option.getName(), option.getVoteCount());
            }
        }
        return bordaPoints;
    }
}
