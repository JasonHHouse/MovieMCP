package com.example.moviemcp.controller;

import com.example.moviemcp.mcp.McpServerHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mcp")
public class McpController {

    @Autowired
    private McpServerHandler mcpHandler;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/rpc")
    public ResponseEntity<JsonNode> handleMcpRequest(@RequestBody JsonNode request) {
        String method = request.get("method").asText();
        JsonNode params = request.get("params");
        String id = request.has("id") ? request.get("id").asText() : null;

        ObjectNode response = objectMapper.createObjectNode();
        response.put("jsonrpc", "2.0");
        if (id != null) {
            response.put("id", id);
        }

        try {
            switch (method) {
                case "tools/list":
                    response.set("result", mcpHandler.listTools());
                    break;
                    
                case "tools/call":
                    String toolName = params.get("name").asText();
                    JsonNode arguments = params.get("arguments");
                    response.set("result", mcpHandler.callTool(toolName, arguments));
                    break;
                    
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
                    
                default:
                    ObjectNode error = objectMapper.createObjectNode();
                    error.put("code", -32601);
                    error.put("message", "Method not found: " + method);
                    response.set("error", error);
            }
        } catch (Exception e) {
            ObjectNode error = objectMapper.createObjectNode();
            error.put("code", -32603);
            error.put("message", "Internal error: " + e.getMessage());
            response.set("error", error);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Movie MCP Server is running");
    }
}