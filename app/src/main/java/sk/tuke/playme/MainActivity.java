package sk.tuke.playme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView playerNameTextView;
    private Button showMyScoresButton;
    private Button logoutButton;
    private Button homeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializácia Firebase
        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        playerNameTextView = findViewById(R.id.playerNameTextView);
        playerNameTextView.setText("Hráč: " + currentUser.getEmail());

        Button restartButton = findViewById(R.id.restartButton);
        Button showScoresButton = findViewById(R.id.showScoresButton);
        showMyScoresButton = findViewById(R.id.showMyScoresButton);
        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);

        MazeView mazeView = findViewById(R.id.mazeView);
        TextView scoreTextView = findViewById(R.id.scoreTextView);

        mazeView.setScoreTextView(scoreTextView);
        mazeView.setRestartButton(restartButton);
        mazeView.setShowScoresButton(showScoresButton);
        mazeView.setShowMyScoresButton(showMyScoresButton);

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });
    }
}