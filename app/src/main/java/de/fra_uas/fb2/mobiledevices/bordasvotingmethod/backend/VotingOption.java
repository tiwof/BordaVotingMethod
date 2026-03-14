package de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend;

import java.io.Serializable;

/**
 * Represents a voting option with a name and a vote count.
 */
public class VotingOption implements Serializable {
    private String name;
    private int voteCount;

    public VotingOption(String name) {
        this.name = name;
        this.voteCount = 0;
    }

    public String getName() {
        return name;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(int voteCount)
    {
        this.voteCount = voteCount;
    }
}
