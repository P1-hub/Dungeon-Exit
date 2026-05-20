package sound;

import view.Style;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundManager {

    private Clip backgroundMusicClip;
    private FloatControl volumeControl;
    private float volume = 0.5f;

    /**
     * Déclenche le son en argument
     * @param soundType Le nom du son à utiliser
     */
    public void playSound(String soundType, Style style) {
        try {
            String path = style.getPathToFile("sounds/" + soundType + ".wav");
            File soundFile = new File(path);
            if (!soundFile.exists()) {
                System.out.println("Le fichier audio " + soundFile.getAbsolutePath() + " est introuvable.");
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();

        }
        catch (UnsupportedAudioFileException e) {
            System.err.println("Format audio non supporté : " + e.getMessage());
            }
        catch (IOException e) {
            System.err.println("Erreur de lecture du fichier : " + e.getMessage());
        }
        catch (LineUnavailableException e) {
            System.err.println("Pas de ligne audio disponible : " + e.getMessage());
        }
    }

    /**
     * Lance la musique de fond
     */
    public void playBackgroundMusic(Style style) {
        try {
            File musicFile = new File(style.getPathToFile("bgm.wav"));
            if (!musicFile.exists()) {
                System.out.println("Le fichier audio " + musicFile.getAbsolutePath() + " est introuvable.");
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(musicFile);
            backgroundMusicClip = AudioSystem.getClip();
            backgroundMusicClip.open(audioInputStream);

            volumeControl = (FloatControl) backgroundMusicClip.getControl(FloatControl.Type.MASTER_GAIN);
            setVolume(volume);

            backgroundMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusicClip.start();

        } catch (UnsupportedAudioFileException e) {
            System.err.println("Format audio non supporté : " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Erreur de lecture du fichier : " + e.getMessage());
        } catch (LineUnavailableException e) {
            System.err.println("Pas de ligne audio disponible : " + e.getMessage());
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
            backgroundMusicClip.stop();
        }
    }

    public void setVolume(double newVolume) {
        this.volume = (float) newVolume;
        if (volumeControl != null) {
            float dB = (float) (Math.log10(volume) * 20);
            volumeControl.setValue(dB);
        }
    }

    public double getVolume() {
        return volume;
    }

    public Clip getBackgroundMusicClip() {
        return backgroundMusicClip;
    }
}
