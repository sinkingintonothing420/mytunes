package sea.mytunes.bll;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import sea.mytunes.be.Song;

import java.io.File;
import java.util.List;

public class MusicManager {

    private MediaPlayer player;
    private Song currentSong;
    private List<Song> playbackList;
    private int playbackIndex = -1;

    public void playSong(Song song){
        if(song == null){
            return;
        }

        if(player != null){
            player.stop();
            player.dispose();
        }

        currentSong = song;

        if(playbackList != null){
            playbackIndex = playbackList.indexOf(song);
        }

        File file = new File(song.getFilePath());

        Media media = new Media(file.toURI().toString());

        player = new MediaPlayer(media);
        player.play();

    }

    public void pauseSong(){
        if(player != null){
            player.pause();
        }

    }

    public void resumeSong() {
        if (player != null) {
            player.play();
        }
    }

    public void skipSong(){
        //checks if playlist is empty
        if(playbackList == null || playbackList.isEmpty()){
            return;
        }
        
        if(playbackIndex < playbackList.size() - 1){
            playbackIndex++;
            playSong(playbackList.get(playbackIndex));
        }
    }
    public void setPlaybackList(List<Song> songs) {
        playbackList = songs;
        playbackIndex = -1;
    }

}


