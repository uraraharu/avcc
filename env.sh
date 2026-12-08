#!/usr/bin/env bash
# Démarre ou arrête l'environnement Aux Claviers Citoyens (PostgreSQL + Keycloak + API) avec Docker Compose.
#
# Usage : ./env.sh                 menu interactif
#         ./env.sh demarrer | arreter | redemarrer | statut | logs [service] | reconstruire
#
# Les variables viennent de .env, surchargées par le fichier désigné par ENV_FILE s'il est défini,
# ex. : ENV_FILE=.env.prod.local ./env.sh demarrer
set -euo pipefail

cd "$(dirname "$0")"

DELAI_MAX_SECONDES=180
INTERVALLE_SECONDES=3

COMPOSE=(docker compose --env-file .env)
if [ -n "${ENV_FILE:-}" ]; then
    [ -f "$ENV_FILE" ] || { echo "Fichier introuvable : $ENV_FILE" >&2; exit 1; }
    COMPOSE+=(--env-file "$ENV_FILE")
fi

charger_variables() {
    set -a
    # shellcheck disable=SC1091
    . ./.env
    # shellcheck disable=SC1090
    [ -n "${ENV_FILE:-}" ] && . "$ENV_FILE"
    set +a
    API_URL="http://localhost:${API_PORT:-8080}"
    KC_URL="${KEYCLOAK_URL:-http://localhost:${KEYCLOAK_PORT:-8180}}"
}

# Attend qu'une URL réponde, avec un délai maximal ; renvoie 1 si elle ne répond pas à temps.
attendre() {
    local nom="$1" url="$2" service="$3" ecoule=0
    printf "  %-10s " "$nom"
    until curl -sf -o /dev/null "$url"; do
        if [ "$ecoule" -ge "$DELAI_MAX_SECONDES" ]; then
            echo "pas prêt après ${DELAI_MAX_SECONDES}s (voir : ./env.sh logs ${service})"
            return 1
        fi
        sleep "$INTERVALLE_SECONDES"
        ecoule=$((ecoule + INTERVALLE_SECONDES))
    done
    echo "prêt"
}

afficher_liens() {
    cat <<EOF

=== API (${API_URL}) ===
  Santé                   ${API_URL}/actuator/health
  Jeux                    ${API_URL}/api/jeux
  Joueurs                 ${API_URL}/api/joueurs
  Tournois                ${API_URL}/api/tournois
  Équipes d'un tournoi    ${API_URL}/api/tournois/{tournoiId}/equipes
  Rounds d'un tournoi     ${API_URL}/api/tournois/{tournoiId}/rounds
  Matchs d'un tournoi     ${API_URL}/api/tournois/{tournoiId}/matchs
  Matchs d'un round       ${API_URL}/api/rounds/{roundId}/matchs        (écriture)
  Utilisateur connecté    ${API_URL}/api/auth/moi                       (jeton requis)

=== Keycloak (${KC_URL}) ===
  Console d'administration ${KC_URL}/admin                     (compte : ${KEYCLOAK_ADMIN:-?})
  Realm acc (console)      ${KC_URL}/admin/master/console/#/acc
  Compte utilisateur       ${KC_URL}/realms/acc/account        (admin tournois : ${ADMIN_EMAIL:-?})
  Configuration OIDC       ${KC_URL}/realms/acc/.well-known/openid-configuration
  Clés publiques (JWKS)    ${KC_URL}/realms/acc/protocol/openid-connect/certs
  Client front             realm=acc  clientId=acc-front  (PKCE S256)

=== Autres ===
  Front (attendu)          ${FRONT_URL:-http://localhost:5173}
  PostgreSQL               localhost:${POSTGRES_PORT:-5432}  bases : ${POSTGRES_DB:-acc}, ${KEYCLOAK_DB:-keycloak}  (utilisateur : ${POSTGRES_USER:-acc})

Mots de passe : voir .env${ENV_FILE:+ et $ENV_FILE}.
Arrêter : ./env.sh arreter
EOF
}

demarrer() {
    charger_variables
    echo "Démarrage de l'environnement..."
    "${COMPOSE[@]}" up -d --build
    echo "Attente des services :"
    local ok=0
    attendre "Keycloak" "${KC_URL}/realms/acc/.well-known/openid-configuration" keycloak || ok=1
    attendre "API" "${API_URL}/actuator/health" api || ok=1
    afficher_liens
    return "$ok"
}

arreter() {
    echo "Arrêt de l'environnement (les données sont conservées)..."
    "${COMPOSE[@]}" down
}

redemarrer() {
    arreter
    demarrer
}

statut() {
    "${COMPOSE[@]}" ps
    charger_variables
    afficher_liens
}

# Suit les logs ; en mode menu, Ctrl+C ramène au menu au lieu de quitter le script.
logs() {
    echo "(Ctrl+C pour arrêter l'affichage)"
    trap 'true' INT
    "${COMPOSE[@]}" logs -f --tail=100 "$@" || true
    trap - INT
}

choisir_service_logs() {
    local choix
    echo
    echo "  1) Tous les services   2) API   3) Keycloak   4) PostgreSQL   0) Retour"
    read -rp "Logs de quel service ? " choix
    case "$choix" in
        1) logs ;;
        2) logs api ;;
        3) logs keycloak ;;
        4) logs postgres ;;
        0|"") ;;
        *) echo "Choix invalide : $choix" ;;
    esac
}

reconstruire_api() {
    echo "Reconstruction et redémarrage de l'API..."
    charger_variables
    "${COMPOSE[@]}" up -d --build api
    attendre "API" "${API_URL}/actuator/health" api
}

menu() {
    local choix
    while true; do
        cat <<'EOF'

=========== Aux Claviers Citoyens ===========
  1) Démarrer l'environnement
  2) Arrêter l'environnement
  3) Redémarrer l'environnement
  4) Statut et liens
  5) Logs
  6) Reconstruire l'API (après modification du code)
  0) Quitter
=============================================
EOF
        read -rp "Votre choix : " choix || exit 0
        case "$choix" in
            1) demarrer || echo "Démarrage incomplet." ;;
            2) arreter || echo "Échec de l'arrêt." ;;
            3) redemarrer || echo "Redémarrage incomplet." ;;
            4) statut || true ;;
            5) choisir_service_logs ;;
            6) reconstruire_api || echo "Reconstruction incomplète." ;;
            0|q|Q) exit 0 ;;
            *) echo "Choix invalide : $choix" ;;
        esac
    done
}

case "${1:-}" in
    "")                menu ;;
    demarrer|start)    demarrer ;;
    arreter|stop)      arreter ;;
    redemarrer|restart) redemarrer ;;
    statut|status)     statut ;;
    logs)              shift; logs "$@" ;;
    reconstruire)      reconstruire_api ;;
    *)
        echo "Usage : $0 [demarrer | arreter | redemarrer | statut | logs [service] | reconstruire]" >&2
        echo "        sans argument : menu interactif" >&2
        exit 1
        ;;
esac
