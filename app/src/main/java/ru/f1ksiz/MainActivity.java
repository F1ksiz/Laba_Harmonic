package ru.f1ksiz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button button;
    private EditText inputAmplitude;
    private EditText inputFrequency;
    private EditText inputPhase;
    private EditText inputSamplingFreq;
    private EditText inputNumPoints;
    private EditText inputTitle;
    private final String LOG_TAG = "MAIN_ACTIVITY";

    @Override
    protected void onCreate(Bundle saveInstanceState) {
    super.onCreate(saveInstanceState);
    setContentView(R.layout.activity_main);

    button = findViewById(R.id.buttonio);
    inputAmplitude = findViewById(R.id.input_amplitude);
    inputFrequency = findViewById(R.id.input_frequency);
    inputPhase = findViewById(R.id.input_phase);
    inputSamplingFreq = findViewById(R.id.input_sampling_freq);
    inputNumPoints = findViewById(R.id.input_num_points);
    inputTitle = findViewById(R.id.input_title);

    button.setOnClickListener(v -> {
        Log.d(LOG_TAG, "Button Clicked");

        startGraphActivity();
    });

    Log.d(LOG_TAG, "MainActivity onCreate");
    }

    private void startGraphActivity() {
        try {
            String title = inputTitle.getText().toString();

            float amplitude = Float.parseFloat(inputAmplitude.getText().toString());
            float frequency = Float.parseFloat(inputFrequency.getText().toString());
            float phase = Float.parseFloat(inputPhase.getText().toString());
            float samplingFrequency = Float.parseFloat(inputSamplingFreq.getText().toString());
            int numPoints = Integer.parseInt(inputNumPoints.getText().toString());

            if (samplingFrequency <= 2 * frequency) {
                Toast.makeText(this, "Ошибка: Fs должна быть > 2*f", Toast.LENGTH_LONG).show();
                return;
            }
            if (numPoints <= 0) {
                Toast.makeText(this, "Количество точек должно быть больше 0", Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(this, GraphActivity.class);

            intent.putExtra("TITLE_KEY", title);
            intent.putExtra("AMPLITUDE_KEY", amplitude);
            intent.putExtra("FREQUENCY_KEY", frequency);
            intent.putExtra("PHASE_KEY", phase);
            intent.putExtra("SAMPLING_FREQ_KEY", samplingFrequency);
            intent.putExtra("NUM_POINTS_KEY", numPoints);

            startActivity(intent);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Введите корректные данные", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onStart() {super.onStart();}

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(LOG_TAG, "MainActivity on Resume");
    }
    @Override
    protected void onPause() {
        super.onPause();
        Log.d(LOG_TAG, "MainActivity onPause");
    }
    @Override
    protected void onStop() {
        super.onStop();
        Log.d(LOG_TAG, "MainActivity onStop");
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(LOG_TAG, "MainActivity onDestroy");
    }
}
