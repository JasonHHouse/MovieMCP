package com.example.moviemcp.service;

import com.example.moviemcp.model.Movie;
import com.example.moviemcp.model.MovieSearchResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class MovieService {

    private final WebClient webClient;
    private final String apiKey;

    public MovieService(@Value("${movie.api.tmdb.base-url}") String baseUrl,
                       @Value("${movie.api.tmdb.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public MovieSearchResponse searchMovies(String query, Integer page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("api_key", apiKey)
                        .queryParam("query", query)
                        .queryParam("page", page != null ? page : 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieSearchResponse.class)
                .block();
    }

    public Movie getMovieDetails(Long movieId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/{id}")
                        .queryParam("api_key", apiKey)
                        .build(movieId))
                .retrieve()
                .bodyToMono(Movie.class)
                .block();
    }

    public MovieSearchResponse getPopularMovies(Integer page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/popular")
                        .queryParam("api_key", apiKey)
                        .queryParam("page", page != null ? page : 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieSearchResponse.class)
                .block();
    }

    public MovieSearchResponse getNowPlayingMovies(Integer page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/now_playing")
                        .queryParam("api_key", apiKey)
                        .queryParam("page", page != null ? page : 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieSearchResponse.class)
                .block();
    }

    public MovieSearchResponse getUpcomingMovies(Integer page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/upcoming")
                        .queryParam("api_key", apiKey)
                        .queryParam("page", page != null ? page : 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieSearchResponse.class)
                .block();
    }
}