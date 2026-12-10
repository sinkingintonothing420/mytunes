package sea.mytunes.dal;

import sea.mytunes.be.Playlist;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class PlaylistDAO {

    // Returns all playlists from database.
    public List<Playlist> getAllPlaylists() throws SQLException {
        DatabaseConnect db = new DatabaseConnect();
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT * FROM Playlist";

        try(Connection con = db.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            while (rs.next()){
                Playlist playlist = new Playlist(
                        rs.getInt("playlist_id"),
                        rs.getString("name"));


                playlists.add(playlist);

            }

        }
        return playlists;
    }

    // Adds a new playlist to database.
    public void addPlaylist(Playlist playlist) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        String add = "INSERT INTO Playlist (name) VALUES (?)";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(add)) {

            stmt.setString(1, playlist.getName());
            stmt.executeUpdate();
        }
    }

    // Updates an existing playlist.
    public void updatePlaylist(int playlistId, Playlist playlist) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        String update = "UPDATE Playlist SET name = ? WHERE playlist_id = ?";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(update)) {

            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlistId);
            stmt.executeUpdate();

        }
    }

    // Deletes playlist by id.
    public void deletePlaylist (int playlistId) throws SQLException{
        DatabaseConnect db = new DatabaseConnect();

        String del = "DELETE FROM Playlist WHERE playlist_id = ?";

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(del)) {
            stmt.setInt(1, playlistId);
            stmt.executeUpdate();

        }


    }


}
