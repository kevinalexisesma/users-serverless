import { constants } from 'node:http2';
import { jsonResponse } from './response.mjs';
import { USERS } from './users.mjs';

export const handler = async (event) => {
  const user = USERS.find(({ id }) => id === event.pathParameters.id);
  return user
    ? jsonResponse(constants.HTTP_STATUS_OK, user)
    : jsonResponse(constants.HTTP_STATUS_NOT_FOUND, { message: 'User not found' });
};
