SHELL := /usr/bin/env bash

COMPOSE ?= docker compose
MVNW ?= ./mvnw

.DEFAULT_GOAL := help

.PHONY: help
help: ## Show available targets.
	@awk 'BEGIN {FS = ":.*##"; printf "\nTargets:\n"} /^[a-zA-Z0-9_-]+:.*##/ {printf "  %-18s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

.PHONY: setup
setup: ## Prepare local defaults.
	@test -f .env || cp .env.example .env

.PHONY: format
format: ## Format Kotlin, Markdown, and YAML files.
	$(MVNW) spotless:apply

.PHONY: lint
lint: ## Run formatting and static checks.
	$(MVNW) spotless:check

.PHONY: test
test: ## Run tests.
	$(MVNW) test

.PHONY: verify
verify: ## Run the full Maven verification lifecycle.
	$(MVNW) verify

.PHONY: check
check: lint test docker-config ## Run the standard local quality gate.

.PHONY: coverage
coverage: ## Generate JaCoCo coverage report.
	$(MVNW) test jacoco:report

.PHONY: sbom
sbom: ## Generate CycloneDX SBOM files.
	$(MVNW) -DskipTests package cyclonedx:makeBom

.PHONY: dependency-check
dependency-check: ## Run OWASP dependency vulnerability scan.
	$(MVNW) org.owasp:dependency-check-maven:check

.PHONY: security-local
security-local: dependency-check sbom ## Run local security-oriented checks.

.PHONY: package
package: ## Build the application jar without running tests.
	$(MVNW) -DskipTests package

.PHONY: docker-build
docker-build: ## Build the application container image.
	$(COMPOSE) build app

.PHONY: docker-config
docker-config: ## Validate the Docker Compose configuration.
	$(COMPOSE) config

.PHONY: up
up: setup ## Start infrastructure services.
	$(COMPOSE) up -d postgres redis rabbitmq keycloak

.PHONY: up-observe
up-observe: setup ## Start observability services.
	$(COMPOSE) up -d prometheus grafana

.PHONY: up-app
up-app: setup ## Start infrastructure and the application container.
	$(COMPOSE) --profile app up -d --build

.PHONY: down
down: ## Stop containers while keeping volumes.
	$(COMPOSE) down

.PHONY: clean
clean: ## Remove build outputs.
	$(MVNW) clean

.PHONY: destroy
destroy: ## Stop containers and remove local volumes.
	$(COMPOSE) down -v --remove-orphans

.PHONY: logs
logs: ## Follow application and infrastructure logs.
	$(COMPOSE) logs -f --tail=200

.PHONY: ps
ps: ## Show local Compose service status.
	$(COMPOSE) ps
