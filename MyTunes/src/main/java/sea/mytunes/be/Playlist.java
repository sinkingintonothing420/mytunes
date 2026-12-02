package sea.mytunes.be;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private int playlistId;
    private String name;
    private List<Song> songs = new ArrayList<>();

    //creation of playlist
    public void setPlaylistName(String name)
    {
        this.name = name;

    }

    public Playlist(String name) {
        this.name = name;
    }

    // editing a playlist from the database
    public Playlist(int playlistId, String name){
        this.playlistId = playlistId;
        this.name = name;

    }

    public int getPlaylistId(){
        return playlistId;
    }

    public String getName()
    {

        return name;
    }

    public List<Song> getSongs(){
        return songs;
    }
}
