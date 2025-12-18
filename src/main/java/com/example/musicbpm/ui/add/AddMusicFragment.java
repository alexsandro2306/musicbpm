package com.example.musicbpm.ui.add;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.musicbpm.R;
import com.example.musicbpm.data.spotify.SpotifyService;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import se.michaelthelin.spotify.model_objects.specification.AudioFeatures;
import se.michaelthelin.spotify.model_objects.specification.Track;

public class AddMusicFragment extends Fragment {

    private TextInputLayout tilLink;
    private TextInputEditText etLink;
    private Button btnFindMusic;
    private SpotifyService spotifyService;

    private ConstraintLayout trackDetailsLayout;
    private ImageView ivAlbumArt;
    private TextView tvTrackTitle;
    private TextView tvTrackArtist;
    private TextView tvTrackBpm;
    private Button btnAddToLibrary;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        spotifyService = new SpotifyService();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_music, container, false);

        initializeViews(view);
        setupListeners();

        return view;
    }

    private void initializeViews(View view) {
        tilLink = view.findViewById(R.id.til_link);
        etLink = view.findViewById(R.id.et_link);
        btnFindMusic = view.findViewById(R.id.btn_find_music);

        trackDetailsLayout = view.findViewById(R.id.track_details_layout);
        ivAlbumArt = view.findViewById(R.id.iv_album_art);
        tvTrackTitle = view.findViewById(R.id.tv_track_title);
        tvTrackArtist = view.findViewById(R.id.tv_track_artist);
        tvTrackBpm = view.findViewById(R.id.tv_track_bpm);
        btnAddToLibrary = view.findViewById(R.id.btn_add_to_library);
    }

    private void setupListeners() {
        btnFindMusic.setOnClickListener(v -> {
            String link = etLink.getText().toString().trim();
            if (link.isEmpty()) {
                tilLink.setError("Please enter a link");
                return;
            }
            tilLink.setError(null);
            findMusicFromLink(link);
        });

        btnAddToLibrary.setOnClickListener(v -> {
            // TODO: Implement logic to save the track to the local database
            Toast.makeText(getContext(), "Track added to library (simulation)!", Toast.LENGTH_SHORT).show();
        });
    }

    private void findMusicFromLink(String link) {
        if (link.contains("spotify.com")) {
            handleSpotifyLink(link);
        } else if (link.contains("youtube.com") || link.contains("youtu.be")) {
            handleYouTubeLink(link);
        } else {
            Toast.makeText(getContext(), "Invalid link. Please use a Spotify or YouTube link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSpotifyLink(String url) {
        String trackId = extractSpotifyTrackId(url);
        if (trackId != null) {
            CompletableFuture<Track> trackFuture = spotifyService.getTrack(trackId);
            CompletableFuture<AudioFeatures> audioFeaturesFuture = spotifyService.getAudioFeatures(trackId);

            trackFuture.thenCombine(audioFeaturesFuture, (track, audioFeatures) -> {
                if (track != null && audioFeatures != null) {
                    requireActivity().runOnUiThread(() -> {
                        updateUiWithTrackDetails(track, audioFeatures);
                    });
                }
                return null;
            }).exceptionally(throwable -> {
                throwable.printStackTrace(); // This will print the detailed error
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Error finding Spotify track. Check Logcat for details.", Toast.LENGTH_LONG).show();
                });
                return null;
            });
        } else {
            Toast.makeText(getContext(), "Invalid Spotify track link", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleYouTubeLink(String url) {
        // TODO: Implement YouTube API integration to get track details.
        Toast.makeText(getContext(), "YouTube link detected. Feature coming soon!", Toast.LENGTH_SHORT).show();
        etLink.setText("");
    }

    private void updateUiWithTrackDetails(Track track, AudioFeatures audioFeatures) {
        trackDetailsLayout.setVisibility(View.VISIBLE);
        tvTrackTitle.setText(track.getName());
        tvTrackArtist.setText(track.getArtists()[0].getName());
        tvTrackBpm.setText(String.format("%.0f BPM", audioFeatures.getTempo()));

        if (track.getAlbum().getImages().length > 0) {
            Glide.with(this)
                .load(track.getAlbum().getImages()[0].getUrl())
                .into(ivAlbumArt);
        }
    }

    private String extractSpotifyTrackId(String url) {
        Pattern pattern = Pattern.compile("track/([a-zA-Z0-9]+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
