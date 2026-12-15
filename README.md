# DevConnect Lab 01

## Developer PATCH behavior

For `PATCH /api/v1/developers/{id}`:

- Omitted fields remain unchanged.
- Explicit JSON `null` values leave the existing field unchanged.
- Supported fields include `name`, `email`, `phoneNumber`, `bio`, `city`,
  `yearsOfExperience`, `gitHubUrl` or `githubUrl`, `linkedInUrl` or `linkedinUrl`,
  and `skills`.
- An empty `skills` array clears all skills.
- A `skills` array containing `null`, non-string values, or blank names is rejected
  with HTTP 400.

## Project PATCH behavior

For `PATCH /api/v1/projects/{id}`:

- Omitted fields remain unchanged.
- Explicit JSON `null` values leave the existing field unchanged.
- Supported fields include `title`, `description`, `ownerId`, `status`, and `skills`.
- An empty `skills` array clears all project skills.
- A `skills` array containing `null`, non-string values, or blank names is rejected
  with HTTP 400.
