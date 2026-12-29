# users-serverless

API de usuarios con 1 API Gateway y 5 lambdas, desplegada con Serverless Framework v3. Los usuarios se guardan en DynamoDB y cada lambda tiene su propio rol, con una sola acción permitida sobre la tabla.

Al crear un usuario, `createUser` envía un mensaje a la cola `users-created`. La lambda `sendEmails` lo recibe y publica en el tema `user-emails`, que envía el correo a sus suscritos. La suscripción se crea a mano en la consola de SNS. Tras 3 fallos, el mensaje pasa a `users-created-dlq`.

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

## Desplegar con CloudFormation, sin Serverless

`cloudformation/template.yaml` crea lo mismo en una pila aparte, `users-cloudformation`. También necesita antes `./gradlew build`. El bucket guarda el código de las lambdas y se crea una sola vez.

```bash
BUCKET=users-cloudformation-$(aws sts get-caller-identity --query Account --output text)
aws s3 mb s3://$BUCKET
aws cloudformation package --template-file cloudformation/template.yaml --s3-bucket $BUCKET --output-template-file cloudformation/packaged.yaml
aws cloudformation deploy --template-file cloudformation/packaged.yaml --stack-name users-cloudformation --capabilities CAPABILITY_IAM
```

Para borrar todo: `aws cloudformation delete-stack --stack-name users-cloudformation` y `aws s3 rb s3://$BUCKET --force`.
