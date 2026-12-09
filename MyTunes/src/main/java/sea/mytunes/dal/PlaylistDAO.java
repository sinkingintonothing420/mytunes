package sea.mytunes.dal;

import sea.mytunes.be.Playlist;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class PlaylistDAO {
    private final String sql = "SELECT * FROM Playlist";
    private final String add = "INSERT INTO Playlist (name) VALUES (?)";
    private final String update = "UPDATE Playlist SET name = ? WHERE playlist_id = ?";
    private final String del = "DELETE FROM Playlist WHERE playlist_id = ?";


    // Connects to database and searches playlistId and returns the named playlist
    public List<Playlist> getAllPlaylists() throws SQLException {
        DatabaseConnect db = new DatabaseConnect();
        List<Playlist> playlists = new ArrayList<>();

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

    // Creates a new playlist (id is auto incremented)
    public void addPlaylist(Playlist playlist) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(add)) {

            stmt.setString(1, playlist.getName());
            stmt.executeUpdate();
        }
    }

    // Updates playlist
    public void updatePlaylist(int playlistId, Playlist playlist) throws SQLException {
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(update)) {

            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlistId);
            stmt.executeUpdate();

        }
    }

    // Deletes playlist by id
    public void deletePlaylist (int playlistId) throws SQLException{
        DatabaseConnect db = new DatabaseConnect();

        try (Connection con = db.getConnection();
             PreparedStatement stmt = con.prepareStatement(del)) {
            stmt.setInt(1, playlistId);
            stmt.executeUpdate();

        }


    }


}
