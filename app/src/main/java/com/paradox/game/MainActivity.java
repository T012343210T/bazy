package com.paradox.game;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_main);

        gameView = findViewById(R.id.gameView);

        findViewById(R.id.btnUp).setOnClickListener(v -> gameView.tryMove(0, -1));
        findViewById(R.id.btnDown).setOnClickListener(v -> gameView.tryMove(0, 1));
        findViewById(R.id.btnLeft).setOnClickListener(v -> gameView.tryMove(-1, 0));
        findViewById(R.id.btnRight).setOnClickListener(v -> gameView.tryMove(1, 0));
        findViewById(R.id.btnRestart).setOnClickListener(v -> gameView.restartLevel());
        findViewById(R.id.btnNext).setOnClickListener(v -> gameView.nextLevel());
    }
}
