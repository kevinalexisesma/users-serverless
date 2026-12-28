import assert from 'node:assert/strict';
import { test } from 'node:test';
import { DynamoDBDocumentClient } from '@aws-sdk/lib-dynamodb';
import { handler } from '../src/createUser.mjs';

test('returns the created user with a generated id', async (t) => {
  const send = t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({}));
  const response = await handler({ body: '{"name":"Ana","email":"ana@example.com"}' });
  const { id, ...user } = JSON.parse(response.body);

  assert.equal(response.statusCode, 201);
  assert.match(id, /^[0-9a-f-]{36}$/);
  assert.deepEqual(user, { name: 'Ana', email: 'ana@example.com' });
  assert.deepEqual(send.mock.calls[0].arguments[0].input, { TableName: 'users', Item: { id, ...user } });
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
    const send = t.mock.method(DynamoDBDocumentClient.prototype, 'send', async () => ({}));
    const response = await handler({ body });

    assert.equal(response.statusCode, 400);
    assert.deepEqual(JSON.parse(response.body), { message: 'Name and email are required' });
    assert.equal(send.mock.callCount(), 0);
  });
}
