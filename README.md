# Medverse Java SDK

A Java client for the Medverse API. It needs Java 11 or later and has no dependencies.

## API Documentation

For the underlying REST API, endpoints and authentication, see the official documentation:

- API guide: https://docs.medverse.com/developers/api/
- Outbound webhooks: https://docs.medverse.com/developers/outbound-webhooks/

## Features

- Posts: Create posts, comments and nested responses, with tags, polls, AMAs, links and media. Vote and delete.
- Blog Articles: List and read published articles.
- Group Messages: Send a message to a group you belong to.
- Outbound Webhooks: Create, update and delete endpoints, read deliveries and rotate the secret.
- Account: Your username, your communities, and revoking the token.
- Error Handling: Non-success responses throw an error with the HTTP status and the raw response body.

## Medical Information

This SDK is for posts, articles, group messages and webhooks on Medverse. It does not give medical advice and does not read or store medical records.

- Do not send names, contact details, images or health information that could identify a patient.
- Do not use it for diagnosis, treatment, prescriptions or emergencies.
- What you publish must follow the laws and professional rules that apply to you.

## API Token

Create a token in your account settings, as shown in https://docs.medverse.com/developers/create-api-token/. The API needs an active paid membership. Keep the token on your server, never in a browser or an app.

## Installation

```xml
<dependency>
  <groupId>com.medverse</groupId>
  <artifactId>medverse_java</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Quick Start

### Initialize the Client

```java
import medverse.*;
import medverse.schemas.*;

MedverseClient client = MedverseClient.createClient(System.getenv("MEDVERSE_API_TOKEN"), null);
```

### Create a Post

```java
CreateMicropostRequest request = new CreateMicropostRequest();
request.title = "New findings";
request.body = "Our study is published.";
request.tags = List.of("research");
Created post = client.micropost.create(request);
System.out.println(post.publicId + " " + post.link);
```

### Comment, Vote and Delete

```java
CreateMicropostRequest comment = new CreateMicropostRequest();
comment.body = "Thank you all.";
comment.parentMicropostPublicId = post.publicId;
client.micropost.create(comment);
client.micropost.vote(post.publicId);
client.micropost.delete(post.publicId);
```

### Read the Blog

```java
Page<PublishedBlog> published = client.blog.list(null, null, "EN", null, 10);
PublishedBlog article = client.blog.get(published.list.get(0).slug);
```

### Receive Webhooks

```java
CreateWebhookRequest hook = new CreateWebhookRequest();
hook.name = "My server";
hook.url = "https://example.com/webhooks";
hook.eventTypes = List.of("COMMENT_CREATED");
System.out.println(client.webhook.create(hook).secret);
```

Store the secret when it is created. Later reads leave it out.

## Error Handling

```java
try {
    client.account.me();
} catch (MedverseApiError e) {
    System.err.println(e.getStatus() + " " + e.getMessage() + " " + e.getBody());
}
```

`401` means the token is not valid, `402` means there is no active paid membership, `422` means a field is not accepted, and `429` means too many requests.

## Rate Limits

Each token may send 60 requests per minute.

## Tests

```bash
mvn test
```

The tests use a local mock and send nothing to Medverse. Set `MEDVERSE_TEST_TOKEN` to also run one live test, which only reads your username.

## License

MIT
