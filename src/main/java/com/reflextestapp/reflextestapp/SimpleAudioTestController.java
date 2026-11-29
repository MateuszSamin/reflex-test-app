package com.reflextestapp.reflextestapp;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.Objects;

public class SimpleAudioTestController extends ReactionTestController {
    private Clip clip;

    @Override
    public void start() {
        loadClip();
        super.start();
    }

    private void loadClip(){
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(
                    Objects.requireNonNull(getClass().getResource("audio/beep.wav"))
            );
            clip = AudioSystem.getClip();
            clip.open(stream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override protected void prepareTrial() { clip.setFramePosition(0); }
    @Override protected void showStimulus() { clip.start(); }
    @Override protected void hideStimulus() { clip.stop(); }
    @Override protected String waitText()   { return "Czekaj na dźwięk…"; }
    @Override protected void onExit()       { clip.close(); }
    @Override protected MenuController.TestsList testType() { return MenuController.TestsList.SIMPLE_AUDIO; }
}
