package sea.mytunes.dal;

import sea.mytunes.be.PlaylistSong;
import sea.mytunes.be.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistSongDAO {

    // Returns all songs in a playlist, ordered by position
    public List<Song> getSongsFromPlaylist(int playlistId) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();
        List<Song> playlistsongs = new ArrayList<>();

        String sql = """
        SELECT Song.* FROM Song JOIN PlaylistSong ON Song.song_id = PlaylistSong.song_id
        WHERE PlaylistSong.playlist_id =  ? ORDER BY PlaylistSong.position
        """;

        try(Connection con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)){

            stmt.setInt(1, playlistId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()){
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

                playlistsongs.add(song);

            }
        }
        return playlistsongs;
    }

    // Adds a song to a playlist
    public void addPlaylistSong(PlaylistSong playlistsong) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        String add = "INSERT INTO PlaylistSong (playlist_id, song_id, position) VALUES (?,?,?)";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(add)) {

            stmt.setInt(1, playlistsong.getPlaylistId());
            stmt.setInt(2, playlistsong.getSongId());
            stmt.setInt(3, playlistsong.getPosition());
            stmt.executeUpdate();
        }
    }


    // Swaps positions of two songs in a playlist
    public void swapSongPositions(int playlistId, int firstSongId, int secondSongId)
            throws SQLException {
        // Each song takes the position of its neighbor.
        String sql = """
            UPDATE song
            SET [position] = neighbour.[position]
            FROM dbo.PlaylistSong AS song
            JOIN dbo.PlaylistSong AS neighbour
                ON neighbour.playlist_id = song.playlist_id
                AND neighbour.song_id <> song.song_id
            WHERE song.playlist_id = ?
                AND song.song_id IN (?, ?)
                AND neighbour.song_id IN (?, ?)
                AND song.[position] <> neighbour.[position]
            """;

        try (Connection con = new DatabaseConnect().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            stmt.setInt(2, firstSongId);
            stmt.setInt(3, secondSongId);
            stmt.setInt(4, firstSongId);
            stmt.setInt(5, secondSongId);

            if (stmt.executeUpdate() != 2) {
                throw new SQLException("Could not swap the two song positions.");
            }
        }
    }

    // Allows songs to be removed from a playlist
    public void removeSongFromPlaylist (int playlistId, int songId) throws SQLException{
        DatabaseConnect db = new DatabaseConnect();

        String del = "DELETE FROM PlaylistSong WHERE playlist_id = ? AND song_id = ?";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(del)) {

            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.executeUpdate();
        }
    }

    // Removes a song from all playlists
    public void removeSongFromAllPlaylist (int songId) throws SQLException{
        DatabaseConnect db = new DatabaseConnect();

       String delall = "DELETE FROM PlaylistSong Where song_id =?";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(delall)) {

            stmt.setInt(1, songId);
            stmt.executeUpdate();
        }
    }

}
