FROM node:lts as builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:1.27.2-alpine
COPY --from=builder /app/dist /usr/share/nginx/html
# Remove the base image's default vhost: it has no server_name, so conf.d's
# alphabetical load order (default.conf before nginx.conf) made it the default
# server for any request whose Host header didn't match ours exactly — silently
# skipping the /api proxy, the SPA fallback, and the security headers below.
RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/nginx.conf

EXPOSE 80
CMD ["nginx","-g","daemon off;"]