#!/bin/sh
# Crée la base de Keycloak au premier démarrage de PostgreSQL (volume vide uniquement).
set -eu
psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" <<SQL
CREATE DATABASE "$KEYCLOAK_DB" OWNER "$POSTGRES_USER";
SQL
