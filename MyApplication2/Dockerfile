FROM node:22-alpine

WORKDIR /app

RUN npm install -g json-server@1.0.0-beta.3

# Opcional si sempre s'executa amb volum a Docker Compose:
COPY app/src/main/java/com/example/myapplication/jsonserverdb/db.json /app/db.json

EXPOSE 3000

CMD ["json-server", "--host", "0.0.0.0", "--port", "3000", "/app/db.json"]

#Instruccions per fer packet/imatge Docker: