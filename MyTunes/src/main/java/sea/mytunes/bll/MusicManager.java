package sea.mytunes.bll;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import sea.mytunes.be.Song;

import java.io.File;
import java.util.List;

public class MusicManager {

    private MediaPlayer player;
    private List<Song> playbackList;
    private int playbackIndex = -1;

    //plays a list of songs, beginning at the selected index(song)
    public MediaPlayer playSong(List<Song> songs, int startIndex){
        // if playlist is empty, doesnt play
        if(songs == null || songs.isEmpty()){
            return null;
        }

        //if no specific row was selected, starts from the top
        if(startIndex < 0 || startIndex >= songs.size()){
            startIndex = 0;
        }

        //remembers queue
        playbackList = songs;
        playbackIndex = startIndex;
        return loadCurrent();
    }

    //pauses song if its playing, plays if its paused
    public void PlayPauseSong(){
        if(player == null){
            return;
        }

        if(player.getStatus() == MediaPlayer.Status.PLAYING){
            player.pause();
        } else{
            player.play();
        }
    }

    //skipping to the next song in queue
    public void skipSong() {

        //checks if its not the last song
        if (playbackIndex + 1 < playbackList.size()) {
            playbackIndex++;
            loadCurrent();
        }
    }

    //goes back to previous song in the queue
    public void previousSong(){

        //checks if its not the first song
        if(playbackIndex > 0){
            playbackIndex--;
            loadCurrent();
        }
    }

    //helper method that loads file and creates mediaplayer
    private MediaPlayer loadCurrent(){
        Song song = playbackList.get(playbackIndex);

        File file = new File(song.getFilePath());

        //if file was moved or deleted it stops here
        if(!file.isFile()){
            return null;
        }

        //stop and remove old player to prevent playing multiple songs at once
        if(player != null){
            player.stop();
            player.dispose();
        }

        //create a new player and play
        player = new MediaPlayer(new Media(file.toURI().toString()));
        player.play();
        return player;
    }

    //returns the song currently playing
    public Song getCurrentSong(){
        if(playbackIndex < 0 || playbackIndex >= playbackList.size()){
            return null;
        }

        return playbackList.get(playbackIndex);
    }

    //checking if something is currently playing
    public boolean isPlaying(){
        return player != null && player.getStatus() == MediaPlayer.Status.PLAYING;
    }


    //stops the music and "cleans" player
    public void dispose(){
        if(player != null){
            player.stop();
            player.dispose();
            player = null;
        }
    }

}





