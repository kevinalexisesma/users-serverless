import assert from 'node:assert/strict';
import { test } from 'node:test';
import { handler } from '../src/createUser.mjs';

test('returns the created user with a generated id', async () => {
  const response = await handler({ body: '{"name":"Ana","email":"ana@example.com"}' });
  const { id, ...user } = JSON.parse(response.body);

  assert.equal(response.statusCode, 201);
  assert.match(id, /^[0-9a-f-]{36}$/);
  assert.deepEqual(user, { name: 'Ana', email: 'ana@example.com' });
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
  test(`returns 400 when the body is ${body}`, async () => {
    const response = await handler({ body });

    assert.equal(response.statusCode, 400);
    assert.deepEqual(JSON.parse(response.body), { message: 'Name and email are required' });
  });
}
