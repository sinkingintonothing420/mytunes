package sea.mytunes.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import sea.mytunes.be.Song;
import sea.mytunes.bll.MusicManager;
import sea.mytunes.bll.SongManager;
import sea.mytunes.be.Playlist;
import sea.mytunes.bll.PlaylistManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyTunesController {
    // Top: Playback fields
    @FXML
    private Button btnPlay;
    @FXML
    private Label lblNowPlayingTitle;
    @FXML
    private Label lblNowPlayingArtist;
    @FXML
    private Label lblElapsedTime;
    @FXML
    private Label lblTotalTime;
    @FXML
    private Slider sliderPlayback;

    // Keep the player and the song loaded in it.
    private MediaPlayer player;


    // Left: Playlist fields
    @FXML
    private TableView<PlaylistRow> tablePlaylists;
    @FXML
    private TableColumn<PlaylistRow, String> colPlaylistName;
    @FXML
    private TableColumn<PlaylistRow, String> colPlaylistSongs;
    @FXML
    private TableColumn<PlaylistRow, String> colPlaylistTime;

    // Middle: Songs in the selected playlist
    // This list will display the titles in the selected playlist.
    @FXML
    private ListView<String> listPlaylistSongs;

    // Right: Song table and search fields
    @FXML
    private TableView<Song> tableSongs;
    @FXML
    private TextField txtSearch;
    @FXML
    private Button btnFilter;
    @FXML
    private TableColumn<Song, String> colTitle;
    @FXML
    private TableColumn<Song, String> colArtist;
    @FXML
    private TableColumn<Song, String> colCategory;
    @FXML
    private TableColumn<Song, String> colTime;

    // Keep every song here, even when the filter hides some rows.
    private final ArrayList<Song> allSongs = new ArrayList<>();
    private final SongManager songManager = new SongManager();
    private final MusicManager musicManager = new MusicManager();

    // An empty search means the table shows all songs.
    private String activeSearch = "";

    // Each playlist row keeps its own list of songs.
    private final PlaylistManager playlistManager = new PlaylistManager();

    private static class PlaylistRow {
        private final Playlist playlist;
        private final String name;
        private final List<Song> songs;

        private PlaylistRow(Playlist playlist) {
            this.playlist = playlist;
            this.name = playlist.getName();
            this.songs = playlist.getSongs();
        }
    }
    // Set up the tables and playlist selection.
    @FXML
    private void initialize() {
        tableSongs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablePlaylists.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Tell each column which song value to display.
        colTitle.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTitle()));
        colArtist.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getArtist()));
        colCategory.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCategory()));
        colTime.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTime()));

        // Compare durations by their total number of seconds.
        colTime.setComparator((firstTime, secondTime) ->
                Long.compare(toSeconds(firstTime), toSeconds(secondTime)));

        // Show the name stored in each row.
        colPlaylistName.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().name));

        // Display the song count and total duration in the playlist table.
        colPlaylistSongs.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().songs.size())));

        colPlaylistTime.setCellValueFactory(cell ->
                new SimpleStringProperty(playlistManager.getPlaylistTime(cell.getValue().songs)));

        tablePlaylists.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPlaylist, selectedPlaylist) ->
                        showPlaylistSongs(selectedPlaylist == null
                                ? List.of()
                                : selectedPlaylist.songs));

        setupPlaybackSelection();
        // Let the user move the slider without the player pulling it back.
        sliderPlayback.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            if (event.isPrimaryButtonDown()) {
                sliderPlayback.setValueChanging(true);
            }
        });

        // Jump to the chosen time when the user releases the mouse.
        sliderPlayback.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getButton() != javafx.scene.input.MouseButton.PRIMARY) {
                return;
            }

            sliderPlayback.setValueChanging(false);

            if (player == null) {
                return;
            }

            double totalSeconds = player.getTotalDuration().toSeconds();
            if (Double.isFinite(totalSeconds) && totalSeconds > 0) {
                double position = Math.min(sliderPlayback.getValue(), totalSeconds);
                player.seek(javafx.util.Duration.seconds(position));
            }
        });
        loadSongsFromDatabase();
        loadPlaylistsFromDatabase();
    }

    // Top: Playback controls

    private boolean playFromPlaylist;


    private void setupPlaybackSelection() {
        // Remember the last list the user interacted with.
        tablePlaylists.focusedProperty().addListener((observable, wasFocused, focused) -> {
            if (focused) {
                playFromPlaylist = true;
            }
        });

        listPlaylistSongs.focusedProperty().addListener((observable, wasFocused, focused) -> {
            if (focused) {
                playFromPlaylist = true;
            }
        });

        tableSongs.focusedProperty().addListener((observable, wasFocused, focused) -> {
            if (focused) {
                playFromPlaylist = false;
            }
        });
    }

    @FXML
    private void clickPrevious() {
        playNeighborSong(-1);
    }

    @FXML
    private void clickPlay() {
        List<Song> songs = tableSongs.getItems();
        int index = tableSongs.getSelectionModel().getSelectedIndex();

        if (playFromPlaylist) {
            PlaylistRow playlist = tablePlaylists.getSelectionModel().getSelectedItem();
            if (playlist == null || playlist.songs.isEmpty()) {
                return;
            }

            songs = playlist.songs;
            index = listPlaylistSongs.getSelectionModel().getSelectedIndex();

            // Start with the first song if only the playlist is selected.
            if (index < 0) {
                index = 0;
            }
        }

        Song selectedSong = index >= 0 && index < songs.size() ? songs.get(index) : null;

        // Pause or resume when Play is pressed on the same song.
        if (player != null && (selectedSong == null
                || (selectedSong == musicManager.getCurrentSong() && index == musicManager.getPlaybackIndex()))) {
            if(player == null){
                return;
            }
            if (musicManager.playPauseSong()){
                player.play();
            } else{
                player.pause();
            }

            return;
        }

        if (selectedSong != null) {
            playSong(songs, index);
        }
    }

    @FXML
    private void clickNext() {
        playNeighborSong(1);
    }

    private boolean playSong(List<Song> songs, int index) {
        Song song = musicManager.playSong(songs, index);

        if (song == null) {
            new Alert(Alert.AlertType.WARNING, "Choose an audio file for this song first.").showAndWait();
            return false;
        }

        return loadAndPlayMedia(song);
    }

    private boolean loadAndPlayMedia(Song song){
        if(song == null){
            return false;
        }

        try {
            Media media = new Media(new File(song.getFilePath()).toURI().toString());
            MediaPlayer newPlayer = new MediaPlayer(media);

            if (player != null) {
                player.dispose();
            }

            // Keep the source list and position for Previous, Next and autoplay.
            player = newPlayer;


            lblNowPlayingTitle.setText(song.getTitle());
            lblNowPlayingArtist.setText(song.getArtist());
            lblElapsedTime.setText("0:00");
            lblTotalTime.setText("0:00");
            sliderPlayback.setValue(0);
            btnPlay.setText("▶");

            newPlayer.setOnReady(() -> {
                if (player == newPlayer) {
                    double total = newPlayer.getTotalDuration().toSeconds();
                    if (Double.isFinite(total) && total > 0) {
                        sliderPlayback.setMax(total);
                        lblTotalTime.setText(formatPlaybackTime(total));
                    }
                }
            });

            newPlayer.currentTimeProperty().addListener((property, oldTime, newTime) -> {
                if (player == newPlayer) {
                    double elapsed = newTime.toSeconds();
                    lblElapsedTime.setText(formatPlaybackTime(elapsed));

                    if (!sliderPlayback.isValueChanging()) {
                        sliderPlayback.setValue(elapsed);
                    }
                }
            });

            newPlayer.setOnPlaying(() -> {
                if (player == newPlayer) {
                    btnPlay.setText("⏸");
                }
            });

            newPlayer.setOnPaused(() -> showPlayButton(newPlayer));
            newPlayer.setOnStopped(() -> showPlayButton(newPlayer));

            // Continue in the same list and stop after its last song.
            newPlayer.setOnEndOfMedia(() -> {
                if (player == newPlayer && !playNeighborSong(1)) {
                    newPlayer.stop();
                    showPlayButton(newPlayer);
                }
            });

            newPlayer.setOnError(() -> {
                if (player == newPlayer) {
                    player = null;
                    musicManager.getCurrentSong();
                    newPlayer.dispose();
                    btnPlay.setText("▶");
                    new Alert(Alert.AlertType.ERROR, "Could not play this audio file.")
                            .showAndWait();
                }
            });

            newPlayer.play();
            return true;
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open this audio file.")
                    .showAndWait();
            return false;
        }
    }

    private void showPlayButton(MediaPlayer source) {
        if (player == source) {
            btnPlay.setText("▶");
        }
    }

    private boolean playNeighborSong(int direction){
        Song next = direction > 0 ? musicManager.skipSong() : musicManager.previousSong();

        if(next == null){
            return false;
        }

        if(!loadAndPlayMedia(next)){
            return false;
        }

        int newIndex = musicManager.getPlaybackIndex();
        if (playFromPlaylist) {
            listPlaylistSongs.getSelectionModel().select(newIndex);
        } else{
            tableSongs.getSelectionModel().select(newIndex);
        }

        return true;

    }
    /*private boolean playNeighborSong(int direction) {
        if (currentSong == null) {
            return false;
        }

        int index = playbackIndex;

        // Find the song again if the list changed during playback.
        if (index < 0 || index >= playbackList.size() || playbackList.get(index) != currentSong) {
            index = playbackList.indexOf(currentSong);
        }

        int nextIndex = index + direction;
        if (index < 0 || nextIndex < 0 || nextIndex >= playbackList.size()) {
            return false;
        }

        if (!playSong(playbackList, nextIndex)) {
            return false;
        }

        // Show the new selection in the list the song came from.
        if (playbackList == tableSongs.getItems()) {
            tableSongs.getSelectionModel().select(nextIndex);
        } else {
            PlaylistRow playlist = tablePlaylists.getSelectionModel().getSelectedItem();
            if (playlist != null && playlist.songs == playbackList) {
                listPlaylistSongs.getSelectionModel().select(nextIndex);
            }
        }

        return true;
    }*/

    private String formatPlaybackTime(double time) {
        long totalSeconds = (long) time;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    // Left: Playlists

    @FXML
    private void clickNewPlaylist() {
        // A new playlist has no row to edit.
        openPlaylistForm(-1);
    }

    @FXML
    private void clickEditPlaylist() {
        int selectedIndex = tablePlaylists.getSelectionModel().getSelectedIndex();

        // JavaFX returns -1 when no row is selected.
        if (selectedIndex == -1) {
            new Alert(Alert.AlertType.WARNING, "Please select a playlist to edit.")
                    .showAndWait();
            return;
        }

        openPlaylistForm(selectedIndex);
    }

    @FXML
    private void clickDeletePlaylist() {
        int selectedIndex = tablePlaylists.getSelectionModel().getSelectedIndex();

        // JavaFX returns -1 when no row is selected.
        if (selectedIndex == -1) {
            new Alert(Alert.AlertType.WARNING, "Please select a playlist to delete.")
                    .showAndWait();
            return;
        }

        // Use the selected playlist's name in the confirmation dialog.
        String playlistName = tablePlaylists.getItems().get(selectedIndex).name;

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete \"" + playlistName + "\"?",
                ButtonType.OK,
                ButtonType.CANCEL);
        confirmation.setTitle("Delete Playlist");
        confirmation.setHeaderText(null);
        confirmation.initOwner(tablePlaylists.getScene().getWindow());

        // Remove the selected row only after the user confirms.
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            PlaylistRow selectedRow = tablePlaylists.getItems().get(selectedIndex);

            try {
                playlistManager.deletePlaylist(selectedRow.playlist.getPlaylistId());
                loadPlaylistsFromDatabase();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Could not delete the playlist: " + e.getMessage())
                        .showAndWait();
            }
        }
    }

    private void openPlaylistForm(int selectedIndex) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sea/mytunes/PlaylistForm.fxml"));

            Stage window = new Stage();
            window.setScene(new Scene(loader.load()));
            window.initOwner(tablePlaylists.getScene().getWindow());
            window.initModality(Modality.WINDOW_MODAL);

            PlaylistFormController formController = loader.getController();
            PlaylistRow selectedRow = selectedIndex >= 0
                    ? tablePlaylists.getItems().get(selectedIndex)
                    : null;

            if (selectedRow == null) {
                window.setTitle("New Playlist");
            } else {
                window.setTitle("Edit Playlist");
                formController.fillForm(selectedRow.name);
            }

            window.showAndWait();

            String playlistName = formController.getSavedName();
            if (playlistName == null) {
                return;
            }

            try {
                if (selectedRow == null) {
                    playlistManager.createPlaylist(playlistName);
                } else {
                    playlistManager.editPlaylist(selectedRow.playlist, playlistName);
                }

                loadPlaylistsFromDatabase();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                        "Could not save the playlist: " + e.getMessage())
                        .showAndWait();
            }
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open the playlist form.")
                    .showAndWait();
        }
    }

    private void loadPlaylistsFromDatabase() {
        PlaylistRow selectedRow = tablePlaylists.getSelectionModel().getSelectedItem();
        int selectedId = selectedRow == null ? -1 : selectedRow.playlist.getPlaylistId();

        try {
            List<PlaylistRow> rows = new ArrayList<>();
            for (Playlist playlist : playlistManager.getAllPlaylists()) {
                rows.add(new PlaylistRow(playlist));
            }

            tablePlaylists.getSelectionModel().clearSelection();
            tablePlaylists.getItems().setAll(rows);
            showPlaylistSongs(List.of());

            for (PlaylistRow row : rows) {
                if (row.playlist.getPlaylistId() == selectedId) {
                    tablePlaylists.getSelectionModel().select(row);
                    break;
                }
            }
        } catch (java.sql.SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load playlists: " + e.getMessage())
                    .showAndWait();
        }
    }


    /*private String getPlaylistTime(List<Song> songs) //for time playlist collumn
    {
        long totalSeconds = 0;

        // Add the duration of each song in seconds.
        for (Song song : songs) {
            totalSeconds += toSeconds(song.getTime());
        }

        // Convert the total back to minutes and seconds.
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format(Locale.ROOT, "%d:%02d", minutes, seconds);
    }*/

    // Middle: Songs in the selected playlist

    @FXML
    private void clickMoveSongUp() {
        movePlaylistSong(-1);
    }

    @FXML
    private void clickMoveSongDown() {
        movePlaylistSong(1);
    }

    @FXML
    private void clickRemoveSongFromPlaylist() {
        PlaylistRow playlist = tablePlaylists.getSelectionModel().getSelectedItem();
        int index = listPlaylistSongs.getSelectionModel().getSelectedIndex();

        // Remove a song only when both selections are valid.
        if (playlist == null || index < 0 || index >= playlist.songs.size()) {
            return;
        }

        Song song = playlist.songs.get(index);

        try {
            playlistManager.deleteSongFromPlaylist(playlist.playlist.getPlaylistId(), song.getId());
            playlist.songs.remove(index);
        } catch (java.sql.SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Could not remove the song: " + e.getMessage())
                    .showAndWait();
            return;
        }
        showPlaylistSongs(playlist.songs);

        // Update the song count and total duration in the playlist table.
        tablePlaylists.refresh();
    }

    @FXML
    private void clickAddSongToPlaylist() {
        PlaylistRow playlist = tablePlaylists.getSelectionModel().getSelectedItem();
        Song song = tableSongs.getSelectionModel().getSelectedItem();

        if (playlist == null || song == null) {
            new Alert(Alert.AlertType.WARNING, "Select a playlist and a song.")
                    .showAndWait();
            return;
        }

        // Add the song to the selected playlist and refresh both views.
        try {
            playlistManager.addSongToPlaylist(playlist.playlist.getPlaylistId(), song.getId());
            playlist.songs.add(song);
        } catch (java.sql.SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Could not add the song: " + e.getMessage())
                    .showAndWait();
            return;
        }
        showPlaylistSongs(playlist.songs);
        tablePlaylists.refresh();
    }

    private void movePlaylistSong(int direction) {
        PlaylistRow playlist = tablePlaylists.getSelectionModel().getSelectedItem();
        int index = listPlaylistSongs.getSelectionModel().getSelectedIndex();
        int newIndex = index + direction;

        // Stop if the song cannot move in this direction.
        if (playlist == null || index < 0 || index >= playlist.songs.size()
                || newIndex < 0 || newIndex >= playlist.songs.size()) {
            return;
        }

        Song song = playlist.songs.get(index);
        Song neighbour = playlist.songs.get(newIndex);

        try {
            playlistManager.moveSongInPlaylist(
                    playlist.playlist.getPlaylistId(), song.getId(), neighbour.getId());
        } catch (java.sql.SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Could not move the song: " + e.getMessage())
                    .showAndWait();
            return;
        }

        // Refresh the list after the database saves the move.
        java.util.Collections.swap(playlist.songs, index, newIndex);
        showPlaylistSongs(playlist.songs);
        listPlaylistSongs.getSelectionModel().select(newIndex);
    }

    private void showPlaylistSongs(List<Song> songs) {
        // Clear the titles currently shown in the middle list.
        listPlaylistSongs.getItems().clear();

        // Show the title of each song in the playlist.
        for (Song song : songs) {
            listPlaylistSongs.getItems().add(song.getTitle());
        }
    }

    // Right: All songs

    @FXML
    private void clickFilter() {
        if (activeSearch.isEmpty()) {
            String search = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
            if (search.isEmpty()) {
                return;
            }

            activeSearch = search;
            btnFilter.setText("Clear");
        } else {
            activeSearch = "";
            txtSearch.clear();
            btnFilter.setText("Filter");
        }

        refreshSongTable();
    }

    @FXML
    private void clickNewSong() {
        // A new song has no existing song to edit.
        openSongForm(null);
    }

    @FXML
    private void clickEditSong() {
        Song selectedSong = tableSongs.getSelectionModel().getSelectedItem();

        if (selectedSong == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a song to edit.")
                    .showAndWait();
            return;
        }

        openSongForm(selectedSong);
    }

    @FXML
    private void clickDeleteSong() {
        Song selectedSong = tableSongs.getSelectionModel().getSelectedItem();

        if (selectedSong == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a song to delete.")
                    .showAndWait();
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete \"" + selectedSong.getTitle() + "\"?",
                ButtonType.OK,
                ButtonType.CANCEL
        );
        confirmation.setTitle("Delete Song");
        confirmation.setHeaderText(null);
        confirmation.initOwner(tableSongs.getScene().getWindow());

        // Remove the song only after the user confirms.
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try
            {
                songManager.deleteSong(selectedSong.getId());
            }
            catch (Exception e)
            {
                new Alert(Alert.AlertType.ERROR, "Could not delete the song: " + e.getMessage())
                        .showAndWait();
                return;
            }

            allSongs.remove(selectedSong);

            // Remove every occurrence of the song from all playlists.
            // Remove the deleted song from every playlist by its database ID.
            for (PlaylistRow playlist : tablePlaylists.getItems()) {
                playlist.songs.removeIf(song -> song.getId() == selectedSong.getId());
            }

            // Release the loaded song so it cannot be resumed after deletion.
            if (musicManager.getCurrentSong() != null && musicManager.getCurrentSong().getId() == selectedSong.getId()) {
                if (player != null) {
                    player.dispose();
                    player = null;
                }

                musicManager.clearCurrentSong();
                btnPlay.setText("▶");
                lblNowPlayingTitle.setText("No song selected");
                lblNowPlayingArtist.setText("Unknown artist");
                lblElapsedTime.setText("0:00");
                lblTotalTime.setText("0:00");
                sliderPlayback.setValue(0);
            }

            // Refresh the song table, the selected playlist and its totals.
            refreshSongTable();
            PlaylistRow selectedPlaylist = tablePlaylists.getSelectionModel().getSelectedItem();
            showPlaylistSongs(selectedPlaylist == null ? List.of() : selectedPlaylist.songs);
            tablePlaylists.refresh();
        }
    }

    private void openSongForm(Song originalSong) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sea/mytunes/SongForm.fxml"));

            Stage formStage = new Stage();
            formStage.setScene(new Scene(loader.load()));
            formStage.initOwner(tableSongs.getScene().getWindow());
            formStage.initModality(Modality.WINDOW_MODAL);

            SongFormController formController = loader.getController();

            if (originalSong == null) {
                formStage.setTitle("New Song");
            } else {
                formStage.setTitle("Edit Song");
                formController.fillForm(originalSong);
            }

            // Wait until the user saves or closes the form.
            formStage.showAndWait();

            Song savedSong = formController.getSavedSong();
            if (savedSong == null) {
                return;
            }

            // Update the full list before refreshing the visible rows.
            if (originalSong == null) {
                try
                {
                    songManager.addSong(savedSong);
                }
                catch (Exception e)
                {
                    new Alert(Alert.AlertType.ERROR, "Could not save the song: " + e.getMessage())
                            .showAndWait();
                    return;
                }

                loadSongsFromDatabase();
                return;
            } else {
                savedSong.setId(originalSong.getId());

                try
                {
                    songManager.editSong(savedSong);
                }
                catch (Exception e)
                {
                    new Alert(Alert.AlertType.ERROR, "Could not update the song: " + e.getMessage())
                            .showAndWait();
                    return;
                }

                int originalIndex = allSongs.indexOf(originalSong);
                allSongs.set(originalIndex, savedSong);

                // Keep playlist entries linked to the updated song.
                for (PlaylistRow playlist : tablePlaylists.getItems()) {
                    playlist.songs.replaceAll(song -> song == originalSong ? savedSong : song);
                }

                musicManager.updateCurrentSongReference(savedSong);

                PlaylistRow selectedPlaylist = tablePlaylists.getSelectionModel().getSelectedItem();
                showPlaylistSongs(selectedPlaylist == null ? List.of() : selectedPlaylist.songs);
                tablePlaylists.refresh();
            }

            refreshSongTable();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open the song form.")
                    .showAndWait();
        }
    }

    private void loadSongsFromDatabase()
    {
        try
        {
            List<Song> savedSongs = songManager.getAllSongs();
            allSongs.clear();
            allSongs.addAll(savedSongs);
            refreshSongTable();
        }
        catch (java.sql.SQLException e)
        {
            new Alert(Alert.AlertType.ERROR, "Could not load songs: " + e.getMessage())
                    .showAndWait();
        }
    }


    private void refreshSongTable() {

        try {
            List<Song> visible = activeSearch.isEmpty() ? allSongs : songManager.searchSongs(activeSearch);
            tableSongs.getItems().setAll(visible);
            tableSongs.sort();
        } catch (java.sql.SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Coudl not search songs: " + e.getMessage()).showAndWait();
        }
    }
        /*// Rebuild the visible rows from the full list.
        tableSongs.getItems().clear();

        for (Song song : allSongs) {
            String title = song.getTitle().toLowerCase(Locale.ROOT);
            String artist = song.getArtist().toLowerCase(Locale.ROOT);

            if (activeSearch.isEmpty()
                    || title.contains(activeSearch)
                    || artist.contains(activeSearch)) {
                tableSongs.getItems().add(song);
            }
        }

        // Keep the sort chosen through the table headers.
        tableSongs.sort();
    }*/

    // Shared duration helper

    private long toSeconds(String time) {
        // Split a duration like "2:30" into minutes and seconds.
        String[] parts = time.split(":");
        long minutes = Long.parseLong(parts[0]);
        long seconds = Long.parseLong(parts[1]);

        return minutes * 60 + seconds;
    }
}