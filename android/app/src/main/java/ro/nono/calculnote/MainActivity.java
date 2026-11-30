package ro.nono.calculnote;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(34, 34, 34);
    private static final int PAGE = Color.rgb(243, 241, 234);
    private static final int CARD = Color.rgb(204, 204, 136);
    private static final int WHITE = Color.rgb(255, 254, 249);

    private EditText currentGradeInput;
    private EditText desiredAverageInput;
    private EditText additionalGradesInput;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(PAGE);
        getWindow().setNavigationBarColor(PAGE);
        setContentView(createContent());
    }

    private ScrollView createContent() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(PAGE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets systemBars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                );
                view.setPadding(dp(20), dp(24) + systemBars.top, dp(20), dp(28) + systemBars.bottom);
                return insets;
            });
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(content);

        TextView title = text("Calcul note", 30, INK, true);
        content.addView(title, matchWrap());

        TextView subtitle = text("Află ce note îți trebuie pentru media dorită.", 16, INK, false);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(6);
        subtitleParams.bottomMargin = dp(20);
        content.addView(subtitle, subtitleParams);

        LinearLayout inputCard = card();
        content.addView(inputCard, matchWrap());
        TextView inputHeading = text("Datele tale", 20, INK, true);
        inputCard.addView(inputHeading, matchWrap());

        currentGradeInput = addNumberField(inputCard, "Am nota:", "6", EditorInfo.IME_ACTION_NEXT);
        desiredAverageInput = addNumberField(inputCard, "Media dorită:", "9", EditorInfo.IME_ACTION_NEXT);
        additionalGradesInput = addNumberField(inputCard, "Nr. note suplimentare:", "2", EditorInfo.IME_ACTION_DONE);

        LinearLayout resultCard = card();
        LinearLayout.LayoutParams resultCardParams = matchWrap();
        resultCardParams.topMargin = dp(16);
        content.addView(resultCard, resultCardParams);

        TextView resultHeading = text("Rezultatul tău", 20, INK, true);
        resultCard.addView(resultHeading, matchWrap());
        resultText = text("", 17, INK, false);
        resultText.setLineSpacing(dp(5), 1f);
        LinearLayout.LayoutParams resultTextParams = matchWrap();
        resultTextParams.topMargin = dp(12);
        resultCard.addView(resultText, resultTextParams);

        TextView note = text("Se afișează notele întregi necesare pentru a atinge media dorită.", 14, INK, false);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(12);
        resultCard.addView(note, noteParams);

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateResult();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        currentGradeInput.addTextChangedListener(watcher);
        desiredAverageInput.addTextChangedListener(watcher);
        additionalGradesInput.addTextChangedListener(watcher);
        updateResult();
        return scroll;
    }

    private EditText addNumberField(LinearLayout parent, String label, String value, int imeOptions) {
        TextView labelView = text(label, 15, INK, true);
        LinearLayout.LayoutParams labelParams = matchWrap();
        labelParams.topMargin = dp(16);
        parent.addView(labelView, labelParams);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(value);
        input.setTextSize(17);
        input.setTextColor(INK);
        input.setPadding(dp(12), 0, dp(12), 0);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        input.setImeOptions(imeOptions);
        input.setBackground(outlinedBackground(WHITE, INK, 1, 6));
        LinearLayout.LayoutParams inputParams = matchWidth(dp(50));
        inputParams.topMargin = dp(6);
        parent.addView(input, inputParams);
        return input;
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(16), dp(16), dp(16));
        layout.setBackground(outlinedBackground(CARD, INK, 2, 8));
        return layout;
    }

    private void updateResult() {
        Integer current = readInteger(currentGradeInput);
        Integer target = readInteger(desiredAverageInput);
        Integer count = readInteger(additionalGradesInput);
        if (current == null || target == null || count == null) {
            resultText.setText("Completează toate cele trei câmpuri pentru a vedea rezultatul.");
            return;
        }
        if (current < 1 || current > 9 || target < 5 || target > 10 || count < 1 || count > 4) {
            resultText.setText("Folosește valori între 1 și 9 pentru notă, între 5 și 10 pentru media dorită și între 1 și 4 pentru numărul de note.");
            return;
        }

        GradeCalculator.Result result = GradeCalculator.calculate(current, target, count);
        if (result == null) {
            resultText.setText("Nu există soluții cu aceste date de intrare. Modifică cel puțin una dintre cele trei valori.");
            return;
        }

        StringBuilder grades = new StringBuilder();
        for (int i = 0; i < result.grades.size(); i++) {
            if (i > 0) {
                grades.append(" · ");
            }
            grades.append(result.grades.get(i));
        }
        String average = String.format(new Locale("ro", "RO"), "%.2f", result.average);
        resultText.setText("Total note: " + grades + "\nMedia: " + average);
    }

    private Integer readInteger(EditText input) {
        try {
            return Integer.valueOf(input.getText().toString().trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private GradientDrawable outlinedBackground(int fill, int stroke, int strokeWidthDp, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setStroke(dp(strokeWidthDp), stroke);
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private LinearLayout.LayoutParams matchWidth(int height) {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
