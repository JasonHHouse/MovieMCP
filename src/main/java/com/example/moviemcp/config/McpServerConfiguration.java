package com.example.moviemcp.config;

import com.example.moviemcp.service.MovieService;
import com.example.moviemcp.tools.MovieSearchTool;
import com.example.moviemcp.tools.MovieDetailsTool;
import io.github.modelcontextprotocol.java.McpServer;
import io.github.modelcontextprotocol.java.McpServerFeatures;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfiguration {

    @Autowired
    private MovieService movieService;

    @Bean
    public McpServer mcpServer() {
        var movieSearchTool = new MovieSearchTool(movieService);
        var movieDetailsTool = new MovieDetailsTool(movieService);

        var features = McpServerFeatures.builder()
            .withSyncToolSpecification(movieSearchTool.getToolSpecification())
            .withSyncToolSpecification(movieDetailsTool.getToolSpecification())
            .build();

        return McpServer.builder()
            .withServerInfo("Movie MCP Server", "1.0.0")
            .withFeatures(features)
            .build();
    }
}