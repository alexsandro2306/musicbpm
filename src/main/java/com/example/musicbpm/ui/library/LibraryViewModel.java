package com.example.musicbpm.ui.library;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.musicbpm.data.database.MusicTrack;
import com.example.musicbpm.data.repository.MusicRepository;

import java.util.List;

/**
 * ViewModel for the Library screen.
 * Manages music track list, search, filtering, and sorting.
 */
public class LibraryViewModel extends AndroidViewModel {

    private MusicRepository repository;
    private LiveData<List<MusicTrack>> allTracks;
    private MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private MutableLiveData<String> sortMode = new MutableLiveData<>("date"); // date, title, bpm, artist
    private MutableLiveData<String> filterPlatform = new MutableLiveData<>(null);
    private MutableLiveData<Integer[]> bpmRange = new MutableLiveData<>(new Integer[]{40, 220});

    private LiveData<List<MusicTrack>> displayedTracks;

    public LibraryViewModel(@NonNull Application application) {
        super(application);
        repository = new MusicRepository(application);
        allTracks = repository.getAllTracks();

        // Setup reactive track list based on search and sort
        setupDisplayedTracks();
    }

    private void setupDisplayedTracks() {
        displayedTracks = Transformations.switchMap(sortMode, mode -> {
            if ("title".equals(mode)) {
                return repository.getTracksSortedByTitle();
            } else if ("bpm".equals(mode)) {
                return repository.getTracksSortedByBpm();
            } else if ("artist".equals(mode)) {
                return repository.getTracksSortedByArtist();
            } else {
                return repository.getAllTracks();
            }
        });

        // Apply search if query exists
        displayedTracks = Transformations.switchMap(searchQuery, query -> {
            if (query != null && !query.trim().isEmpty()) {
                return repository.searchTracks(query);
            } else {
                return displayedTracks;
            }
        });
    }

    public LiveData<List<MusicTrack>> getDisplayedTracks() {
        return displayedTracks;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setSortMode(String mode) {
        sortMode.setValue(mode);
    }

    public void setFilterPlatform(String platform) {
        filterPlatform.setValue(platform);
    }

    public void setBpmRange(int min, int max) {
        bpmRange.setValue(new Integer[]{min, max});
    }

    public void deleteTrack(MusicTrack track, MusicRepository.OnOperationCompleteListener listener) {
        repository.delete(track, listener);
    }

    public void updateTrack(MusicTrack track, MusicRepository.OnOperationCompleteListener listener) {
        repository.update(track, listener);
    }

    public LiveData<Integer> getTrackCount() {
        return repository.getTrackCount();
    }
}