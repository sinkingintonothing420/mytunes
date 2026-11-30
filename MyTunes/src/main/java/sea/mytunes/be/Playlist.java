package sea.mytunes.be;

public class Playlist {
    private int playlistId;
    private String name;

    //creation of playlist
    public Playlist(String name)
    {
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
}
