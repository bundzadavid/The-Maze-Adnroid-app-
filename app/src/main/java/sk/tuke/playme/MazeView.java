package sk.tuke.playme;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.room.Room;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class MazeView extends View {
    private Paint wallPaint;
    private Paint playerPaint;
    private Paint goalPaint;
    private float playerX, playerY;
    private float playerRadius = 20f;
    private boolean gameRunning = true;
    private int score = 0;
    private TextView scoreTextView;
    private Button restartButton;
    private Button showScoresButton;
    private Button showMyScoresButton;
    private float lastTouchX, lastTouchY;

    public MazeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        wallPaint = new Paint();
        wallPaint.setColor(Color.BLACK);
        wallPaint.setStyle(Paint.Style.STROKE);
        wallPaint.setStrokeWidth(10f);

        playerPaint = new Paint();
        playerPaint.setColor(Color.RED);

        goalPaint = new Paint();
        goalPaint.setColor(Color.GREEN);

        // Nastavenie počiatočnej pozície hráča vo vnútri bludiska
        playerX = 150f;
        playerY = 150f;
    }

    public void setScoreTextView(TextView scoreTextView) {
        this.scoreTextView = scoreTextView;
        updateScoreTextView();
    }

    public void setRestartButton(Button restartButton) {
        this.restartButton = restartButton;
        this.restartButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                resetGame();
            }
        });
    }

    public void setShowScoresButton(Button showScoresButton) {
        this.showScoresButton = showScoresButton;
        this.showScoresButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = getContext();
                Intent intent = new Intent(context, SortedScoresActivity.class);
                context.startActivity(intent);
            }
        });
    }

    public void setShowMyScoresButton(Button showMyScoresButton) {
        this.showMyScoresButton = showMyScoresButton;
        this.showMyScoresButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = getContext();
                Intent intent = new Intent(context, MyScoresActivity.class);
                context.startActivity(intent);
            }
        });
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // Kreslenie bludiska
        canvas.drawLine(100, 100, 900, 100, wallPaint);
        canvas.drawLine(900, 100, 900, 900, wallPaint);
        canvas.drawLine(900, 900, 100, 900, wallPaint);
        canvas.drawLine(100, 900, 100, 100, wallPaint);

        // Vnútorné steny bludiska
        canvas.drawLine(200, 100, 200, 800, wallPaint);
        canvas.drawLine(200, 800, 800, 800, wallPaint);
        canvas.drawLine(800, 800, 800, 200, wallPaint);
        canvas.drawLine(800, 200, 300, 200, wallPaint);
        canvas.drawLine(300, 200, 300, 700, wallPaint);
        canvas.drawLine(300, 700, 700, 700, wallPaint);
        canvas.drawLine(700, 700, 700, 300, wallPaint);
        canvas.drawLine(700, 300, 400, 300, wallPaint);
        canvas.drawLine(400, 300, 400, 600, wallPaint);
        canvas.drawLine(400, 600, 600, 600, wallPaint);
        canvas.drawLine(600, 600, 600, 400, wallPaint);
        canvas.drawLine(600, 400, 500, 400, wallPaint);
        canvas.drawLine(500, 400, 500, 500, wallPaint);

        // Kreslenie cieľa na nových súradniciach
        canvas.drawRect(503, 403, 597, 503, goalPaint);

        // Kreslenie hráča
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!gameRunning) return false;

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = x;
                lastTouchY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = x - lastTouchX;
                float dy = y - lastTouchY;
                float newPlayerX = playerX + dx;
                float newPlayerY = playerY + dy;
                if (!isCollidingWithWall(newPlayerX, newPlayerY)) {
                    playerX = newPlayerX;
                    playerY = newPlayerY;
                    lastTouchX = x;
                    lastTouchY = y;
                    score++;
                    updateScoreTextView();
                    invalidate();
                    if (isGoalReached(newPlayerX, newPlayerY)) {
                        gameRunning = false;
                        if (scoreTextView != null) {
                            scoreTextView.setText("Vyhral si! Skóre: " + score);
                        }
                        if (restartButton != null) {
                            restartButton.setVisibility(VISIBLE);
                        }
                        if (showScoresButton != null) {
                            showScoresButton.setVisibility(VISIBLE);
                        }
                        if (showMyScoresButton != null) {
                            showMyScoresButton.setVisibility(VISIBLE);
                        }
                        saveScore(score); // Uloženie skóre do databázy
                    }
                } else {
                    gameRunning = false;
                    if (scoreTextView != null) {
                        scoreTextView.setText("Skóre: " + score);
                    }
                    if (restartButton != null) {
                        restartButton.setVisibility(VISIBLE);
                    }
                    if (showScoresButton != null) {
                        showScoresButton.setVisibility(VISIBLE);
                    }
                    if (showMyScoresButton != null) {
                        showMyScoresButton.setVisibility(VISIBLE);
                    }
                    saveScore(score); // Uloženie skóre do databázy aj pri kolízii so stenou
                }
                break;
        }
        return true;
    }

    private boolean isCollidingWithWall(float x, float y) {
        // Pridajte logiku na detekciu kolízií so stenami
        if (x - playerRadius < 100 || x + playerRadius > 900 || y - playerRadius < 100 || y + playerRadius > 900) {
            return true;
        }
        // Vnútorné steny
        if ((x > 190 && x < 210 && y > 100 && y < 800) ||
                (x > 190 && x < 810 && y > 790 && y < 810) ||
                (x > 790 && x < 810 && y > 200 && y < 800) ||
                (x > 290 && x < 810 && y > 190 && y < 210) ||
                (x > 290 && x < 310 && y > 200 && y < 700) ||
                (x > 290 && x < 710 && y > 690 && y < 710) ||
                (x > 690 && x < 710 && y > 300 && y < 700) ||
                (x > 390 && x < 710 && y > 290 && y < 310) ||
                (x > 390 && x < 410 && y > 300 && y < 600) ||
                (x > 590 && x < 610 && y > 590 && y < 610) ||
                (x > 590 && x < 610 && y > 400 && y < 600) ||
                (x > 490 && x < 510 && y > 390 && y < 410) ||
                (x > 490 && x < 510 && y > 400 && y < 500)) {
            return true;
        }
        return false;
    }

    private boolean isGoalReached(float x, float y) {
        return (x > 503 && x < 597 && y > 403 && y < 503);
    }

    private void updateScoreTextView() {
        if (scoreTextView != null) {
            scoreTextView.setText("Skóre: " + score);
        }
    }

    private void resetGame() {
        playerX = 150f;
        playerY = 150f;
        score = 0;
        gameRunning = true;
        if (restartButton != null) {
            restartButton.setVisibility(GONE);
        }
        if (showScoresButton != null) {
            showScoresButton.setVisibility(GONE);
        }
        if (showMyScoresButton != null) {
            showMyScoresButton.setVisibility(GONE);
        }
        updateScoreTextView();
        invalidate();
    }

    private void saveScore(int scoreValue) {
        AppDatabase db = Room.databaseBuilder(getContext(), AppDatabase.class, "database-name").allowMainThreadQueries().build();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String email = currentUser != null ? currentUser.getEmail() : "unknown";
        Score newScore = new Score(email, scoreValue);
        db.scoreDao().insert(newScore);

        // Uloženie skóre do Firestore
        Map<String, Object> score = new HashMap<>();
        score.put("email", email);
        score.put("value", scoreValue);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("scores")
                .add(score)
                .addOnSuccessListener(documentReference -> Log.d("Firestore", "DocumentSnapshot added with ID: " + documentReference.getId()))
                .addOnFailureListener(e -> Log.w("Firestore", "Error adding document", e));
    }
}