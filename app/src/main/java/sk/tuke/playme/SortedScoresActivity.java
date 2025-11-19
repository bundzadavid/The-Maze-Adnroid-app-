package sk.tuke.playme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import java.util.List;

public class SortedScoresActivity extends AppCompatActivity {
    private ScoreAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sorted_scores);

        RecyclerView recyclerView = findViewById(R.id.sortedScoresRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "database-name").allowMainThreadQueries().build();
        List<Score> sortedScores = db.scoreDao().getScoresSortedByValue();
        adapter = new ScoreAdapter(sortedScores, true); // Zobraziť tlačidlo na vymazanie
        recyclerView.setAdapter(adapter);

        adapter.setOnDeleteClickListener(score -> {
            db.scoreDao().delete(score);
            sortedScores.remove(score);
            adapter.notifyDataSetChanged();
        });

        Button backButton = findViewById(R.id.backToGameButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(SortedScoresActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        Button backToGameButton = findViewById(R.id.backToGameButton);
        backToGameButton.setOnClickListener(v -> {
            Intent intent = new Intent(SortedScoresActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}