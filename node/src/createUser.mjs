import { randomUUID } from 'node:crypto';
import { constants } from 'node:http2';
import { jsonResponse } from './response.mjs';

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
  return isFilled(name) && isFilled(email)
    ? jsonResponse(constants.HTTP_STATUS_CREATED, { id: randomUUID(), name, email })
    : jsonResponse(constants.HTTP_STATUS_BAD_REQUEST, { message: 'Name and email are required' });
};
