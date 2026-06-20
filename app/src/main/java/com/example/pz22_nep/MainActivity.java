package com.example.pz22_nep;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private GridView mGrid;
    private GridAdapter mAdapter;
    private TextView tvMoves, tvPairsFound;
    private Button btnRestart;
    private int movesCount = 0;
    private boolean isProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupGame();
        setupListeners();
    }

    private void initViews() {
        mGrid = findViewById(R.id.grid_field);
        tvMoves = findViewById(R.id.tv_moves);
        tvPairsFound = findViewById(R.id.tv_pairs_found);
        btnRestart = findViewById(R.id.btn_restart);
    }

    private void setupGame() {
        mAdapter = new GridAdapter(this, 6, 6);
        mGrid.setAdapter(mAdapter);
        updateStats();
    }

    private void setupListeners() {
        mGrid.setOnItemClickListener((parent, view, position, id) -> {
            if (isProcessing) return;
            if (mAdapter.isCellDeleted(position)) return;
            if (mAdapter.getOpenPositionsCount() >= 2) return;
            if (mAdapter.isCellOpen(position)) return;
            mAdapter.openCell(position);
            if (mAdapter.getOpenPositionsCount() == 2) {
                movesCount++;
                updateStats();
                isProcessing = true;
                new Handler().postDelayed(() -> {
                    boolean isMatch = mAdapter.checkAndProcessMatch();
                    if (isMatch) {
                        updateStats();
                        if (mAdapter.checkGameOver()) {
                            Toast.makeText(MainActivity.this, "Поздравляем! Вы выиграли за " + movesCount + " ходов!", Toast.LENGTH_LONG).show();
                        }
                    }
                    isProcessing = false;
                }, 500);
            }
        });

        btnRestart.setOnClickListener(v -> {
            mAdapter.restartGame();
            movesCount = 0;
            isProcessing = false;
            updateStats();
            Toast.makeText(MainActivity.this, "Новая игра начата!", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateStats() {
        tvMoves.setText("Ходы: " + movesCount);
        int foundPairs = mAdapter.getFoundPairsCount();
        tvPairsFound.setText("Пары: " + foundPairs + "/18");
    }
}