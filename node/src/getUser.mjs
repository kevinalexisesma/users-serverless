import { constants } from 'node:http2';
import { jsonResponse } from './response.mjs';
import { findUser } from './usersTable.mjs';

export const handler = async (event) => {
  const user = await findUser(event.pathParameters.id);
  return user
    ? jsonResponse(constants.HTTP_STATUS_OK, user)
    : jsonResponse(constants.HTTP_STATUS_NOT_FOUND, { message: 'User not found' });
};
