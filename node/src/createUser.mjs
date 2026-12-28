import { randomUUID } from 'node:crypto';
import { constants } from 'node:http2';
import { jsonResponse } from './response.mjs';
import { enqueueUserCreated } from './usersQueue.mjs';
import { saveUser } from './usersTable.mjs';

const parseBody = (body) => {
  try {
    return JSON.parse(body) ?? {};
  } catch {
    return {};
  }
};

const isFilled = (value) => typeof value === 'string' && value.trim() !== '';

export const handler = async (event) => {
  const { name, email } = parseBody(event.body);
  if (!isFilled(name) || !isFilled(email)) {
    return jsonResponse(constants.HTTP_STATUS_BAD_REQUEST, { message: 'Name and email are required' });
  }
  const user = { id: randomUUID(), name, email };
  await saveUser(user);
  await enqueueUserCreated(user);
  return jsonResponse(constants.HTTP_STATUS_CREATED, user);
};
