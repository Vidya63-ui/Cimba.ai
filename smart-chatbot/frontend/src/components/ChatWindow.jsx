import React, { useRef, useEffect } from 'react'

const ChatMessage = ({ message }) => {
  const isBot = message.sender === 'bot'

  return (
    <div
      className={`chat-message flex ${
        isBot ? 'justify-start' : 'justify-end'
      } mb-4 animate-fadeIn`}
    >
      <div
        className={`max-w-xs px-4 py-3 rounded-lg shadow-md ${
          isBot
            ? 'bg-blue-100 text-gray-800'
            : 'bg-blue-600 text-white rounded-br-none'
        } message-bubble`}
      >
        {message.text}
        {message.retrievedFAQs && message.retrievedFAQs.length > 0 && (
          <div className="mt-3 pt-3 border-t border-current border-opacity-20">
            <p className="text-xs font-semibold mb-2 opacity-75">
              Related FAQs:
            </p>
            <ul className="text-xs list-disc list-inside space-y-1">
              {message.retrievedFAQs.map((faq, idx) => (
                <li key={idx} className="opacity-85 truncate">
                  {faq}
                </li>
              ))}
            </ul>
          </div>
        )}
      </div>
    </div>
  )
}

const ChatWindow = ({ messages, loading }) => {
  const messagesEndRef = useRef(null)

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, loading])

  return (
    <div className="flex-1 overflow-y-auto bg-gray-50 p-6 space-y-4">
      {messages.map((message) => (
        <ChatMessage key={message.id} message={message} />
      ))}

      {loading && (
        <div className="flex justify-start mb-4">
          <div className="bg-blue-100 text-gray-800 px-4 py-3 rounded-lg">
            <div className="flex items-center space-x-2">
              <div className="loading-spinner w-4 h-4 border-2 border-blue-600 border-t-transparent rounded-full"></div>
              <span>Thinking...</span>
            </div>
          </div>
        </div>
      )}

      <div ref={messagesEndRef} />
    </div>
  )
}

export default ChatWindow
