package sk.tuke.playme;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class score_detail_activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.score_detail_activity);

        TextView scoreDetailTextView = findViewById(R.id.scoreDetailTextView);
        int scoreValue = getIntent().getIntExtra("score_value", 0);
        scoreDetailTextView.setText("Skóre: " + scoreValue);
    }
}