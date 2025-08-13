# My2FA - Spring Boot JWT Authentication with 2FA

A complete Spring Boot 3 backend project using Java 17 that implements JWT-based authentication with optional Two-Factor Authentication (2FA) using TOTP.

## Features

- **User Registration**
  - Email and password registration
  - Optional 2FA enablement during registration
  - QR code generation for 2FA setup

- **Login**
  - Email and password authentication
  - Conditional 2FA verification flow
  - JWT token generation

- **Two-Factor Authentication**
  - TOTP (Time-based One-Time Password) implementation
  - QR code for easy setup with authenticator apps
  - Secure verification process

- **JWT-based Authentication**
  - Secure token generation and validation
  - Protected endpoints requiring authentication

## Technologies Used

- Spring Boot 3.1.0
- Spring Security
- Spring Data JPA
- H2 Database (in-memory)
- JWT (JSON Web Tokens)
- Google Authenticator for TOTP
- ZXing for QR code generation
- Lombok

## Project Structure

The project follows a standard Spring Boot application structure:

- `model` - Entity classes
- `repository` - Data access interfaces
- `service` - Business logic
- `controller` - REST endpoints
- `dto` - Data Transfer Objects
- `security` - Security configuration and JWT utilities
- `exception` - Global exception handling

## API Endpoints

### Authentication

- **POST /api/register** - Register a new user
  - Request: `{ "email": "user@example.com", "password": "password", "twoFaEnabled": true/false }`
  - Response (2FA disabled): `{ "message": "User registered successfully!" }`
  - Response (2FA enabled): `{ "userId": 1, "email": "user@example.com", "qrCodeImage": "base64-encoded-image", "secret": "totp-secret" }`

- **POST /api/login** - Login with email and password
  - Request: `{ "email": "user@example.com", "password": "password" }`
  - Response (2FA disabled): `{ "token": "jwt-token", "type": "Bearer", "id": 1, "email": "user@example.com" }`
  - Response (2FA enabled): `{ "status": "NEED_2FA", "userId": 1, "email": "user@example.com" }`

- **POST /api/verify-2fa** - Verify 2FA code
  - Request: `{ "userId": 1, "code": "123456" }`
  - Response: `{ "token": "jwt-token", "type": "Bearer", "id": 1, "email": "user@example.com" }`

### Protected Endpoints

- **GET /api/dashboard** - Example protected endpoint
  - Headers: `Authorization: Bearer jwt-token`
  - Response: `{ "message": "Welcome to the dashboard, user@example.com! This is a protected endpoint that requires JWT authentication." }`

## Testing with Postman

1. **Register a User**
   - Method: POST
   - URL: `http://localhost:8080/api/register`
   - Body (JSON): 
     ```json
     {
       "email": "user@example.com",
       "password": "password123",
       "twoFaEnabled": true
     }
     ```
   - If 2FA is enabled, save the `userId` and `secret` from the response
   - The QR code can be viewed by converting the Base64 string to an image

2. **Login**
   - Method: POST
   - URL: `http://localhost:8080/api/login`
   - Body (JSON):
     ```json
     {
       "email": "user@example.com",
       "password": "password123"
     }
     ```
   - If 2FA is enabled, you'll receive a `NEED_2FA` status

3. **Verify 2FA** (if 2FA is enabled)
   - Method: POST
   - URL: `http://localhost:8080/api/verify-2fa`
   - Body (JSON):
     ```json
     {
       "userId": 1,
       "code": "123456"
     }
     ```
   - Replace `123456` with the code from your authenticator app
   - Save the JWT token from the response

4. **Access Protected Endpoint**
   - Method: GET
   - URL: `http://localhost:8080/api/dashboard`
   - Headers: `Authorization: Bearer your-jwt-token`

## Running the Application

1. Clone the repository
2. Build the project: `mvn clean install`
3. Run the application: `mvn spring-boot:run`
4. The application will be available at `http://localhost:8080`
5. H2 Console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:my2fadb`, Username: `sa`, Password: empty)

## Security Considerations

- Passwords are stored using BCrypt hashing
- JWT tokens are signed with a secret key
- 2FA secrets are stored securely
- HTTPS should be enabled in production

## License

This project is licensed under the MIT License - see the LICENSE file for details.