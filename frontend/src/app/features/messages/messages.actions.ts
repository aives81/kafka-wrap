import { ConsumeMessagesQuery, ProduceMessageRequest } from './messages.model';

export type MessagesAction =
  | { type: 'LOAD_TOPICS' }
  | { type: 'PRODUCE_MESSAGE'; payload: ProduceMessageRequest }
  | { type: 'CONSUME_MESSAGES'; query: ConsumeMessagesQuery };
