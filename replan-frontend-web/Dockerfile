# ---- Build stage ----
FROM node:22-alpine AS build

WORKDIR /app

# Install from the lockfile so the image is reproducible and never silently
# resolves different versions than local development.
COPY package.json package-lock.json ./
RUN npm ci

COPY . .

# Vite inlines env vars at build time, so this has to be present before
# `npm run build`, not at container start. docker-compose passes the value
# the browser will use to reach the API (see docker-compose.yml).
ARG VITE_API_BASE_URL=http://localhost:8081
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

RUN npm run build

# ---- Runtime stage ----
FROM nginx:alpine

# SPA fallback + asset caching; without it every deep link 404s.
COPY nginx.conf /etc/nginx/conf.d/default.conf

COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
