import { PublishCommand, SNSClient } from '@aws-sdk/client-sns';

const TopicArn = process.env.USER_EMAILS_TOPIC_ARN;
const client = new SNSClient();

export const handler = async ({ Records }) => {
  for (const { body } of Records) {
    const { id, name, email } = JSON.parse(body);
    await client.send(new PublishCommand({
      TopicArn,
      Subject: 'User created',
      Message: `A new user was created.\n\nId: ${id}\nName: ${name}\nEmail: ${email}`,
    }));
  }
};
