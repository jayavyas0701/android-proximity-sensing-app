package com.androidbook.sensors.list;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {

    private static final long MAX_CLAP_WINDOW_MS = 1200L;
    private static final long MIN_CLAP_GAP_MS = 350L;

    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private ToneGenerator toneGenerator;

    private TextView availabilityText;
    private TextView statusText;
    private TextView sensorValueText;
    private TextView clapCountText;
    private TextView eventText;

    private boolean wasNear;
    private long lastNearTimestamp;
    private long lastClapTimestamp;
    private int clapCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        availabilityText = findViewById(R.id.availability_text);
        statusText = findViewById(R.id.status_text);
        sensorValueText = findViewById(R.id.sensor_value_text);
        clapCountText = findViewById(R.id.clap_count_text);
        eventText = findViewById(R.id.event_text);

        Button resetButton = findViewById(R.id.reset_button);
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetClapCounter();
            }
        });

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        }
        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);

        if (proximitySensor == null) {
            availabilityText.setText(R.string.sensor_not_available);
            statusText.setText(R.string.status_not_supported);
            sensorValueText.setText(R.string.sensor_value_unavailable);
            eventText.setText(R.string.event_not_supported);
        } else {
            availabilityText.setText(
                    getString(
                            R.string.sensor_ready,
                            proximitySensor.getName(),
                            proximitySensor.getMaximumRange()
                    )
            );
            statusText.setText(R.string.status_waiting);
            sensorValueText.setText(
                    getString(
                            R.string.sensor_value_format,
                            proximitySensor.getMaximumRange(),
                            proximitySensor.getMaximumRange()
                    )
            );
            eventText.setText(R.string.event_waiting);
        }

        updateClapCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (toneGenerator != null) {
            toneGenerator.release();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) {
            return;
        }

        float distance = event.values[0];
        boolean isNear = distance < proximitySensor.getMaximumRange();
        long now = SystemClock.elapsedRealtime();

        sensorValueText.setText(
                getString(
                        R.string.sensor_value_format,
                        distance,
                        proximitySensor.getMaximumRange()
                )
        );
        statusText.setText(isNear ? R.string.status_hand_detected : R.string.status_hand_removed);

        if (isNear && !wasNear) {
            lastNearTimestamp = now;
            eventText.setText(R.string.event_cover_sensor);
        } else if (!isNear && wasNear) {
            long coverDuration = now - lastNearTimestamp;
            if (lastNearTimestamp > 0
                    && coverDuration <= MAX_CLAP_WINDOW_MS
                    && now - lastClapTimestamp >= MIN_CLAP_GAP_MS) {
                clapCount++;
                lastClapTimestamp = now;
                updateClapCount();
                eventText.setText(getString(R.string.event_clap_detected, clapCount));
                if (toneGenerator != null) {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 150);
                }
            } else {
                eventText.setText(getString(R.string.event_too_slow, coverDuration));
            }
        }

        wasNear = isNear;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No additional accuracy handling is needed for this app.
    }

    private void resetClapCounter() {
        clapCount = 0;
        wasNear = false;
        lastNearTimestamp = 0L;
        lastClapTimestamp = 0L;
        updateClapCount();
        statusText.setText(proximitySensor == null ? R.string.status_not_supported : R.string.status_waiting);
        eventText.setText(R.string.event_reset);
    }

    private void updateClapCount() {
        clapCountText.setText(
                String.format(Locale.US, getString(R.string.clap_count_format), clapCount)
        );
    }
}
