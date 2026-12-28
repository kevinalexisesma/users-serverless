import assert from 'node:assert/strict';
import { test } from 'node:test';
import { SQSClient } from '@aws-sdk/client-sqs';
import { DynamoDBDocumentClient } from '@aws-sdk/lib-dynamodb';
import { handler } from '../src/createUser.mjs';

test('saves and enqueues the created user with a generated id', async (t) => {
  const save = t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({}));
  const enqueue = t.mock.method(SQSClient.prototype, 'send', async () => ({}));
  const response = await handler({ body: '{"name":"Ana","email":"ana@example.com"}' });
  const { id, ...user } = JSON.parse(response.body);

  assert.equal(response.statusCode, 201);
  assert.match(id, /^[0-9a-f-]{36}$/);
  assert.deepEqual(user, { name: 'Ana', email: 'ana@example.com' });
  assert.deepEqual(save.mock.calls[0].arguments[0].input, { TableName: 'users', Item: { id, ...user } });
  assert.deepEqual(enqueue.mock.calls[0].arguments[0].input, {
    QueueUrl: 'users-created-queue',
    MessageBody: response.body,
  });
});

test('does not enqueue the user when saving fails', async (t) => {
  t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => {
    throw new Error('Table unavailable');
  });
  const enqueue = t.mock.method(SQSClient.prototype, 'send', async () => ({}));

  await assert.rejects(handler({ body: '{"name":"Ana","email":"ana@example.com"}' }), { message: 'Table unavailable' });
  assert.equal(enqueue.mock.callCount(), 0);
});

const invalidBodies = [
  undefined,
  'null',
  '{invalid',
  '{}',
  '{"name":"Ana"}',
  '{"name":" ","email":"ana@example.com"}',
  '{"name":1,"email":"ana@example.com"}',
];

for (const body of invalidBodies) {
  test(`returns 400 when the body is ${body}`, async (t) => {
    const save = t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({}));
    const enqueue = t.mock.method(SQSClient.prototype, 'send', async () => ({}));
    const response = await handler({ body });

    assert.equal(response.statusCode, 400);
    assert.deepEqual(JSON.parse(response.body), { message: 'Name and email are required' });
    assert.equal(save.mock.callCount(), 0);
    assert.equal(enqueue.mock.callCount(), 0);
  });
}
