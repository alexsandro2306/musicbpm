package com.example.musicbpm.data.spotify;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.specification.AudioFeatures;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;
import se.michaelthelin.spotify.requests.data.tracks.GetAudioFeaturesForTrackRequest;
import se.michaelthelin.spotify.requests.data.tracks.GetTrackRequest;

import java.util.concurrent.CompletableFuture;

public class SpotifyService {

    private static final String CLIENT_ID = "c5d2a66ea01d495d94bc4a6b2428916c";
    private static final String CLIENT_SECRET = "e7bca760ced24c0ebcfbf2260f55b68e";

    private final SpotifyApi spotifyApi;
    private CompletableFuture<Void> initialization;

    public SpotifyService() {
        spotifyApi = new SpotifyApi.Builder()
                .setClientId(CLIENT_ID)
                .setClientSecret(CLIENT_SECRET)
                .build();
        initialization = refreshAccessTokenAsync();
    }

    private CompletableFuture<Void> refreshAccessTokenAsync() {
        final ClientCredentialsRequest clientCredentialsRequest = spotifyApi.clientCredentials().build();
        return clientCredentialsRequest.executeAsync().thenAccept(clientCredentials -> {
            if (clientCredentials != null) {
                spotifyApi.setAccessToken(clientCredentials.getAccessToken());
            }
        });
    }

    public CompletableFuture<Track> getTrack(String trackId) {
        return initialization.thenCompose(aVoid -> {
            GetTrackRequest getTrackRequest = spotifyApi.getTrack(trackId).build();
            return getTrackRequest.executeAsync();
        });
    }

    public CompletableFuture<AudioFeatures> getAudioFeatures(String trackId) {
        return initialization.thenCompose(aVoid -> {
            GetAudioFeaturesForTrackRequest getAudioFeaturesForTrackRequest = spotifyApi.getAudioFeaturesForTrack(trackId).build();
            return getAudioFeaturesForTrackRequest.executeAsync();
        });
    }

}
