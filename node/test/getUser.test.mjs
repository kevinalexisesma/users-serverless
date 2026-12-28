import assert from 'node:assert/strict';
import { test } from 'node:test';
import { DynamoDBDocumentClient } from '@aws-sdk/lib-dynamodb';
import { handler } from '../src/getUser.mjs';

test('returns the user when it exists', async (t) => {
  const user = { id: '1', name: 'Ana Lopez', email: 'ana@example.com' };
  const send = t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({ Item: user }));
  const response = await handler({ pathParameters: { id: '1' } });

  assert.equal(response.statusCode, 200);
  assert.deepEqual(JSON.parse(response.body), user);
  assert.deepEqual(send.mock.calls[0].arguments[0].input, { TableName: 'users', Key: { id: '1' } });
});

test('returns 404 when the user does not exist', async (t) => {
  t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({}));
  const response = await handler({ pathParameters: { id: '99' } });

  assert.equal(response.statusCode, 404);
  assert.deepEqual(JSON.parse(response.body), { message: 'User not found' });
});
