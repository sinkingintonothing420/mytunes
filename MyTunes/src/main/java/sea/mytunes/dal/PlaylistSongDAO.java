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

    private final String sql = "SELECT Song.* FROM Song JOIN PlaylistSong ON Song.song_id = PlaylistSong.song_id WHERE PlaylistSong.playlist_id =  ? ORDER BY PlaylistSong.position";
    private final String add = "INSERT INTO PlaylistSong (name) VALUES (?)";
    private final String update = "UPDATE PlaylistSong SET name = ? WHERE playlist_id = ?";
    private final String del = "DELETE FROM PlaylistSong WHERE playlist_id = ?";

    public List<Song> getAllPlaylistsongs(int platlistId) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();
        List<Song> playlistsongs = new ArrayList<>();

        try(Connection con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            while (rs.next()){
                PlaylistSong playlist = new PlaylistSong(
                        rs.getInt("playlist_id"),
                        rs.getString("Song"));


                playlistsongs.add(playlist);

            }

        }
        return playlistsongs;
    }
    public void addPlaylistSong(PlaylistSong playlistsong) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(add)) {

            stmt.setString(1, playlistsong.getName());
            stmt.executeUpdate();
        }
    }

    public void updatePlaylistSong(int playlistId, PlaylistSong playlistong) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(update)) {

            stmt.setString(1, playlistsong.getName());
            stmt.setInt(2, playlistId);
            stmt.executeUpdate();

        }
    }
    public void deletePlaylist (int playlistId) throws SQLException{
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(del)) {
            stmt.setInt(1, playlistId);
            stmt.executeUpdate();

        }


    }

}
