import assert from 'node:assert/strict';
import { test } from 'node:test';
import { handler } from '../src/getUser.mjs';

test('returns the user when it exists', async () => {
  const response = await handler({ pathParameters: { id: '1' } });

  assert.equal(response.statusCode, 200);
  assert.deepEqual(JSON.parse(response.body), { id: '1', name: 'Ana Lopez', email: 'ana@example.com' });
});

test('returns 404 when the user does not exist', async () => {
  const response = await handler({ pathParameters: { id: '99' } });

  assert.equal(response.statusCode, 404);
  assert.deepEqual(JSON.parse(response.body), { message: 'User not found' });
});
