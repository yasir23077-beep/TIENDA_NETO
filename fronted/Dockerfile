# Primera etapa: usa Node para instalar dependencias y compilar React con Vite.
FROM node:22-alpine AS build
WORKDIR /app

# Copia los manifiestos primero para aprovechar la cache si solo cambia el codigo fuente.
COPY fronted/package.json fronted/package-lock.json ./
# Instala exactamente las versiones fijadas en package-lock.json.
RUN npm ci

# Copia el frontend completo e incluye sus recursos publicos.
COPY fronted/ ./
# Genera los archivos estaticos que Vite deja en /app/dist.
RUN npm run build

# Segunda etapa: el navegador solo necesita Nginx y los archivos compilados.
FROM nginx:alpine
# Configura Nginx para entregar la SPA y pasar /api/ al servicio backend.
COPY fronted/nginx.conf /etc/nginx/conf.d/default.conf
# Copia el resultado de compilacion desde la etapa Node, sin incluir Node en la imagen final.
COPY --from=build /app/dist /usr/share/nginx/html
# Puerto de Nginx dentro del contenedor; compose.yaml lo publica como 5174 en el host.
EXPOSE 80
