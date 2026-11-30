# Stage 1: Build React into static assets.
FROM node:22-alpine AS build
WORKDIR /build
COPY package.json package-lock.json* ./
# A committed lockfile enables npm ci; otherwise fall back to npm install.
RUN if [ -f package-lock.json ]; then npm ci --no-audit --no-fund; else npm install --no-audit --no-fund; fi
COPY index.html vite.config.js ./
COPY src ./src
RUN npm run build

# Stage 2: Serve the built files and proxy API requests to Spring Boot.
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html
EXPOSE 80
