package sk.tuke.playme;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class MyScoresActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ScoreAdapter adapter;
    private List<Score> myScores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_scores);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        RecyclerView recyclerView = findViewById(R.id.myScoresRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        myScores = new ArrayList<>();
        adapter = new ScoreAdapter(myScores, false); // Skryť tlačidlo na vymazanie
        recyclerView.setAdapter(adapter);

        if (currentUser != null) {
            Log.d("MyScoresActivity", "Current user email: " + currentUser.getEmail());
            db.collection("scores")
                    .whereEqualTo("email", currentUser.getEmail())
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                String email = document.getString("email");
                                int value = document.getLong("value").intValue();
                                Log.d("MyScoresActivity", "Document data: " + document.getData());
                                myScores.add(new Score(email, value));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Log.w("MyScoresActivity", "Error getting documents.", task.getException());
                        }
                    });
        } else {
            Log.w("MyScoresActivity", "Current user is null");
        }

        Button backToGameButton = findViewById(R.id.backToGameButton);
        backToGameButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyScoresActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}