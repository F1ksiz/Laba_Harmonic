package ru.f1ksiz;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.*;
import org.apache.commons.math3.complex.Complex;
import org.apache.commons.math3.transform.DftNormalization;
import org.apache.commons.math3.transform.FastFourierTransformer;
import org.apache.commons.math3.transform.TransformType;

import java.util.ArrayList;


public class GraphActivity extends AppCompatActivity {
    private LineChart chartSignal;
    private BarChart chartSpectrum;
    private String chartTitle = "Garmonic signal";
    private float amplitude;
    private float frequency;
    private float phase;
    private float samplingFrequency;
    private int numPoints;
    private final String LOG_TAG = "GRAPH_ACTIVITY";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.graph_activity);
        chartSignal = findViewById(R.id.chart_signal);
        chartSpectrum = findViewById(R.id.chart_spectrum);

        Log.d(LOG_TAG, "GraphActivity onCreate");

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            chartTitle = extras.getString("TITLE_KEY");
            amplitude = extras.getFloat("AMPLITUDE_KEY");
            frequency = extras.getFloat("FREQUENCY_KEY");
            phase = extras.getFloat("PHASE_KEY");
            samplingFrequency = extras.getFloat("SAMPLING_FREQ_KEY");
            numPoints = extras.getInt("NUM_POINTS_KEY", 0);
        }

        if (numPoints <= 1) {
            Log.e(LOG_TAG, "Ошибка: Количество точек не получано или равно" + numPoints);
            return;
        }

        generateAndPlotGraphs();
    }

    private void generateAndPlotGraphs() {
        double[] time = new double[numPoints];
        double[] signal = new double[numPoints];
        double deltaT = 1.0 / samplingFrequency;

        for (int i = 0; i < numPoints; i++) {
            time[i] = i * deltaT;
            signal[i] = amplitude * Math.sin(2 * Math.PI * frequency * time[i] + phase);
        }

        double[] frequencyAxis;
        double[] magnitudeSpectrum;

        try {
            double[][] spectrumData = calculateSpectrum(signal, samplingFrequency, numPoints);
            frequencyAxis = spectrumData[0];
            magnitudeSpectrum = spectrumData[1];

            plotSignal(time, signal);
            plotSpectrum(frequencyAxis, magnitudeSpectrum);
        } catch (Exception e) {
            Log.e(LOG_TAG, "Ошибка при расчете ПФ: " + e.getMessage());
        }
    }

    private  double[][] calculateSpectrum(double[] signal, double fs, int N) throws Exception {

        Complex[] complexSignal = new Complex[N];
        for (int i = 0; i < N; i++) {
            complexSignal[i] = new Complex(signal[i], 0.0);
        }
        FastFourierTransformer transformer = new FastFourierTransformer(DftNormalization.UNITARY);

        Complex[] fourierResult = transformer.transform(complexSignal, TransformType.FORWARD);

        int halfN = N/2;
        double[] magnitudeSpectrum = new double[halfN];
        double[] frequencyAxis = new double[halfN];

        for (int k = 0; k < halfN; k++) {
            frequencyAxis[k] = k * (fs / N);
            magnitudeSpectrum[k] = fourierResult[k].abs() * 2.0 / N;
        }
        return new double[][] {frequencyAxis, magnitudeSpectrum};
    }

    private void plotSignal(double[] xData, double[] yData) {
        ArrayList<Entry> entries = new ArrayList<>();
        for (int i = 0; i < yData.length; i++) {
            entries.add(new Entry((float) xData[i], (float) yData[i]));
        }

        if (entries.isEmpty()) {
            Log.e(LOG_TAG, "Массив entries пуст. Проверьте numPoints.");
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Временная область сигнала");
        dataSet.setDrawCircles(false);
        dataSet.setLineWidth(1.5f);

        chartSignal.setData(new LineData(dataSet));

        Description description = new Description();
        description.setText("t, [c]");
        chartSignal.setDescription(description);

        chartSignal.invalidate();
    }

    private void plotSpectrum(double[] xData, double[] yData) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < xData.length; i++) {
            entries.add(new BarEntry((float) xData[i], (float) yData[i]));
        }
        BarDataSet dataSet = new BarDataSet(entries, "Частотная область спектра");

        BarData barData = new BarData(dataSet);
        barData.setBarWidth((float) (xData[1] - xData[0] * 0.9f));

        chartSpectrum.setData(barData);

        Description description =new Description();
        description.setText("f, [Гц]");
        chartSpectrum.setDescription(description);

        chartSpectrum.setFitBars(true);
        chartSpectrum.invalidate();
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
    }
}
