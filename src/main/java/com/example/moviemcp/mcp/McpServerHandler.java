package com.example.moviemcp.mcp;

import com.example.moviemcp.service.MovieService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class McpServerHandler {

    @Autowired
    private MovieService movieService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules();

    public ObjectNode listTools() {
        ObjectNode response = objectMapper.createObjectNode();
        ArrayNode tools = objectMapper.createArrayNode();

        ObjectNode searchTool = objectMapper.createObjectNode();
        searchTool.put("name", "search_movies");
        searchTool.put("description", "Search for movies by title");
        
        ObjectNode searchSchema = objectMapper.createObjectNode();
        searchSchema.put("type", "object");
        ObjectNode searchProperties = objectMapper.createObjectNode();
        
        ObjectNode queryProp = objectMapper.createObjectNode();
        queryProp.put("type", "string");
        queryProp.put("description", "Movie title to search for");
        searchProperties.set("query", queryProp);
        
        ObjectNode pageProp = objectMapper.createObjectNode();
        pageProp.put("type", "integer");
        pageProp.put("description", "Page number (optional, default: 1)");
        searchProperties.set("page", pageProp);
        
        searchSchema.set("properties", searchProperties);
        ArrayNode required = objectMapper.createArrayNode();
        required.add("query");
        searchSchema.set("required", required);
        
        ObjectNode searchInputSchema = objectMapper.createObjectNode();
        searchInputSchema.set("schema", searchSchema);
        searchTool.set("inputSchema", searchInputSchema);
        
        tools.add(searchTool);

        ObjectNode detailsTool = objectMapper.createObjectNode();
        detailsTool.put("name", "get_movie_details");
        detailsTool.put("description", "Get detailed information about a specific movie");
        
        ObjectNode detailsSchema = objectMapper.createObjectNode();
        detailsSchema.put("type", "object");
        ObjectNode detailsProperties = objectMapper.createObjectNode();
        
        ObjectNode idProp = objectMapper.createObjectNode();
        idProp.put("type", "integer");
        idProp.put("description", "Movie ID from TMDB");
        detailsProperties.set("movieId", idProp);
        
        detailsSchema.set("properties", detailsProperties);
        ArrayNode detailsRequired = objectMapper.createArrayNode();
        detailsRequired.add("movieId");
        detailsSchema.set("required", detailsRequired);
        
        ObjectNode detailsInputSchema = objectMapper.createObjectNode();
        detailsInputSchema.set("schema", detailsSchema);
        detailsTool.set("inputSchema", detailsInputSchema);
        
        tools.add(detailsTool);

        response.set("tools", tools);
        return response;
    }

    public ObjectNode callTool(String toolName, JsonNode arguments) {
        ObjectNode response = objectMapper.createObjectNode();
        
        try {
            switch (toolName) {
                case "search_movies":
                    String query = arguments.get("query").asText();
                    Integer page = arguments.has("page") ? arguments.get("page").asInt() : 1;
                    var searchResult = movieService.searchMovies(query, page);
                    response.set("content", objectMapper.valueToTree(searchResult));
                    break;
                    
                case "get_movie_details":
                    Long movieId = arguments.get("movieId").asLong();
                    var movieDetails = movieService.getMovieDetails(movieId);
                    response.set("content", objectMapper.valueToTree(movieDetails));
                    break;
                    
                default:
                    response.put("error", "Unknown tool: " + toolName);
                    break;
            }
        } catch (Exception e) {
            response.put("error", "Error executing tool: " + e.getMessage());
        }
        
        return response;
    }
}