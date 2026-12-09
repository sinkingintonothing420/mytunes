package sea.mytunes.bll;

import sea.mytunes.be.Song;

import java.io.File;
import java.util.List;

public class MusicManager {

    private List<Song> playbackList;
    private int playbackIndex = -1;
    private Song currentSong;


    //plays a list of songs, beginning at the selected index(song)
    public Song playSong(List<Song> songs, int startIndex){
        if (songs == null || songs.isEmpty()){
            return null;
        }

        //if no specific index was selected, starts from the top
        if(startIndex < 0 || startIndex >= songs.size()){
            startIndex = 0;
        }

        //remembers queue
        playbackList = songs;
        playbackIndex = startIndex;
        return loadCurrent();
    }


    public Song skipSong(){
        return getNeighborSong(1);
    }


    public Song previousSong(){
        return getNeighborSong(-1);
    }

    //finds and returns next or previous song depending on direction
    private Song getNeighborSong(int direction){
        //checks if there is a current song and if playbacklist exist and isnt empty
        if(currentSong == null || playbackList == null || playbackList.isEmpty()){
            return null;
        }

        //checks if stored index is valid and points to current song, if not: searches for current songs correct position
        int index = playbackIndex;
        if(index < 0 || index >= playbackList.size() || playbackList.get(index).getId() != currentSong.getId()){
            index = playbackList.indexOf(currentSong);
        }

        //calculates next or previous songs index and checks if its within the playlists boundaries
        int nextIndex = index + direction;
        if(index < 0 || nextIndex < 0 || nextIndex >= playbackList.size()){
            return null;
        }

        //checks if selected song has valid audio file
        Song candidate = playbackList.get(nextIndex);
        if(!isValidAudioFile(candidate)){
            return null;
        }

        playbackIndex = nextIndex;
        currentSong = candidate;
        return currentSong;
    }

    //load song at current playback index
    private Song loadCurrent(){
        Song candidate = playbackList.get(playbackIndex);

        //checks if selected song has valid audio file, if not: clears the current song
        if(!isValidAudioFile(candidate)){
            currentSong = null;
            return null;
        }

        currentSong = candidate;
        return currentSong;
    }

    //checks if songs filepath is missing/empty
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

    //updates current song if its been edited
    public void updateCurrentSongReference(Song updatedSong) {
        //checks if both songs exist and have same id
        if (currentSong != null && updatedSong != null && currentSong.getId() == updatedSong.getId()) {
            currentSong = updatedSong;
        }
    }


    public int getPlaybackIndex(){
        return playbackIndex;
    }


    public void clearCurrentSong(){
        currentSong = null;
        playbackList = null;
        playbackIndex = -1;

    }

}





