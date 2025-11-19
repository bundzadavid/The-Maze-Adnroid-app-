package sk.tuke.playme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class JokeActivity extends AppCompatActivity {
    private TextView jokeTextView;
    private Button nextJokeButton;
    private Button backToMenuButton;
    private JokeApi jokeApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_joke);

        jokeTextView = findViewById(R.id.jokeTextView);
        nextJokeButton = findViewById(R.id.nextJokeButton);
        backToMenuButton = findViewById(R.id.backToMenuButton);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://v2.jokeapi.dev/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        jokeApi = retrofit.create(JokeApi.class);

        nextJokeButton.setOnClickListener(v -> fetchJoke());
        backToMenuButton.setOnClickListener(v -> {
            Intent intent = new Intent(JokeActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        fetchJoke();
    }

    private void fetchJoke() {
        Call<JokeResponse> call = jokeApi.getJoke("twopart");
        call.enqueue(new Callback<JokeResponse>() {
            @Override
            public void onResponse(Call<JokeResponse> call, Response<JokeResponse> response) {
                if (response.isSuccessful()) {
                    JokeResponse jokeResponse = response.body();
                    jokeTextView.setText(jokeResponse.setup + "\n\n" + jokeResponse.delivery);
                } else {
                    jokeTextView.setText("Chyba pri načítaní vtipu");
                }
            }

            @Override
            public void onFailure(Call<JokeResponse> call, Throwable t) {
                jokeTextView.setText("Chyba: " + t.getMessage());
            }
        });
    }
}