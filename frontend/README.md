# ResumeAI Frontend (Week 7)

Plain HTML, CSS and JavaScript (no build step). It talks to the Spring Boot backend through its REST API.

## Pages
| File | Page | Access |
|---|---|---|
| index.html | Landing / Home | public |
| register.html | Registration | public |
| login.html | Login | public |
| dashboard.html | Dashboard (summary, recent resumes) | logged in |
| upload.html | Upload resume (PDF, drag and drop) | logged in |
| resumes.html | My resumes (view text, delete) | logged in |
| job-roles.html | Job roles and required skills | logged in |
| profile.html | View and edit profile | logged in |
| admin.html | Admin panel (users, add job roles) | admin only |

## How to run
1. Start the backend (`mvn spring-boot:run` in `backend`), it listens on http://localhost:8080.
2. Open the `frontend` folder in VS Code, right-click `index.html` and choose **Open with Live Server** (or click **Go Live**).
3. The site opens at http://127.0.0.1:5500. Register an account, or log in as the default admin.

If the backend uses another address, change `API_BASE` at the top of `js/app.js`.

## Structure
- `css/styles.css` shared styles (responsive)
- `js/app.js` API client, JWT handling, navigation, dialogs, validation helpers
- each page has its own small script at the bottom of the HTML file

## Authentication flow
Login stores the JWT in `localStorage`. Every protected page calls `initPage({auth: true})`, which redirects to the login page when no token exists. A `401` response (expired or invalid token) clears the token and returns to the login page. Admin pages also check the role and send other users back to the dashboard.
