package com.example.radioapp2;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private Button btnPlay;
    private boolean isPlaying = false;

    private final String streamUrl = "https://playerservices.streamtheworld.com/api/livestream-redirect/ROCKANDPOP.mp3"; // URL za radio stream

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlay = findViewById(R.id.btnPlay);

        // Inicijalizacija MediaPlayer-a
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);  // Podesi tip audio stream-a na muziku

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPlaying) {
                    playRadio();  // Pokreni radio
                } else {
                    stopRadio();  // Zaustavi radio a
                }
            }
        });
    }

    private void playRadio() {
        try {
            mediaPlayer.reset(); // Resetovanje pre nego što postavimo novi stream
            mediaPlayer.setDataSource(streamUrl); // Postavi URL za stream

            // Podesi maksimalnu jačinu zvuka
            mediaPlayer.setVolume(1.0f, 1.0f); // 1.0f je maksimalna jačina (leva i desna ruka)

            mediaPlayer.prepareAsync();  // Asinhrono pripremanje za puštanje

            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    mp.start();  // Počni sa puštanjem
                    isPlaying = true;
                    Toast.makeText(MainActivity.this, "Reprodukcija pokrenuta", Toast.LENGTH_SHORT).show();
                }
            });

            // Dodavanje OnErrorListener za greške u streamu
            mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    Log.e("RadioApp", "Greška pri puštanju: " + what + ", " + extra);
                    Toast.makeText(MainActivity.this, "Greška pri puštanju radija", Toast.LENGTH_SHORT).show();
                    return true;
                }
            });

        } catch (IOException e) {
            Toast.makeText(MainActivity.this, "Greška pri povezivanju sa radijom", Toast.LENGTH_SHORT).show();
            Log.e("RadioApp", "IOException: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            Toast.makeText(MainActivity.this, "Greška u URL-u", Toast.LENGTH_SHORT).show();
            Log.e("RadioApp", "IllegalArgumentException: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            Toast.makeText(MainActivity.this, "Neočekivana greška", Toast.LENGTH_SHORT).show();
            Log.e("RadioApp", "Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void stopRadio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();  // Zaustavi 
            isPlaying = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();  // Ako je pušteno, zaustavi
            }
            mediaPlayer.release();  // Oslobodi resurse
            mediaPlayer = null;
        }
    }
}
