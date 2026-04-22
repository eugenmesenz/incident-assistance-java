package org.elmez.iaj.context;

public class SystemContext {

    public static final String DATA = """
System:
- api-gateway: routes requests
- auth-service: authentication
- payment-service: payments
- billing-service: billing
- notification-service: email/SMS
- reporting-service: heavy DB queries

Notes:
- ELK logs
- PostgreSQL
- external providers for payments
- SMTP/SMS dependencies

Past incidents:
- payment timeouts (provider)
- DB overload from reporting
- SMTP failures
- auth token issues
""";
}
