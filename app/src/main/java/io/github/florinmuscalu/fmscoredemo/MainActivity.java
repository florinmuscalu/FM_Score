package io.github.florinmuscalu.fmscoredemo;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import java.util.function.IntConsumer;

import io.github.florinmuscalu.fmscore.FM_Score;
import io.github.florinmuscalu.fmscore.FM_ScorePlayer;

public class MainActivity extends AppCompatActivity {
    private static final int MIN_TEMPO = 40;
    /** General MIDI program per entry of R.array.instruments; -1 is the sampled piano. */
    private static final int[] INSTRUMENTS = {-1, 40, 73, 24, 56, 19, 48};
    private static final int SCORE_FUR_ELISE = 0;
    private static final int FUR_ELISE_TEMPO = 120;
    private static final int EXAMPLE_TEMPO = 80;

    private FM_Score score;
    private FM_ScorePlayer player;
    private Button playButton;
    private SeekBar tempoBar;
    private TextView tempoLabel;
    private View loading;
    private TextView loadingLabel;

    /** Follows the player, which loads its sounds and finishes playing on its own threads. */
    private final Runnable updateControls = new Runnable() {
        @Override
        public void run() {
            boolean samplesReady = player.AssetsLoaded() == 100;
            boolean instrumentReady = player.getInstrumentProgram() < 0 || player.isSoundFontReady();
            if (!samplesReady) loadingLabel.setText(getString(R.string.loading_samples, player.AssetsLoaded()));
            else if (!instrumentReady) loadingLabel.setText(R.string.loading_instruments);
            loading.setVisibility(samplesReady && instrumentReady ? View.GONE : View.VISIBLE);
            playButton.setEnabled(samplesReady && instrumentReady);
            playButton.setText(player.isPlaying() ? R.string.stop : R.string.play);
            playButton.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        score = findViewById(R.id.score);
        score.setMultiRow(true);
        score.setTrimLastRow(true);
        score.setShowBrace(true);
        score.setStartBar(true);
        score.setEndBar(true);
        score.setAllowZoomPan(true);
        score.setAllowZoomControls(true);
        score.setCenterVertical(false);
        playButton = findViewById(R.id.play);
        tempoBar = findViewById(R.id.tempo);
        tempoLabel = findViewById(R.id.tempo_label);
        loading = findViewById(R.id.loading);
        loadingLabel = findViewById(R.id.loading_label);

        player = FM_ScorePlayer.getInstance(getApplicationContext());
        player.setShowProgress(true);
        player.preloadSoundFont();

        setUpTempo();
        setUpScorePicker();
        setUpInstrumentPicker();
        playButton.setOnClickListener(v -> togglePlayback());
    }

    private void setUpScorePicker() {
        Spinner picker = findViewById(R.id.score_picker);
        picker.setOnItemSelectedListener(new ItemSelected(position -> {
            player.StopPlaying();
            if (position == SCORE_FUR_ELISE) {
                score.LoadFromJson(readJson("furelise.json"));
                setTempo(FUR_ELISE_TEMPO);
            } else {
                ScaleExample.build(score);
                setTempo(EXAMPLE_TEMPO);
            }
            loadIntoPlayer();
        }));
    }

    private void setUpInstrumentPicker() {
        Spinner picker = findViewById(R.id.instrument_picker);
        picker.setOnItemSelectedListener(new ItemSelected(position -> player.setInstrument(INSTRUMENTS[position])));
    }

    private void setUpTempo() {
        showTempo();
        tempoBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                showTempo();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                // The tempo is fixed when a score is loaded, so load it again.
                loadIntoPlayer();
            }
        });
    }

    private int tempo() {
        return MIN_TEMPO + tempoBar.getProgress();
    }

    private void setTempo(int tempo) {
        tempoBar.setProgress(tempo - MIN_TEMPO);
    }

    private void showTempo() {
        tempoLabel.setText(getString(R.string.tempo, tempo()));
    }

    /** Must run after every change to the score or the tempo. It also stops any playback. */
    private void loadIntoPlayer() {
        player.LoadFromScore(score, tempo());
    }

    private void togglePlayback() {
        if (player.isPlaying()) player.StopPlaying();
        else player.Play();
    }

    private JSONObject readJson(String asset) {
        try (InputStream in = getAssets().open(asset)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int read = in.read(buffer); read != -1; read = in.read(buffer)) bytes.write(buffer, 0, read);
            return new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        } catch (IOException | JSONException e) {
            throw new IllegalStateException("Cannot read the bundled score " + asset, e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        player.resumeLiveInstrument();
        playButton.post(updateControls);
    }

    @Override
    protected void onPause() {
        playButton.removeCallbacks(updateControls);
        if (player.isPlaying()) player.StopPlaying();
        player.pauseLiveInstrument();
        super.onPause();
    }

    private static final class ItemSelected implements AdapterView.OnItemSelectedListener {
        private final IntConsumer action;

        ItemSelected(IntConsumer action) {
            this.action = action;
        }

        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            action.accept(position);
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {
        }
    }
}
