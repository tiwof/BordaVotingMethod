package de.fra_uas.fb2.mobiledevices.bordasvotingmethod.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.R;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend.BordaCount;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend.VoteManager;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int VOTE_REQUEST_CODE = 1; // Request code for starting AddVoteActivity
    private TextView votesCount;
    private int numberOfVotes = 0; // Counter for the number of votes
    private EditText optionsCountInput;
    private EditText votingOptionsInput;
    private Button startOverButton;
    private Switch showResultsSwitch;
    private Switch votingModeSwitch;
    private TextView resultsTextView;
    private BordaCount bordaCount; // BordaCount object to handle the vote counting
    private boolean votesCast = false; // Flag to check if votes have been cast

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize the BordaCount object
        bordaCount = new BordaCount();
        votesCount = findViewById(R.id.votesCount);
        optionsCountInput = findViewById(R.id.optionsCountInput);
        votingOptionsInput = findViewById(R.id.votingOptionsInput);
        startOverButton = findViewById(R.id.startOverButton);
        showResultsSwitch = findViewById(R.id.showResultsSwitch);
        votingModeSwitch = findViewById(R.id.votingModeSwitch);
        resultsTextView = findViewById(R.id.resultsTextView);

        // Set the default number of options to 3
        optionsCountInput.setText("3");

        // Set the click listener for the Add Vote button
        Button addVoteButton = findViewById(R.id.addVoteButton);
        addVoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int optionsCount = getOptionsCount();
                ArrayList<String> options = getOptions(optionsCount);
                boolean useSecondMethod = votingModeSwitch.isChecked();
                Intent intent = new Intent(MainActivity.this, AddVoteActivity.class);
                // Pass the options and voting method to the new activity
                intent.putStringArrayListExtra("options", options);
                intent.putExtra("useSecondMethod", useSecondMethod);
                // Start the AddVoteActivity and expect a result back
                startActivityForResult(intent, VOTE_REQUEST_CODE);
            }
        });

        // Set the click listener for the Start Over button
        startOverButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset the votes and show a toast message
                resetVotes();
                Toast.makeText(MainActivity.this, "Starting anew!", Toast.LENGTH_SHORT).show();
            }
        });

        // Set the listener for the Show Results switch
        showResultsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                displayLatestResults();
            } else {
                resultsTextView.setText("");
            }
        });

        // Add TextWatcher to optionsCountInput to handle changes in the number of options
        optionsCountInput.addTextChangedListener(new ResetVotesTextWatcher());

        // Add TextWatcher to votingOptionsInput to handle changes in the names of the options
        votingOptionsInput.addTextChangedListener(new ResetVotesTextWatcher());
    }

    // Get the number of options from the input field
    private int getOptionsCount() {
        String input = optionsCountInput.getText().toString();
        int count = 3; // Default value

        if (!input.isEmpty()) {
            try {
                count = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                // Invalid input, retain default value
            }
        }

        // Ensure count is within the range [2, 10], default to 3 if out of bounds
        return Math.max(2, Math.min(count, 10));
    }

    // Get the list of options based on the count
    private ArrayList<String> getOptions(int optionsCount) {
        String[] optionsArray = votingOptionsInput.getText().toString().split(",");
        ArrayList<String> options = new ArrayList<>();

        for (String option : optionsArray) {
            option = option.trim(); // Remove leading and trailing spaces
            if (!option.isEmpty()) {
                options.add(option);
            }
        }

        // Fill up with "Option x" if less than optionsCount
        for (int i = options.size(); i < optionsCount; i++) {
            options.add("Option " + (i + 1));
        }

        // Trim to optionsCount if more
        if (options.size() > optionsCount) {
            options = new ArrayList<>(options.subList(0, optionsCount));
        }

        return options;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOTE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            // Get the vote result from the returned intent
            VoteManager voteManager = (VoteManager) data.getSerializableExtra("voteResult");
            if (voteManager != null) {
                numberOfVotes++;
                votesCount.setText(String.valueOf(numberOfVotes));
                bordaCount.addVote(voteManager);
                // Display the latest results if the switch is checked
                if (showResultsSwitch.isChecked()) {
                    displayLatestResults();
                }
                // Set the flag to indicate votes have been cast
                votesCast = true;
            }
        } else if (resultCode == RESULT_CANCELED) {
            Toast.makeText(this, "Vote has been canceled!", Toast.LENGTH_SHORT).show();
        }
    }

    // Display the latest results in the resultsTextView
    private void displayLatestResults() {
        resultsTextView.setText(bordaCount.getFormattedResults());
    }

    // Reset the votes and update the UI
    private void resetVotes() {
        numberOfVotes = 0;
        votesCount.setText(String.valueOf(numberOfVotes));
        bordaCount.reset();
        resultsTextView.setText("");
        showResultsSwitch.setChecked(false);
    }

    // TextWatcher to reset votes when the input fields change
    private class ResetVotesTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (votesCast) {
                // Reset votes and show a toast message
                resetVotes();
                Toast.makeText(MainActivity.this, "Votes reset due to changes!", Toast.LENGTH_SHORT).show();
                // Reset the flag
                votesCast = false;
            }
        }
    }
}
