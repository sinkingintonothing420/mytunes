package sea.mytunes.dal;

import sea.mytunes.be.Song;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {

    // Returns all songs from database
    public List<Song> getAllSongs() throws SQLException{
        DatabaseConnect db = new DatabaseConnect();
        List<Song> songs = new ArrayList<>();

        String sql = "SELECT * FROM Song";

        try(Connection con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int totalSeconds = rs.getInt("time");
                String duration = String.format("%d:%02d",
                        totalSeconds / 60, totalSeconds % 60);

                Song song = new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("artist"),
                        rs.getString("category"),
                        duration,
                        rs.getString("filePath")
                );

                songs.add(song);
            }

            }
        return songs;
    }

        // Adds a new song to database.
        public void addSong(Song song) throws SQLException {
            DatabaseConnect db = new DatabaseConnect();

            String add = "INSERT INTO Song (title, artist, category, time, filePath) VALUES (?, ?, ?, ?, ?)";

            try (Connection con = db.getConnection();
                 PreparedStatement stmt = con.prepareStatement(add)) {

                stmt.setString(1, song.getTitle());
                stmt.setString(2, song.getArtist());
                stmt.setString(3, song.getCategory());
                stmt.setInt(4, song.getTimeInSeconds());
                stmt.setString(5, song.getFilePath());
                stmt.executeUpdate();
            }
        }

            // Updates a song in the database.
            public void updateSong ( int songId, Song song) throws SQLException {
                DatabaseConnect db = new DatabaseConnect();

                String update = """ 
                    UPDATE Song SET title = ?, artist = ?, category = ?, time = ?, filePath = ?
                    WHERE song_id = ?
                    """;

                try (Connection con = db.getConnection();
                     PreparedStatement stmt = con.prepareStatement(update)) {

                    stmt.setString(1, song.getTitle());
                    stmt.setString(2, song.getArtist());
                    stmt.setString(3, song.getCategory());
                    stmt.setInt(4, song.getTimeInSeconds());
                    stmt.setString(5, song.getFilePath());
                    stmt.setInt(6, songId);
                    stmt.executeUpdate();

                }
            }

            // Deletes a song from database by id.
            public void deleteSong ( int songId) throws SQLException{
                DatabaseConnect db = new DatabaseConnect();

                String del = "DELETE FROM Song WHERE song_id = ?";

                try (Connection con = db.getConnection();
                     PreparedStatement stmt = con.prepareStatement(del)) {
                    stmt.setInt(1, songId);
                    stmt.executeUpdate();

                }


            }
    // Return songs matching title or artist.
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