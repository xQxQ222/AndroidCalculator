package com.example.calculatorlr1;

import android.os.Bundle;
import android.util.ArrayMap;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public class GraphsActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_FORMULA = "selected_formula";
    private static final String KEY_IS_BUILT = "is_built";

    private GraphView graphView;
    private Spinner formulaSpinner;
    private boolean isBuilt = false;
    private DbHelper dbHelper;

    private ArrayMap<String, DoubleUnaryOperator> formulas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        formulas = new ArrayMap<>();
        formulas.put("y=sin((5*cos(x))/2)", x -> Math.sin((5 * Math.cos(x)) / 2));
        formulas.put("y=sin(x)", Math::sin);
        formulas.put("y=cos(x)", Math::cos);

        setContentView(R.layout.activity_graphs);

        graphView = findViewById(R.id.graph_view);
        formulaSpinner = findViewById(R.id.formula_spinner);
        dbHelper = new DbHelper(this);

        initializeFormulasList();

        if (savedInstanceState != null) {
            isBuilt = savedInstanceState.getBoolean(KEY_IS_BUILT, false);
            int savedSelection = savedInstanceState.getInt(KEY_SELECTED_FORMULA, 0);
            formulaSpinner.setSelection(savedSelection);
            if (isBuilt) {
                applySelectedFormula();
            }
        }

        findViewById(R.id.build_button).setOnClickListener(v -> {
            isBuilt = true;
            applySelectedFormula();
        });

        findViewById(R.id.exit_button).setOnClickListener(v -> finish());
    }

    private void applySelectedFormula() {
        Object selected = formulaSpinner.getSelectedItem();
        if (selected != null) {
            String formulaKey = selected.toString();
            DoubleUnaryOperator formula = formulas.get(formulaKey);
            if (formula != null) {
                dbHelper.clearTable();
                for (double x = -10.0; x <= 10.0; x += 0.05) {
                    double y = formula.applyAsDouble(x);
                    dbHelper.insertPoint(x, y);
                }
                List<Point> extrema = dbHelper.getExtrema();
                graphView.setData(formula, extrema);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_IS_BUILT, isBuilt);
        outState.putInt(KEY_SELECTED_FORMULA, formulaSpinner.getSelectedItemPosition());
    }

    private void initializeFormulasList() {
        String[] formulaNames = formulas.keySet().toArray(new String[0]);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, formulaNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        formulaSpinner.setAdapter(adapter);
    }
}
