import { DynamoDBClient } from '@aws-sdk/client-dynamodb';
import { DynamoDBDocumentClient, GetCommand, PutCommand } from '@aws-sdk/lib-dynamodb';

const TableName = process.env.USERS_TABLE;
const client = DynamoDBDocumentClient.from(new DynamoDBClient());

export const findUser = async (id) => {
  const { Item } = await client.send(new GetCommand({ TableName, Key: { id } }));
  return Item;
};

export const saveUser = (user) => client.send(new PutCommand({ TableName, Item: user }));
