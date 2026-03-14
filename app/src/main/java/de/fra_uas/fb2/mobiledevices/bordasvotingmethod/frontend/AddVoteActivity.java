package de.fra_uas.fb2.mobiledevices.bordasvotingmethod.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.R;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend.VoteManager;
import de.fra_uas.fb2.mobiledevices.bordasvotingmethod.backend.VotingOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AddVoteActivity extends AppCompatActivity {

    private LinearLayout voteOptionsContainer;
    private TextView bordaVoteResult;
    private ArrayList<VotingOption> options;
    private ArrayList<SeekBar> seekBars;
    private Button confirmVoteButton;
    private boolean useSecondMethod;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vote);

        // Initialize UI components
        voteOptionsContainer = findViewById(R.id.voteOptionsContainer);
        confirmVoteButton = findViewById(R.id.confirmVoteButton);
        Button cancelVoteButton = findViewById(R.id.cancelVoteButton);
        bordaVoteResult = findViewById(R.id.bordaVoteResult);

        // Get the list of options and voting mode from the Intent
        ArrayList<String> optionNames = getIntent().getStringArrayListExtra("options");
        useSecondMethod = getIntent().getBooleanExtra("useSecondMethod", false);

        options = new ArrayList<>();
        seekBars = new ArrayList<>();

        if (optionNames != null) {
            for (String optionName : optionNames) {
                VotingOption option = new VotingOption(optionName);
                options.add(option);
                addOptionView(option);
            }
        } else {
            Log.e("AddVoteActivity", "No options provided in the Intent");
        }

        // Set the onClickListener for the confirm button
        confirmVoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isVoteUnique()) {
                    VoteManager voteManager = new VoteManager(options, useSecondMethod);
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("voteResult", voteManager);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else {
                    Toast.makeText(AddVoteActivity.this, "Vote is not unique!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Set the onClickListener for the cancel button
        cancelVoteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void addOptionView(VotingOption option) {
        // Create a container for the option
        LinearLayout optionLayout = new LinearLayout(this);
        optionLayout.setOrientation(LinearLayout.VERTICAL);
        optionLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Create the TextView for the option name
        TextView optionName = new TextView(this);
        optionName.setText(option.getName());
        optionName.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Create the SeekBar for the option
        SeekBar seekBar = new SeekBar(this);
        seekBar.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        if (useSecondMethod) {
            seekBar.setMax(100);
        } else {
            seekBar.setMax(10);
        }
        seekBar.setProgress(0);
        seekBars.add(seekBar);

        optionLayout.addView(optionName);
        optionLayout.addView(seekBar);

        voteOptionsContainer.addView(optionLayout);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                option.setVoteCount(progress);
                updateBordaVoteResult();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void updateBordaVoteResult() {
        Map<String, Integer> optionScores = new HashMap<>();
        for (VotingOption option : options) {
            optionScores.put(option.getName(), option.getVoteCount());
        }

        ArrayList<Map.Entry<String, Integer>> sortedOptions =
                new ArrayList<>(optionScores.entrySet());
        Collections.sort(sortedOptions, (entry1, entry2) ->
                entry2.getValue().compareTo(entry1.getValue()));

        Set<Integer> uniqueScores = new HashSet<>();
        Set<Integer> duplicateScores = new HashSet<>();
        for (Map.Entry<String, Integer> entry : sortedOptions) {
            if (!uniqueScores.add(entry.getValue())) {
                duplicateScores.add(entry.getValue());
            }
        }

        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, Integer> entry : sortedOptions) {
            result.append(entry.getKey()).append(" -> ");
            if (duplicateScores.contains(entry.getValue())) {
                result.append("<not unique>");
            } else {
                result.append(entry.getValue()).append(" points");
            }
            result.append("\n");
        }
        bordaVoteResult.setText(result.toString());
    }

    private boolean isVoteUnique() {
        Set<Integer> values = new HashSet<>();
        for (SeekBar seekBar : seekBars) {
            int value = seekBar.getProgress();
            if (!values.add(value)) {
                return false;
            }
        }
        return true;
    }
}
