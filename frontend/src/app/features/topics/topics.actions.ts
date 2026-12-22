import { CreateTopicRequest } from './topics.model';

export type TopicsAction =
  | { type: 'LOAD_TOPICS'; includeInternal: boolean }
  | { type: 'DESCRIBE_TOPIC'; name: string }
  | { type: 'CREATE_TOPIC'; payload: CreateTopicRequest }
  | { type: 'UPDATE_PARTITIONS'; name: string; partitions: number }
  | { type: 'DELETE_TOPIC'; name: string };
