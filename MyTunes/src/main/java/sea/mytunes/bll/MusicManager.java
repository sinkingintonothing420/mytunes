package sea.mytunes.bll;

import sea.mytunes.be.Song;

import java.io.File;
import java.util.List;

public class MusicManager {

    private List<Song> playbackList;
    private int playbackIndex = -1;
    private Song currentSong;
    private boolean playing = false;

    //plays a list of songs, beginning at the selected index(song)
    public Song playSong(List<Song> songs, int startIndex){
        if (songs == null || songs.isEmpty()){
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
    public boolean playPauseSong(){
        if(getCurrentSong() == null){
            return false;
        }

        playing = !playing;
        return playing;
    }

    public Song skipSong(){
        return getNeighborSong(1);
    }

    public Song previousSong(){
        return getNeighborSong(-1);
    }

    private Song getNeighborSong(int direction){
        if(currentSong == null || playbackList == null || playbackList.isEmpty()){
            return null;
        }

        int index = playbackIndex;
        if(index < 0 || index >= playbackList.size() || playbackList.get(index).getId() != currentSong.getId()){
            index = playbackList.indexOf(currentSong);
        }

        int nextIndex = index + direction;
        if(index < 0 || nextIndex < 0 || nextIndex >= playbackList.size()){
            return null;
        }

        Song candidate = playbackList.get(nextIndex);
        if(!isValidAudioFile(candidate)){
            return null;
        }

        playbackIndex = nextIndex;
        currentSong = candidate;
        return currentSong;
    }

    private Song loadCurrent(){
        Song candidate = playbackList.get(playbackIndex);
        if(!isValidAudioFile(candidate)){
            playing = false;
            return null;
        }

        currentSong = candidate;
        playing = true;
        return currentSong;
    }

    public boolean isValidAudioFile(Song song){
        if(song == null || song.getFilePath() == null || song.getFilePath().isBlank()){
            return false;
        }
        return new File(song.getFilePath()).isFile();
    }



    //returns the song currently playing
    public Song getCurrentSong(){
        return currentSong;
    }

    public void updateCurrentSongReference(Song updatedSong) {
        if (currentSong != null && updatedSong != null && currentSong.getId() == updatedSong.getId()) {
            currentSong = updatedSong;
        }
    }

    public int getPlaybackIndex(){
        return playbackIndex;
    }


    public void clearCurrentSong(){
        currentSong = null;
        playbackIndex = -1;
    }

}





