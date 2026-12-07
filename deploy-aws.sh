#!/usr/bin/env bash
set -euo pipefail

# Script de despliegue automatizado para Amazon EC2 (Ubuntu 22.04 / 24.04)
REPO_URL="${1:-}"
BRANCH="${2:-feat/migracion-spring-boot}"
APP_DIR="sistema_comercial_abigail"

echo "=== Despliegue Comercial Abigail (Docker + JDK 21 + PostgreSQL 16) ==="

# 1. Instalar Git, Docker y Docker Compose si no estan presentes
if ! command -v docker >/dev/null 2>&1; then
  echo "[1/4] Instalando Docker y Docker Compose..."
  sudo apt-get update -y
  sudo apt-get install -y ca-certificates curl gnupg git
  curl -fsSL https://get.docker.com | sudo sh
  sudo usermod -aG docker "$USER" || true
fi

# 2. Clonar o actualizar el repositorio desde GitHub
if [ -f "docker-compose.yml" ]; then
  echo "[2/4] Actualizando repositorio actual (rama: $BRANCH)..."
  git fetch origin
  git checkout "$BRANCH"
  git pull origin "$BRANCH"
elif [ -d "$APP_DIR/.git" ]; then
  echo "[2/4] Actualizando $APP_DIR (rama: $BRANCH)..."
  cd "$APP_DIR"
  git fetch origin
  git checkout "$BRANCH"
  git pull origin "$BRANCH"
else
  if [ -z "$REPO_URL" ]; then
    echo "ERROR: Pasa la URL del repositorio GitHub como primer argumento:"
    echo "  ./deploy-aws.sh https://github.com/TU_USUARIO/TU_REPO.git"
    exit 1
  fi
  echo "[2/4] Clonando repositorio ($BRANCH)..."
  git clone -b "$BRANCH" "$REPO_URL" "$APP_DIR"
  cd "$APP_DIR"
fi

# 3. Verificar archivo .env
if [ ! -f ".env" ]; then
  cp .env.example .env
  echo "[3/4] Se creo .env desde .env.example."
  echo "      IMPORTANTE: Edita .env con una contraseña segura (nano .env) y vuelve a ejecutar ./deploy-aws.sh"
  exit 0
fi

# 4. Construir y levantar contenedores
echo "[4/4] Construyendo y levantando contenedores..."
sudo docker compose up -d --build
sudo docker compose ps
echo "Despliegue completado. Accede por http://<IP_PUBLICA_EC2>/"
