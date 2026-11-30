package com.example.project;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class AudioTrackFragment extends Fragment {
    private static final int WAV_HEADER = 44;
    private int type = 1;
    private volatile AudioTrack audioTrack = null;
    private int rate = 2;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.audiotrack_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button button = view.findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = requireContext().getApplicationContext();
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        playSound(context, type);
                    }
                });
            }
        });
        addMenu();
    }

    private void playSound(Context context, int type) {
       if (busy.compareAndSet(false, true)) {
         try {

             byte[] waveData = readWav(context, type);
             AudioTrack track = audioTrack;
             if (track == null || waveData.length <= WAV_HEADER) {
                 return;
             }
             track.play();
             track.write(waveData, WAV_HEADER, waveData.length - WAV_HEADER);
             track.stop();
         } catch (IllegalStateException e) {

         } finally {
             busy.set(false);
         }
       }
    }

    private byte[] readWav(Context context, int type) {
        try (InputStream in = (type == 1)
                ? context.getResources().openRawResource(R.raw.how_are_you)
                : context.getAssets().open("two.wav");
              ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void addMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@org.jspecify.annotations.NonNull Menu menu, @org.jspecify.annotations.NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu1, menu);
            }

            @Override
            public boolean onMenuItemSelected(@org.jspecify.annotations.NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.item1) {
                    type = 1;
                } else if (id == R.id.item2)
                    type = 2;
                else if (id == R.id.item3)
                    rate = 1;
                else if (id == R.id.item4)
                    rate = 2;
                else if (id == R.id.item5)
                    rate = 3;

                menuItem.setChecked(true);
                createTrack();
                return true;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void createTrack() {
        releaseTrack();
        int samplingRate = 0;
        if (rate == 1)
            samplingRate = 24000;
        else if (rate == 2)
            samplingRate = 32000;
        else
            samplingRate = 44100;
        int bufSize = AudioTrack.getMinBufferSize(samplingRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
        AudioFormat format = new AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(samplingRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build();
        audioTrack = new AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufSize)
                .build();
    }

    private void releaseTrack() {
        AudioTrack track = audioTrack;
        audioTrack = null;
        if (track != null) {
            try {
                track.pause();
                track.flush();
            } catch (IllegalStateException e) {

            }
            track.release();
        }
    }
}
