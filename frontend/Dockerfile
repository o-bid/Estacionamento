# --- Etapa de build ---
FROM node:24-slim AS builder

WORKDIR /app

COPY src/package*.json ./
RUN npm ci

COPY src/ ./
RUN npm run build

# --- Etapa de servir (nginx) ---
FROM nginx:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist/src/browser /usr/share/nginx/html

EXPOSE 80
