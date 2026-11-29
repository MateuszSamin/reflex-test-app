package com.reflextestapp.reflextestapp;

import javafx.scene.input.KeyCode;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.Objects;
import java.util.Random;

public class ChoiceAudioTestController extends ReactionTestController {
    private Clip toneHigh;
    private Clip toneLow;

    private final Random random = new Random();
    private boolean isToneHigh;


    @Override
    public void start() {
        toneHigh = loadClip("audio/tone-high.wav");
        toneLow = loadClip("audio/tone-low.wav");
        super.start();
    }

    private Clip loadClip(String audio){
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(
                    Objects.requireNonNull(getClass().getResource(audio))
            );
            Clip clip;
            clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void prepareTrial() {
        toneHigh.setFramePosition(0);
        toneLow.setFramePosition(0);
        isToneHigh = random.nextBoolean();
    }

    @Override
    protected void showStimulus() {
        (isToneHigh ? toneHigh:toneLow).start();
    }

    @Override
    protected void hideStimulus() {
        toneLow.stop();
        toneHigh.stop();
    }

    @Override
    protected String waitText() {
        return "Czekaj na dźwięk, Wysoki ton -> A, Niski ton -> L";
    }

    @Override protected MenuController.TestsList testType() { return MenuController.TestsList.CHOICE_AUDIO; }

    @Override
    protected boolean isReactionKey(KeyCode code) {
        return code == KeyCode.A || code == KeyCode.L;
    }

    @Override
    protected KeyCode correctKey() {
        return isToneHigh ? KeyCode.A : KeyCode.L;
    }

    @Override
    protected void onExit(){
        toneHigh.close();
        toneLow.close();
    }
}
