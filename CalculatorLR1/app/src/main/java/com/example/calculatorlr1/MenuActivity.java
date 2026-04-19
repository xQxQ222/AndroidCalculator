package com.example.calculatorlr1;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        setupMenuButtons();
    }

    private void setupMenuButtons() {
        findViewById(R.id.calculator_menu_button).setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, MainActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.graphs_menu_button).setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, GraphsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.exit_menu_button).setOnClickListener(v -> {
            finishAffinity();
            System.exit(0);
        });
    }
}
