Elasticsearch Course Search
A Spring Boot application that indexes and searches course documents in Elasticsearch, with support for filtering, pagination, sorting, autocomplete, and fuzzy search.
Prerequisites

Java 17
Docker and Docker Compose
Curl or Postman for testing

Setup Instructions
1. Start Elasticsearch

## Run the Elasticsearch container: `docker compose up -d`


Verify Elasticsearch is running:curl http://localhost:9200

Expected output:{
"name": "...",
"cluster_name": "docker-cluster",
"version": {
"number": "8.13.0",
...
},
...
}



2. Build and Run the Application

Clone the repository:git clone <repository-url>
cd elasticsearch-course-search


## Build the project: `mvn clean install`


## Run the application: `mvn spring-boot:run`



3.  Index Sample Data

The application automatically indexes sample-courses.json at startup using the DataInitializer component.
Verify the data in Elasticsearch:curl -X GET "localhost:9200/courses/_count?pretty"

Expected output: {"count": 50, ...}

4. API Usage
   Search Endpoint

Endpoint: GET /api/search
Parameters:
q: Search keyword (optional)
minAge, maxAge: Age range (optional)
category: Course category (e.g., Math, Science)
type: Course type (ONE_TIME, COURSE, CLUB)
minPrice, maxPrice: Price range
startDate: ISO-8601 date (e.g., 2025-06-01T00:00:00Z)
sort: Sort order (upcoming, priceAsc, priceDesc, default: upcoming)
page: Page number (default: 0)
size: Page size (default: 10)


## Example:curl => 
`curl --location 'localhost:8080/api/search?q=Introduction&minAge=11&maxAge=14&category=Math&type=COURSE&sort=priceAsc&page=0&startDate=2025-06-10T15%3A00%3A00Z&size=5'` 

Response:{
"total": 2,
"courses": [
{
"id": "course_1",
"title": "Introduction to Algebra",
"category": "Math",
"price": 199.99,
"nextSessionDate": "2025-06-10T15:00:00Z",
...
},
...
]
}



Autocomplete Endpoint

Endpoint: GET /api/search/suggest
Parameters:
q: Partial title for suggestions


## Example:curl 
`curl --location 'localhost:8080/api/search/suggest?q=intro'`

Response:{["Physics for Beginners", "Physics of Flight"]}

7. Video Demo
   A 3–5 minute screen recording is included, showing:

Elasticsearch running (docker-compose up -d)
Application starting (mvn spring-boot:run)
Sample data indexing (verify with curl http://localhost:9200/courses/_count)
/api/search endpoint with filters, pagination, and sorting
/api/search/suggest endpoint for autocomplete
Fuzzy search with a typo (e.g., "algreba")

