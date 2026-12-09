# Backend — Vérification de Coupons

Backend **Java 21 + Spring Boot 3.4** construit à partir du diagramme de classes `diagram de classe.drawio`.

## Architecture

- `model/` : `Pays`, `Devise`, `TypeRecharge`, `Coupon` (`getCodesNonVides()`), `DemandeVerification` (`valider()`), `Resultat`.
- `repository/` : Repositories Spring Data JPA (avec `@EntityGraph` pour éviter tout problème de chargement paresseux).
- `service/` :
  - `ServiceVerification` (`verifierCoupon(DemandeVerification)`, `crypterDonnees(Coupon)`, suivi/mise à jour des résultats).
  - `EmailFournisseurService` : envoi de la demande au fournisseur par email via `JavaMailSender` (simulation loggée si `APP_MAIL_ENABLED=false`).
  - `DefaultCaptchaService` : désactivé si `APP_CAPTCHA_ENABLED=false`, prêt pour `turnstile` ou `recaptcha`.
  - `RateLimitService` : limitation du nombre de soumissions par IP.
  - `ReferentielService` : lecture des pays, devises et types de recharge.
- `controller/` :
  - `GET /` → redirection vers `/swagger-ui.html`
  - `GET /api/health`
  - `GET /api/referentiels`, `GET /api/pays`, `GET /api/devises`, `GET /api/types-recharge`
  - `POST /api/verifications`
  - `GET /api/verifications` (paginé, sans exposer les codes bruts)
  - `GET /api/verifications/{demandeId}`
  - `PATCH /api/verifications/{demandeId}/resultat`

## Démarrer le projet

1. Démarrer MySQL (et phpMyAdmin / MailDev si utilisés) avec Docker.
2. Configurer `.env` (voir `.env.example`, chargé automatiquement par `application.yml`).
3. Lancer l'application :

```bash
mvn spring-boot:run
```

- API & Swagger UI : `http://localhost:8080` (redirige vers `http://localhost:8080/swagger-ui.html`)
- phpMyAdmin : `http://localhost:8085` (selon votre conteneur Docker)
- MailDev (si utilisé) : `http://localhost:1080`

## Exécuter les tests

```bash
mvn test
```
