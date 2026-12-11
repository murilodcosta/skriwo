# ==============================================================================
# Stage 1: Build Svelte 5 + Vite static SPA (no backend env vars or secrets)
# ==============================================================================
FROM node:22-alpine AS build

WORKDIR /app

COPY web/package.json web/package-lock.json ./
RUN npm ci

COPY web/ ./
RUN npm run build

# ==============================================================================
# Stage 2: Caddy 2 Alpine serving static SPA + reverse proxy to skriwo-api
# ==============================================================================
FROM caddy:2-alpine AS runtime

COPY deploy/Caddyfile /etc/caddy/Caddyfile
COPY --from=build /app/dist /srv/web

EXPOSE 80 443
