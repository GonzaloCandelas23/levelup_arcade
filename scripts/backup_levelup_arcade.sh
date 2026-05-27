#!/bin/bash

DB_NAME="levelup_arcade"
DB_USER="root"
DB_PASSWORD="tu_password"
BACKUP_DIR="$HOME/backups_levelup_arcade"
FECHA=$(date +"%Y-%m-%d_%H-%M-%S")
ARCHIVO="$BACKUP_DIR/${DB_NAME}_$FECHA.sql"

mkdir -p "$BACKUP_DIR"
mysqldump -u "$DB_USER" -p"$DB_PASSWORD" "$DB_NAME" > "$ARCHIVO"

echo "Backup realizado en: $ARCHIVO"
