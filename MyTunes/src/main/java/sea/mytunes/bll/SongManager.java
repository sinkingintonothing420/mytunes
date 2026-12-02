package sea.mytunes.bll;

import sea.mytunes.be.Song;
import sea.mytunes.dal.PlaylistSongDAO;
import sea.mytunes.dal.SongDAO;
import java.sql.SQLException;
import java.util.List;

public class SongManager{

    private final SongDAO songDAO = new SongDAO();
    private final PlaylistSongDAO playlistSongDAO = new PlaylistSongDAO();


    //getting all the songs from the db
    public List<Song> getAllSongs() throws SQLException{
        return songDAO.getAllSongs();
    }

    //searching for songs, if search field is empty it returns all songs
    public List<Song> searchSongs(String searchText) throws SQLException {
        //if user cleared search field, show all songs
        if(searchText == null || searchText.isBlank()){
            return songDAO.getAllSongs();
        }
        //otherwise search db
        return songDAO.searchSongs(searchText.trim());
    }


    //saving a new song, validates/checks the fields before adding it to the database
    public void addSong(Song song) throws Exception {
        validate(song);
        songDAO.addSong(song);
    }


    //saves changes made to an existing song, also uses validation method like adding a Song
    public void editSong(Song song) throws Exception {
        validate(song);
        songDAO.updateSong(song.getId(), song);
    }

    //deletes a song from the app. Firstly it removes it from all playlists and then from the AllSongs list because of Foreign Key
    public void deleteSong(int songId) throws Exception{
        playlistSongDAO.removeSongFromAllPlaylist(songId);
        songDAO.deleteSong(songId);
    }

    //helper method to check if all fields are filled out right by the user, also trims empty spaces
    private void validate(Song song) throws Exception{
        if (song.getTitle() == null || song.getTitle().trim().isEmpty()) {
            throw new Exception("Song title cannot be empty");
        }

        if (song.getArtist() == null || song.getArtist().trim().isEmpty()) {
            throw new Exception("Artist cannot be empty");
        }

        if(song.getCategory() == null || song.getCategory().trim().isEmpty()){
            throw new Exception("Category cannot be empty");
        }

        if (song.getFilePath() == null || song.getFilePath().trim().isEmpty()) {
            throw new Exception("Select a file");
        }

        if (song.getTime() == null || song.getTime().trim().isEmpty()) {
            throw new Exception("Song must be longer than 0 seconds");
        }

        song.setTitle(song.getTitle().trim());
        song.setArtist(song.getArtist().trim());
        song.setCategory(song.getCategory().trim());
        song.setFilePath(song.getFilePath().trim());
        song.setTime(song.getTime().trim());
    }


}


