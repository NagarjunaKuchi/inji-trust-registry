# Helm chart

`helm/inji-trust-registry` deploys the registry to Kubernetes (RKE2 or any cluster) against an existing PostgreSQL.

```
helm upgrade --install trust-registry helm/inji-trust-registry \
  --set image.repository=<your-registry>/inji-trust-registry --set image.tag=<tag> \
  --set database.host=<postgres-host> \
  --set existingSecret=<secret with DB_PASSWORD, ADMIN_USERNAME, ADMIN_PASSWORD>
```

- **Schema.** A pre-install and pre-upgrade Job applies `01-schema.sql` only when `trust.issuer` does not exist, so it is safe to run on every upgrade. Sample data loads only with `--set migration.loadSampleData=true`.
- **Exposure.** The ingress and the optional Istio VirtualService route only `/v1/authorizations`, `/v1/openapi.json` and `/actuator/health`. `/v1/admin/**` is not routed; reach it with `kubectl port-forward` or an internal-only route.
- **Secrets.** Use `existingSecret` in production. The chart-created secret is for development and requires an admin password of at least 12 characters.
- **TLS.** The app serves HTTP on 8080. Terminate TLS at the ingress or gateway.
- **Copies of SQL.** `helm/inji-trust-registry/files/*.sql` copy `db/init/*.sql`; CI fails if they differ.
- **Admin logins.** With `adminOperators.existingSecret`, each operator has their own login from a file of `username:bcrypt-hash` lines; without it, the chart uses the single `ADMIN_USERNAME` and `ADMIN_PASSWORD` pair.
