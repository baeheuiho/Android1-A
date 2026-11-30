package com.example.project;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Environment;

import java.io.IOException;

public class MediaPlayerManager {

    private MediaPlayer player;
    private int RAW = 1;
    private int ASSET = 2;
    private int FILE = 3;
    private int NETWORK = 4;
    private String SITE = "http://192.168.88.1:8080/Audio/davichi.mp3";

    public int getDuration() {
        int result = 0;
        if (player != null) {
            result = player.getDuration();
        }
        return result;
    }

    public boolean isPlaying() {
        return player != null && player.isPlaying();
    }

    public int getCurrentPosition() {
        int result = 0;
        if (player != null) {
            result = player.getCurrentPosition();
        }
        return result;
    }

    public void pause() {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    public void play() {
        if (player != null && !player.isPlaying()) {
            player.start();
        }
    }

    public void seekTo(int progress) {
        if (player != null) {
            player.seekTo(progress);
        }
    }

    public void load(Context context, int type, MediaPlayer.OnPreparedListener listener) throws IOException {
        release();
        player = createPlayer();
        AssetFileDescriptor afd;
        if (type == RAW) {
            afd = context.getResources().openRawResourceFd(R.raw.konan);
            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(),
                    afd.getLength());
        } else if (type == ASSET) {
            afd = context.getAssets().openFd("lemontree.mp3");
            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(),
                    afd.getLength());
        } else if (type == FILE) {
            String path = Environment.getExternalStorageDirectory()
                    .getAbsolutePath() + "/Music/";
            player.setDataSource(path + "풍문으로 들었소.mp3");
        } else if (type == NETWORK) {
                player.setDataSource(SITE);
                player.setOnPreparedListener(listener);
                player.prepareAsync();
        }
        if (type != NETWORK) {
            player.prepare();
            if (listener != null) {
                listener.onPrepared(player);
            }
        }
    }


    private MediaPlayer createPlayer() {
        MediaPlayer player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        );
        player.setLooping(false);
        return player;
    }

    void release() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    public int getAudioSeesionID() {
        int result = 0;
        if (player != null)
            result = player.getAudioSessionId();
        return result;
    }
}