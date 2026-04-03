# Social Media Project

This project is a Spring Boot-based social media application that allows users to create profiles (Members), publish Posts, and interact with those posts through Comments.

## Features

- **Members**: Create, retrieve, update, and delete member profiles.
- **Posts**: Create posts, retrieve all posts, and search for posts by message content.
- **Comments**: Add comments to posts, reply to existing comments, and update or delete comments.

## Dependencies

The project is built using **Java 17** and **Maven**. Key dependencies include:

- **Spring Boot 4.1.0-SNAPSHOT**: Core framework for web and data access.
- **Spring Data JPA**: For ORM and database interactions.
- **PostgreSQL**: Database driver for production environments.
- **Lombok**: To reduce boilerplate code (getters, setters, builders).
- **Jackson 3.1.0**: For JSON serialization and deserialization.
- **JUnit 5 & Mockito**: For unit and integration testing.

## How to Run

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL (configured in `src/main/resources/application.yaml`)

### Running the Application

1. Clone the repository.
2. Configure your database settings in `src/main/resources/application.yaml` or `src/main/resources/application-local.yaml`.
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   The server will start on `http://localhost:8080` (default).

### Running Tests

To execute the unit tests:
```bash
mvn test
```

## API Endpoints

### Members
- `GET /api/v1/members`: Get all members.
- `GET /api/v1/members/{id}`: Get member by ID.
- `POST /api/v1/members`: Create a new member.
- `PUT /api/v1/members/{id}`: Update an existing member.
- `DELETE /api/v1/members/{id}`: Delete a member.

### Posts
- `GET /api/v1/posts`: Get all posts.
- `GET /api/v1/posts/{id}`: Get post by ID.
- `GET /api/v1/posts/member/{memberId}?take={n}`: Get posts by member ID with optional limit (default 10).
- `POST /api/v1/posts`: Create a new post.
- `POST /api/v1/posts/search`: Search posts by message content.
- `PUT /api/v1/posts/{id}`: Update a post.
- `DELETE /api/v1/posts/{id}`: Delete a post.

### Comments
- `GET /api/v1/comments`: Get all comments.
- `GET /api/v1/comments/{id}`: Get comment by ID.
- `POST /api/v1/comments`: Create a new comment.
- `POST /api/v1/comments/{id}/reply`: Reply to an existing comment.
- `PUT /api/v1/comments/{id}`: Update a comment.
- `DELETE /api/v1/comments/{id}`: Delete a comment.

## Sample Postman Collection

You can import the following JSON into Postman to get started with the API:

```json
{
	"info": {
		"name": "Social Media API",
		"schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
	},
	"item": [
		{
			"name": "Members",
			"item": [
				{
					"name": "Get All Members",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/members"
					}
				},
				{
					"name": "Get Member by ID",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/members/1"
					}
				},
				{
					"name": "Create Member",
					"request": {
						"method": "POST",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"name\": \"John Doe\",\n    \"email\": \"john.doe@example.com\"\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/members"
					}
				},
				{
					"name": "Update Member",
					"request": {
						"method": "PUT",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"name\": \"John Updated\",\n    \"email\": \"john.updated@example.com\"\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/members/1"
					}
				},
				{
					"name": "Delete Member",
					"request": {
						"method": "DELETE",
						"header": [],
						"url": "http://localhost:8080/api/v1/members/1"
					}
				}
			]
		},
		{
			"name": "Posts",
			"item": [
				{
					"name": "Get All Posts",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/posts"
					}
				},
				{
					"name": "Get Post by ID",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/posts/1"
					}
				},
				{
					"name": "Get Posts by Member ID",
					"request": {
						"method": "GET",
						"header": [],
						"url": {
							"raw": "http://localhost:8080/api/v1/posts/member/1?take=5",
							"protocol": "http",
							"host": [
								"localhost"
							],
							"port": "8080",
							"path": [
								"api",
								"v1",
								"posts",
								"member",
								"1"
							],
							"query": [
								{
									"key": "take",
									"value": "5"
								}
							]
						}
					}
				},
				{
					"name": "Search Posts",
					"request": {
						"method": "POST",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"searchKey\": \"Hello\"\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/posts/search"
					}
				},
				{
					"name": "Create Post",
					"request": {
						"method": "POST",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"message\": \"Hello, world!\",\n    \"memberId\": 1\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/posts"
					}
				},
				{
					"name": "Update Post",
					"request": {
						"method": "PUT",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"message\": \"Updated post message\",\n    \"memberId\": 1\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/posts/1"
					}
				},
				{
					"name": "Delete Post",
					"request": {
						"method": "DELETE",
						"header": [],
						"url": "http://localhost:8080/api/v1/posts/1"
					}
				}
			]
		},
		{
			"name": "Comments",
			"item": [
				{
					"name": "Get All Comments",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/comments"
					}
				},
				{
					"name": "Get Comment by ID",
					"request": {
						"method": "GET",
						"header": [],
						"url": "http://localhost:8080/api/v1/comments/1"
					}
				},
				{
					"name": "Create Comment",
					"request": {
						"method": "POST",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"message\": \"Great post!\",\n    \"memberId\": 1,\n    \"postId\": 1\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/comments"
					}
				},
				{
					"name": "Reply to Comment",
					"request": {
						"method": "POST",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"message\": \"I agree!\",\n    \"memberId\": 1,\n    \"postId\": 1\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/comments/1/reply"
					}
				},
				{
					"name": "Update Comment",
					"request": {
						"method": "PUT",
						"header": [],
						"body": {
							"mode": "raw",
							"raw": "{\n    \"message\": \"Updated comment message\",\n    \"memberId\": 1,\n    \"postId\": 1\n}",
							"options": {
								"raw": {
									"language": "json"
								}
							}
						},
						"url": "http://localhost:8080/api/v1/comments/1"
					}
				},
				{
					"name": "Delete Comment",
					"request": {
						"method": "DELETE",
						"header": [],
						"url": "http://localhost:8080/api/v1/comments/1"
					}
				}
			]
		}
	]
}
```
