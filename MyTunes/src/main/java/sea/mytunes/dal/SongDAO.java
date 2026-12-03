package sea.mytunes.dal;

import sea.mytunes.be.Song;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {
    private final String sql = "SELECT * FROM Song";
    private final String add = "INSERT INTO Song (title, artist, category, time) VALUES (?,?,?,?)";
    private final String update = "UPDATE Song SET title = ?, artist = ?, category = ?, time = ? WHERE song_id = ?";
    private final String del = "DELETE FROM Song WHERE song_id = ?";


    public List<Song> getAllSongs() throws SQLException{
        DatabaseConnect db = new DatabaseConnect();
        List<Song> songs = new ArrayList<>();

        try(Connection con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
                while (rs.next()){
                    Song song = new Song(
                            rs.getString("title"),
                            rs.getString("artist"),
                            rs.getString("category"),
                            rs.getString("time"),
                            null); // need to fix

                        songs.add(song);

                }

            }
        return songs;
    }
        public void addSong(Song song) throws SQLException {
            DatabaseConnect db = new DatabaseConnect();

            try (Connection con = db.getConnection();
                 PreparedStatement stmt = con.prepareStatement(add)) {

                stmt.setString(1, song.getTitle());
                stmt.setString(2, song.getArtist());
                stmt.setString(3, song.getCategory());
                stmt.setString(4, song.getTime());
                stmt.executeUpdate();
            }
        }

            public void updateSong ( int songId, Song song) throws SQLException {
                DatabaseConnect db = new DatabaseConnect();

                try (Connection con = db.getConnection();
                     PreparedStatement stmt = con.prepareStatement(update)) {

                    stmt.setString(1, song.getTitle());
                    stmt.setString(2, song.getArtist());
                    stmt.setString(3, song.getCategory());
                    stmt.setString(4, song.getTime());
                    stmt.setInt(5, songId);
                    stmt.executeUpdate();

                }
            }

            public void deleteSong ( int songId) throws SQLException{
                DatabaseConnect db = new DatabaseConnect();

                try (Connection con = db.getConnection();
                     PreparedStatement stmt = con.prepareStatement(del)) {
                    stmt.setInt(1, songId);
                    stmt.executeUpdate();

                }


            }

    public List<Song> searchSongs(String searchText) throws SQLException {
        String query = searchText.trim().toLowerCase(java.util.Locale.ROOT);
        List<Song> matches = new ArrayList<>();

        for (Song song : getAllSongs()) {
            String title = song.getTitle().toLowerCase(java.util.Locale.ROOT);
            String artist = song.getArtist().toLowerCase(java.util.Locale.ROOT);

            if (title.contains(query) || artist.contains(query)) {
                matches.add(song);
            }
        }

        return matches;
    }
        }