# Étape 1 : construction de l'app
FROM node:18 AS builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build -- --configuration production

# Étape 2 : image finale avec nginx
FROM nginx:alpine
COPY --from=builder /app/dist/bigda /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
