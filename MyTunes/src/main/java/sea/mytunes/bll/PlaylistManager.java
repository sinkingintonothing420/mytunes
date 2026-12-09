package sea.mytunes.bll;

import sea.mytunes.be.Playlist;
import sea.mytunes.be.PlaylistSong;
import sea.mytunes.be.Song;
import sea.mytunes.dal.PlaylistDAO;
import sea.mytunes.dal.PlaylistSongDAO;

import java.sql.SQLException;
import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO playlistDAO = new PlaylistDAO();
    private final PlaylistSongDAO playlistSongDAO = new PlaylistSongDAO();


    // Gets all playlists and the songs in them
    public List<Playlist> getAllPlaylists() throws SQLException {
        //fetches the playlist names + id's
        List<Playlist> playlists = playlistDAO.getAllPlaylists();

        //fetches songs for each playlist
        for(Playlist p : playlists){
            p.getSongs().addAll(playlistSongDAO.getSongsFromPlaylist(p.getPlaylistId()));
        }

        return playlists;
    }

    //creates a new playlist, validateName just checks if the field is empty, playlist is added to db
    public Playlist createPlaylist(String name) throws Exception{
        validateName(name);
        Playlist p = new Playlist(name.trim());
        playlistDAO.addPlaylist(p);
        return p;
    }

    //first, songs from a playlist are removed and then the playlist itself gets deleted
    public void deletePlaylist(int playlistId) throws Exception{
        //fetch songs currently in playlist
        List<Song> songs = playlistSongDAO.getSongsFromPlaylist(playlistId);

        //removes each song
        for(Song s : songs){
            playlistSongDAO.removeSongFromPlaylist(playlistId, s.getId());
        }

        //once all songs gone, we delete playlist
        playlistDAO.deletePlaylist(playlistId);
    }

    //lets user change the name of the playlist, also checks validation of new name
    public void editPlaylist(Playlist playlist, String newName) throws Exception{
        if(playlist == null) throw new Exception("Playlist cant be null");
        validateName(newName);
        playlist.setPlaylistName(newName.trim());
        playlistDAO.updatePlaylist(playlist.getPlaylistId(), playlist);
    }


    //adds a song to the end of the playlist, if not already existing
    public void addSongToPlaylist(int playlistId, int songId) throws SQLException {
        List<Song> current = playlistSongDAO.getSongsFromPlaylist(playlistId);

        //checks if song already exists
        for(Song song : current){
            if(song.getId() == songId){
                return;
            }
        }

        int position = current.size();
        PlaylistSong ps = new PlaylistSong(playlistId, songId, position);
        playlistSongDAO.addPlaylistSong(ps);
    }

    //removes a song from a specific playlist and changes are saved in db (song stays in db though)
    public void deleteSongFromPlaylist(int playlistId, int songId) throws SQLException {

        playlistSongDAO.removeSongFromPlaylist(playlistId, songId);
    }

    //moves a song up and down in a playlist, updates its position/index in the db
    public void moveSongInPlaylist(int playlistId, int songId, int neighbourSongId)
            throws SQLException {
        playlistSongDAO.swapSongPositions(playlistId, songId, neighbourSongId);
    }

    //adds time of all songs in the playlist and returns a String as e.g. "10:45"
    public String getPlaylistTime(List<Song> songs){
        long total = 0;
        for(Song s : songs) total += toSeconds(s.getTime());
        return String.format("%d:%02d", total / 60, total % 60);
    }

    //helper method to check if the playlist name field is empty
    private void validateName(String name) throws Exception{
        if(name == null || name.isBlank()){
            throw new Exception(("Playlist name cannot be empty"));
        }
    }

    //converts time string like "3:35" into seconds
    private long toSeconds(String time){
        try{
            String[] parts = time.split(":");
            return Long.parseLong(parts[0]) * 60 + Long.parseLong(parts[1]);
        } catch(Exception e){
            return 0;
        }
    }
}