import { SendMessageCommand, SQSClient } from '@aws-sdk/client-sqs';

const QueueUrl = process.env.USERS_CREATED_QUEUE_URL;
const client = new SQSClient();

export const enqueueUserCreated = (user) =>
  client.send(new SendMessageCommand({ QueueUrl, MessageBody: JSON.stringify(user) }));
