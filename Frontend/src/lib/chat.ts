import { CHAT_REPLIES } from '../data/mock'
import type { ChatIntent, ChatReply } from '../types'

const INTENT_KEYWORDS: Record<ChatIntent, string[]> = {
  money:  ['money', 'spent', 'spending', 'go', 'went', 'where', 'breakdown', 'categories'],
  afford: ['afford', 'vacation', 'trip', 'can i', 'holiday', 'travel', 'ready'],
  goal:   ['goal', 'save', 'saving', 'faster', 'hit', 'emergency', 'fund', 'target'],
  subs:   ['subscription', 'subscriptions', 'subs', 'recurring', 'netflix', 'monthly'],
  default: [],
}

export function matchReply(text: string): ChatReply {
  const lower = text.toLowerCase()
  for (const [intent, keywords] of Object.entries(INTENT_KEYWORDS) as [ChatIntent, string[]][]) {
    if (intent === 'default') continue
    if (keywords.some(k => lower.includes(k))) {
      return CHAT_REPLIES[intent]
    }
  }
  return CHAT_REPLIES.default
}
