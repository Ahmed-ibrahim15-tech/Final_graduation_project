import { useState, useRef, useEffect } from 'react'
import { Icon } from '../components/ui/Icon'
import { CatBars } from '../components/charts/CatBars'
import { useOF } from '../hooks/useOF'
import { assistantApi, type AssistantTurn } from '../lib/api'
import { CHAT_SEED, CHAT_SUGGESTIONS, SPEND_BY_CAT } from '../data/mock'
import type { ChatMessage } from '../types'

let msgId = 100

export function AskFin() {
  const { ramp } = useOF()
  const [messages, setMessages] = useState<ChatMessage[]>(CHAT_SEED)
  const [input, setInput] = useState('')
  const [typing, setTyping] = useState(false)
  const bottomRef = useRef<HTMLDivElement>(null)
  const seedOnly = messages.length === 1

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, typing])

  function sendMessage(text: string) {
    const trimmed = text.trim()
    if (!trimmed || typing) return
    // History from the conversation so far (before adding the new question).
    const history: AssistantTurn[] = messages
      .filter(m => m.role === 'user' || m.role === 'ai')
      .slice(-8)
      .map(m => ({ role: m.role === 'ai' ? 'assistant' : 'user', content: m.text }))
    setMessages(prev => [...prev, { id: `u${msgId++}`, role: 'user', text: trimmed }])
    setInput('')
    setTyping(true)
    assistantApi.ask(trimmed, history)
      .then(reply => {
        setMessages(prev => [...prev, { id: `ai${msgId++}`, role: 'ai', text: reply }])
      })
      .catch(err => {
        const msg = err instanceof Error ? err.message : 'Something went wrong'
        setMessages(prev => [...prev, { id: `ai${msgId++}`, role: 'ai', text: `Sorry — ${msg}` }])
      })
      .finally(() => setTyping(false))
  }

  return (
    <main className="h-full flex justify-center">
      <div className="flex flex-col w-full max-w-[820px] h-full">
        {/* Scrollable conversation */}
        <div className="flex-1 overflow-y-auto scroll px-4 sm:px-6 pt-7 pb-3 flex flex-col gap-4">
          {/* Hero */}
          <div className="text-center mb-2">
            <div className="w-14 h-14 rounded-[18px] inline-flex items-center justify-center mb-3" style={{ background: 'var(--primary)' }}>
              <Icon name="auto_awesome" size={28} fill={1} color="var(--on-primary)" />
            </div>
            <div className="t-h2 text-on-surface">Ask Fin</div>
            <div className="t-body text-on-surface-faint">Your AI money assistant — it reads every bank SMS so the numbers are live.</div>
          </div>

          {messages.map(msg =>
            msg.role === 'user' ? (
              <div
                key={msg.id}
                className="self-end max-w-[76%] bg-primary text-on-primary px-4 py-3 t-body"
                style={{ borderRadius: '18px 18px 4px 18px', animation: 'fadeUp .3s var(--ease) both' }}
              >
                {msg.text}
              </div>
            ) : (
              <div key={msg.id} className="self-start max-w-[88%] flex gap-3" style={{ animation: 'fadeUp .3s var(--ease) both' }}>
                <div className="w-[34px] h-[34px] rounded-full flex items-center justify-center shrink-0 mt-0.5" style={{ background: 'var(--primary)' }}>
                  <Icon name="auto_awesome" size={18} fill={1} color="var(--on-primary)" />
                </div>
                <div className="bg-surface-container border border-outline-variant p-4" style={{ borderRadius: '18px 18px 18px 4px' }}>
                  <div className="t-body text-on-surface">{msg.text}</div>
                  {msg.chart === 'cats' && (
                    <div className="mt-3.5">
                      <CatBars data={SPEND_BY_CAT.map(s => ({ cat: s.cat, value: s.value }))} ramp={ramp} />
                    </div>
                  )}
                  {msg.bullets && msg.bullets.length > 0 && (
                    <div className="flex flex-col gap-2 mt-3">
                      {msg.bullets.map((b, i) => (
                        <div key={i} className="flex gap-2.5 items-start">
                          <Icon name="check_circle" size={18} fill={1} color="var(--primary)" className="mt-px shrink-0" />
                          <span className="t-body text-on-surface-variant">{b}</span>
                        </div>
                      ))}
                    </div>
                  )}
                  {msg.note && <div className="t-bodysm text-primary font-semibold mt-3">{msg.note}</div>}
                </div>
              </div>
            )
          )}

          {typing && (
            <div className="self-start flex gap-3">
              <div className="w-[34px] h-[34px] rounded-full flex items-center justify-center shrink-0" style={{ background: 'var(--primary)' }}>
                <Icon name="auto_awesome" size={18} fill={1} color="var(--on-primary)" />
              </div>
              <div className="bg-surface-container border border-outline-variant px-[18px] py-4 rounded-[18px] flex items-center gap-1.5">
                {[0, 1, 2].map(i => (
                  <span key={i} className="w-[7px] h-[7px] rounded-full bg-on-surface-faint" style={{ animation: `blink 1.2s ${i * 0.2}s infinite` }} />
                ))}
              </div>
            </div>
          )}

          <div ref={bottomRef} />
        </div>

        {/* Suggestions + input */}
        <div className="px-4 sm:px-6 pt-2 pb-6">
          {seedOnly && (
            <div className="flex flex-wrap gap-2 mb-3.5 justify-center">
              {CHAT_SUGGESTIONS.map(s => (
                <button
                  key={s}
                  onClick={() => sendMessage(s)}
                  className="state inline-flex items-center gap-1.5 bg-surface-container border border-outline-variant rounded-full px-4 py-2.5 t-bodysm text-on-surface-variant"
                >
                  <Icon name="arrow_outward" size={16} color="var(--primary)" />
                  {s}
                </button>
              ))}
            </div>
          )}
          <div className="flex items-center gap-2.5 h-14 pl-5 pr-2 rounded-full bg-surface border-[1.5px] border-outline-variant shadow-[var(--shadow-sm)]">
            <input
              type="text"
              value={input}
              onChange={e => setInput(e.target.value)}
              onKeyDown={e => { if (e.key === 'Enter') sendMessage(input) }}
              placeholder="Ask about your spending, budgets, or goals…"
              className="flex-1 bg-transparent t-body text-on-surface placeholder:text-on-surface-faint outline-none min-w-0"
              aria-label="Message Fin"
              disabled={typing}
            />
            <button
              onClick={() => sendMessage(input)}
              disabled={!input.trim() || typing}
              aria-label="Send"
              className="w-[42px] h-[42px] rounded-full bg-primary text-on-primary flex items-center justify-center shrink-0 disabled:opacity-40 disabled:cursor-not-allowed transition-opacity"
            >
              <Icon name="arrow_upward" size={22} />
            </button>
          </div>
        </div>
      </div>
    </main>
  )
}
