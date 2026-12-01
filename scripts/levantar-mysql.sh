#!/bin/sh
# Levanta el contenedor de MySQL con el schema y los datos de prueba.
# Uso: ./scripts/levantar-mysql.sh        (levantar)
#      ./scripts/levantar-mysql.sh reset  (borra el volumen y lo crea de nuevo)

cd "$(dirname "$0")/.." || exit 1

if [ ! -f .env ]; then
    echo "Falta el archivo .env. Copia .env.example como .env y llena tus datos."
    exit 1
fi

if [ "$1" = "reset" ]; then
    docker compose down -v
fi

docker compose up -d
echo "MySQL queda escuchando en el puerto 3306 (puede tardar unos segundos en estar listo)."
