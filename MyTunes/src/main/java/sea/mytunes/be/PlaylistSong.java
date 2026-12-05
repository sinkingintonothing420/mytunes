package sea.mytunes.be;

public class PlaylistSong {
    private int playlistId;
    private int songId;
    private int position;

    public PlaylistSong(int playlistId, int songId, int position){
        this.playlistId = playlistId;
        this.songId = songId;
        this.position = position;
    }

    public int getPlaylistId(){
        return playlistId;
    }

    public int getSongId(){
        return songId;
    }

    public int getPosition(){
        return position;
    }

    public void setPosition(int position){
        this.position = position;
    }
}
