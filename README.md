# users-serverless

API de usuarios con 1 API Gateway y 4 lambdas, desplegada con Serverless Framework v3. Los usuarios están quemados en memoria.

| Endpoint | Lambda | Respuestas |
|---|---|---|
| `GET /api/v1/users/{id}` | Node.js 24 | 200, 404 |
| `POST /api/v1/users` | Node.js 24 | 201, 400 |
| `PUT /api/v1/users/{id}` | Java 25 | 200, 400, 404 |
| `DELETE /api/v1/users/{id}` | Java 25 | 204, 404 |

Requiere Node.js 24, JDK 25 y AWS CLI con sesión iniciada. Desde Git Bash:

## Pruebas

```bash
npm install
npm test
(cd java && ./gradlew build)
```

## Desplegar

`./gradlew build` genera el paquete de las lambdas de Java, así que va antes del despliegue.

```bash
eval "$(aws configure export-credentials --format env)"
npx serverless deploy
```

Para borrar todo: `npx serverless remove`.
