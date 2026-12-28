import assert from 'node:assert/strict';
import { test } from 'node:test';
import { SNSClient } from '@aws-sdk/client-sns';
import { handler } from '../src/sendEmails.mjs';

const event = { Records: [{ body: '{"id":"1","name":"Ana","email":"ana@example.com"}' }] };

test('publishes the created user to the topic', async (t) => {
  const send = t.mock.method(SNSClient.prototype, 'send', async () => ({}));
  await handler(event);

  assert.equal(send.mock.callCount(), 1);
  assert.deepEqual(send.mock.calls[0].arguments[0].input, {
    TopicArn: 'user-emails-topic',
    Subject: 'User created',
    Message: 'A new user was created.\n\nId: 1\nName: Ana\nEmail: ana@example.com',
  });
});

test('fails when the topic is unavailable so the message returns to the queue', async (t) => {
  t.mock.method(SNSClient.prototype, 'send', async () => {
    throw new Error('Topic unavailable');
  });

  await assert.rejects(handler(event), { message: 'Topic unavailable' });
});
