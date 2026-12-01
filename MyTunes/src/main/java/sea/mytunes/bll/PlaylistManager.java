package sea.mytunes.bll;

import sea.mytunes.be.Playlist;
import sea.mytunes.be.PlaylistSong;
import sea.mytunes.be.Song;
import sea.mytunes.dal.PlaylistDAO;
import sea.mytunes.dal.PlaylistSongDAO;
import sea.mytunes.dal.SongDAO;

import java.sql.SQLException;
import java.util.List;

public class PlaylistManager {
    private PlaylistDAO playlistDAO;
    private SongDAO songDAO;
    private PlaylistSongDAO playlistSongDAO;

    public PlaylistManager() {
        playlistDAO = new PlaylistDAO();
        songDAO = new SongDAO();
        playlistSongDAO = new PlaylistSongDAO();
    }

    // Gets all playlists
    public List<Playlist> getAllPlaylists() throws SQLException {

        return playlistDAO.getAllPlaylists();
    }

    //creates a new playlist
    public void createPlaylist(String playlistName) throws Exception{
        if (playlistName == null || playlistName.trim().isEmpty()) {
            throw new Exception ("Playlist name cannot be empty");
        }

        Playlist playlist = new Playlist(playlistName.trim());

        playlistDAO.addPlaylist(playlist);
    }

    //deletes a specific playlist
    public void deletePlaylist(Playlist playlist) throws Exception{
        if (playlist == null) {
            throw new Exception("Playlist cannot be null");
        }

        if (playlist.getPlaylistId() <= 0) {
            throw new Exception("Invalid playlist ID");
        }

        playlistDAO.deletePlaylist(playlist.getPlaylistId());
    }

    //get songs from a playlist
    public List<Song> getSongsFromPlaylist(int playlistId) throws SQLException {

        return playlistSongDAO.getAllPlaylistsongs(playlistId);
    }


    //adds a song to a chosen playlist and changes are saved in db
    public void addSongToPlaylist(PlaylistSong playlistSong){
        try {
            playlistSongDAO.addPlaylistSong(playlistSong);
        } catch (SQLException e) {
            throw new RuntimeException("Could not add song to playlist", e);
        }
    }

    //removes a song from a specific playlist and changes are saved in db
    public void deleteSongFromPlaylist(Playlist playlist, Song song) throws Exception {

        // DAL removes connection between playlist and specific song
        playlistSongDAO.deletePlaylist(playlist.getPlaylistId());
    }


    public void moveSongFromPlaylist(Playlist playlist, int oldIndex, int newIndex){
        Song song = playlist.getSongs().remove(oldIndex);
        playlist.getSongs().add(newIndex, song);
    }


    // user is deleting the song from the app
    public void deleteSongFromApplication(Song song) throws Exception {
        // removes song from all playlists
        playlistDAO.removeSongFromAllPlaylists(song.getId());

        //deletes song from database
        songDAO.deleteSong(song.getId());
    }

}