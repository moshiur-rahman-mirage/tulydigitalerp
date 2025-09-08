# TulyDigital ERP

A full-stack ERP system for managing inventory, payables, receivables, sales, and reporting. Built with **Java Spring Boot** backend, **Next.js/React** frontend, and **PostgreSQL** database, all running in **Docker**.

---

## 📂 Project Structure

```
D:.
├── backend/               # Spring Boot backend
│   ├── src/main/java/...   # Java source code
│   ├── src/main/resources # application properties and config
│   └── build/             # compiled classes & build artifacts
├── frontend/              # Next.js/React frontend
│   ├── src/app/           # frontend pages and modules
│   └── public/            # static assets
├── nginx/                 # Nginx configuration (optional, for SPA routing)
├── postgres/              # Postgres initialization scripts
├── config/                # configuration files (pgAdmin, etc.)
└── docker-compose.yml     # Docker Compose for local setup
```

---

## ⚒️ Prerequisites

* Docker >= 24.x
* Docker Compose >= 2.x
* Node.js & npm (only if building frontend manually, optional if prebuilt)

---

## 🔧 Environment Variables

Create a `docker.env` file in the project root with the following variables:

```env
# PostgreSQL
POSTGRES_DB=tulyerpdb
POSTGRES_USER=erpuser
POSTGRES_PASSWORD=erppassword
POSTGRES_PORT=5432

# Backend
BACKEND_PORT=8080

# pgAdmin
PGADMIN_EMAIL=admin@example.com
PGADMIN_PASSWORD=admin123
```

> ⚠️ Adjust values according to your local environment.

---

## 🚀 Running the Application

### 1. Build & Start Containers

```bash
docker-compose --env-file docker.env up --build -d
```

This will start **4 containers**:

| Service  | Port   | Description                                      |
| -------- | ------ | ------------------------------------------------ |
| backend  | 8080   | Spring Boot backend API                          |
| frontend | 3000\* | React/Next.js frontend (optional if using Nginx) |
| nginx    | 80     | Reverse proxy / SPA server (optional)            |
| postgres | 5432   | PostgreSQL database                              |
| pgadmin  | 5050   | PostgreSQL GUI                                   |

> If you are using Nginx as a frontend server, access the application at `http://localhost`.
> If frontend is served directly by Next.js, access it at `http://localhost:3000`.

---

### 2. Stop & Remove Containers

```bash
docker-compose down -v
```

* `-v` removes volumes (useful to reset database & frontend static files).

---

## ⚙️ Notes on Nginx & SPA Routing

* `nginx/default.conf` handles routing for the React SPA:

```nginx
server {
    listen 80;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri /index.html;
    }

    location /api/ {
        proxy_pass http://backend:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header Authorization $http_authorization;
    }
}
```

* Make sure `/usr/share/nginx/html` contains your frontend build (dist/out folder).

---

## 📦 Volumes & Data Persistence

Docker Compose defines persistent volumes:

| Volume          | Purpose                     |
| --------------- | --------------------------- |
| pgdata          | PostgreSQL database data    |
| backend-logs    | Backend log persistence     |
| frontend-static | Frontend static build files |
| pgadmin-data    | pgAdmin config & servers    |

---

## 🔄 Rebuild Frontend (Optional)

If you make changes to the frontend:

```bash
cd frontend
npm install
npm run build
docker-compose --env-file ../docker.env up --build -d frontend
```

* This rebuilds frontend and copies it to Nginx static folder.

---

## 🛠️ Common Commands

| Command                                      | Description                          |
| -------------------------------------------- | ------------------------------------ |
| `docker-compose --env-file docker.env up -d` | Start all services in detached mode  |
| `docker-compose down -v`                     | Stop and remove containers & volumes |
| `docker-compose logs -f`                     | Follow logs for all services         |
| `docker-compose restart backend`             | Restart only backend container       |
| `docker exec -it tulydigital-backend bash`   | Access backend container shell       |

---

## 👉 Accessing Services

| Service    | URL                            |
| ---------- | ------------------------------ |
| Frontend   | `http://localhost` (via Nginx) |
| Backend    | `http://localhost:8080`        |
| PostgreSQL | `localhost:5432`               |
| pgAdmin    | `http://localhost:5050`        |

> Login to pgAdmin with credentials from `docker.env`.

---

## 👍 Recommended Workflow

1. Start all containers: `docker-compose --env-file docker.env up -d`
2. Access frontend at `http://localhost`
3. Backend API at `http://localhost:8080/api/...`
4. Database administration via `http://localhost:5050`

---

## 📝 License

MIT License (adjust if needed)
