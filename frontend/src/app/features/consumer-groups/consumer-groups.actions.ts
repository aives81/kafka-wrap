export type ConsumerGroupsAction =
  | { type: 'LOAD_GROUPS' }
  | { type: 'DESCRIBE_GROUP'; groupId: string }
  | { type: 'DELETE_GROUP'; groupId: string };
