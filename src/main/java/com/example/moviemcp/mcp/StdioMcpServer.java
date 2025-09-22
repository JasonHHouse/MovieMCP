package com.example.moviemcp.mcp;

import com.example.moviemcp.service.MovieService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StdioMcpServer implements CommandLineRunner {

    @Autowired
    private MovieService movieService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules();

    @Override
    public void run(String... args) throws Exception {
        if (args.length > 0 && "--mcp".equals(args[0])) {
            startMcpServer();
            System.exit(0);
        }
    }

    private void startMcpServer() {
        Scanner scanner = new Scanner(System.in);
        
        while (scanner.hasNextLine()) {
            try {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) continue;
                
                JsonNode request = objectMapper.readTree(line);
                String method = request.get("method").asText();
                JsonNode params = request.has("params") ? request.get("params") : objectMapper.createObjectNode();
                String id = request.has("id") ? request.get("id").asText() : null;

                ObjectNode response = objectMapper.createObjectNode();
                response.put("jsonrpc", "2.0");
                if (id != null) {
                    response.put("id", id);
                }

                switch (method) {
                    case "initialize":
                        ObjectNode initResult = objectMapper.createObjectNode();
                        initResult.put("protocolVersion", "2024-11-05");
                        ObjectNode capabilities = objectMapper.createObjectNode();
                        capabilities.put("tools", true);
                        initResult.set("capabilities", capabilities);
                        
                        ObjectNode serverInfo = objectMapper.createObjectNode();
                        serverInfo.put("name", "Movie MCP Server");
                        serverInfo.put("version", "1.0.0");
                        initResult.set("serverInfo", serverInfo);
                        
                        response.set("result", initResult);
                        break;
                        
                    case "tools/list":
                        response.set("result", createToolsList());
                        break;
                        
                    case "tools/call":
                        String toolName = params.get("name").asText();
                        JsonNode arguments = params.get("arguments");
                        response.set("result", callTool(toolName, arguments));
                        break;
                        
                    default:
                        ObjectNode error = objectMapper.createObjectNode();
                        error.put("code", -32601);
                        error.put("message", "Method not found: " + method);
                        response.set("error", error);
                }

                try {
                    System.out.println(objectMapper.writeValueAsString(response));
                } catch (Exception ex) {
                    System.out.println("{\"jsonrpc\":\"2.0\",\"error\":{\"code\":-32603,\"message\":\"Serialization error\"}}");
                }
                System.out.flush();
                
            } catch (Exception e) {
                ObjectNode errorResponse = objectMapper.createObjectNode();
                errorResponse.put("jsonrpc", "2.0");
                ObjectNode error = objectMapper.createObjectNode();
                error.put("code", -32603);
                error.put("message", "Internal error: " + e.getMessage());
                errorResponse.set("error", error);
                
                try {
                    System.out.println(objectMapper.writeValueAsString(errorResponse));
                } catch (Exception ex) {
                    System.out.println("{\"jsonrpc\":\"2.0\",\"error\":{\"code\":-32603,\"message\":\"Fatal error\"}}");
                }
                System.out.flush();
            }
        }
    }

    private ObjectNode createToolsList() {
        ObjectNode result = objectMapper.createObjectNode();
        ArrayNode tools = objectMapper.createArrayNode();

        // Search movies tool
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

        // Get movie details tool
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

        result.set("tools", tools);
        return result;
    }

    private ObjectNode callTool(String toolName, JsonNode arguments) {
        ObjectNode result = objectMapper.createObjectNode();
        ArrayNode content = objectMapper.createArrayNode();
        
        try {
            switch (toolName) {
                case "search_movies":
                    String query = arguments.get("query").asText();
                    Integer page = arguments.has("page") ? arguments.get("page").asInt() : 1;
                    var searchResult = movieService.searchMovies(query, page);
                    
                    ObjectNode textContent = objectMapper.createObjectNode();
                    textContent.put("type", "text");
                    try {
                        textContent.put("text", objectMapper.writeValueAsString(searchResult));
                    } catch (Exception e) {
                        textContent.put("text", "Error serializing search result: " + e.getMessage());
                    }
                    content.add(textContent);
                    break;
                    
                case "get_movie_details":
                    Long movieId = arguments.get("movieId").asLong();
                    var movieDetails = movieService.getMovieDetails(movieId);
                    
                    ObjectNode detailsContent = objectMapper.createObjectNode();
                    detailsContent.put("type", "text");
                    try {
                        detailsContent.put("text", objectMapper.writeValueAsString(movieDetails));
                    } catch (Exception e) {
                        detailsContent.put("text", "Error serializing movie details: " + e.getMessage());
                    }
                    content.add(detailsContent);
                    break;
                    
                default:
                    ObjectNode errorContent = objectMapper.createObjectNode();
                    errorContent.put("type", "text");
                    errorContent.put("text", "Unknown tool: " + toolName);
                    content.add(errorContent);
                    break;
            }
        } catch (Exception e) {
            ObjectNode errorContent = objectMapper.createObjectNode();
            errorContent.put("type", "text");
            errorContent.put("text", "Error executing tool: " + e.getMessage());
            content.add(errorContent);
        }
        
        result.set("content", content);
        return result;
    }
}