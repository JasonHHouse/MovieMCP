# Movie MCP Server

A Model Context Protocol (MCP) server that provides movie information through The Movie Database (TMDB) API integration.

## Features

- **Movie Search**: Search for movies by title
- **Movie Details**: Get detailed information about specific movies
- **Popular Movies**: Retrieve currently popular movies
- **Now Playing**: Get movies currently in theaters
- **Upcoming Movies**: Find upcoming movie releases

## Setup

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- TMDB API key (free registration at https://www.themoviedb.org/settings/api)

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd MovieMCP
```

2. Set your TMDB API key as an environment variable:

**macOS/Linux:**
```bash
export TMDB_API_KEY="your_real_key_here"
```

**Windows:**
```powershell
$env:TMDB_API_KEY = "your_real_key_here"
```

Or update the `application.yml` file with your API key.

3. Build and run the application:
```bash
mvn spring-boot:run
```

The server will start on port 8080.

## MCP Integration

This server implements the Model Context Protocol and can be used with MCP-compatible clients like Claude Desktop.

### Available Tools

#### search_movies
Search for movies by title.

**Parameters:**
- `query` (string, required): Movie title to search for
- `page` (integer, optional): Page number (default: 1)

#### get_movie_details
Get detailed information about a specific movie.

**Parameters:**
- `movieId` (integer, required): Movie ID from TMDB

### Using with Claude Desktop

1. **Build the JAR file:**
```bash
mvn clean package -DskipTests
```

2. **Configure Claude Desktop** by adding this to your `claude_desktop_config.json` file:

**macOS:** `~/Library/Application Support/Claude/claude_desktop_config.json`
**Windows:** `%APPDATA%/Claude/claude_desktop_config.json`

```json
{
  "mcpServers": {
    "movie-server": {
      "command": "java",
      "args": [
        "-jar", 
        "/path/to/your/MovieMCP/target/movie-mcp-server-1.0.0.jar",
        "--mcp"
      ],
      "env": {
        "TMDB_API_KEY": "your-tmdb-api-key-here"
      }
    }
  }
}
```

3. **Restart Claude Desktop** completely (quit and reopen)

4. **Test the connection** - You should see movie tools available in Claude

### Direct MCP Testing

You can test the MCP server directly using command line:

```bash
# Test initialization
echo '{"jsonrpc":"2.0","id":"1","method":"initialize","params":{}}' | java -jar target/movie-mcp-server-1.0.0.jar --mcp

# Test listing tools
echo '{"jsonrpc":"2.0","id":"2","method":"tools/list","params":{}}' | java -jar target/movie-mcp-server-1.0.0.jar --mcp

# Test movie search
echo '{"jsonrpc":"2.0","id":"3","method":"tools/call","params":{"name":"search_movies","arguments":{"query":"The Matrix"}}}' | java -jar target/movie-mcp-server-1.0.0.jar --mcp
```

## API Endpoints

- `POST /mcp/rpc` - MCP JSON-RPC endpoint
- `GET /mcp/health` - Health check endpoint

## Configuration

Configuration is managed through `application.yml`:

```yaml
movie:
  api:
    tmdb:
      base-url: https://api.themoviedb.org/3
      api-key: ${TMDB_API_KEY:your-api-key-here}
```

## Development

### Running Tests
```bash
mvn test
```

### Building
```bash
mvn clean package
```

## License

This project is licensed under the MIT License.