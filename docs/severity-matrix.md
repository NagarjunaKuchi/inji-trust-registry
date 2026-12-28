# Severity matrix

**Proposed targets. The client must agree them before they apply.**
Times are working time, Monday to Friday, except severity 1, which counts all hours.

| Label | Meaning | Example | Respond within | Resolve within |
|---|---|---|---|---|
| `sev-1` | Wrong authorisation answer, data exposed or service down | A revoked issuer is reported as authorised | 1 hour | 1 day |
| `sev-2` | Major function broken, no workaround | Administrators cannot revoke | 4 hours | 3 days |
| `sev-3` | Function broken, workaround exists | A list filter returns extra rows | 1 day | 10 days |
| `sev-4` | Minor fault | Misleading error message | 3 days | Next iteration |
| `sev-5` | Cosmetic or documentation | Typing error in the README | 5 days | When convenient |
