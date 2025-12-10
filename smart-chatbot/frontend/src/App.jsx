import React, { useState, useEffect } from 'react'
import { useChat } from '@/hooks/useChat'
import ChatHeader from '@/components/ChatHeader'
import ChatWindow from '@/components/ChatWindow'
import ChatInput from '@/components/ChatInput'
import { chatAPI } from '@/services/api'

function App() {
  const { messages, loading, error, sendMessage, clearMessages } = useChat()
  const [isConnected, setIsConnected] = useState(false)

  // Check API connectivity on mount
  useEffect(() => {
    const checkConnectivity = async () => {
      try {
        await chatAPI.healthCheck()
        setIsConnected(true)
      } catch (err) {
        console.error('API connection failed:', err)
        setIsConnected(false)
      }
    }

    checkConnectivity()
  }, [])

  return (
    <div className="flex flex-col h-screen bg-white">
      <ChatHeader onClearChat={clearMessages} />

      {!isConnected && (
        <div className="bg-red-50 border-l-4 border-red-500 p-4 text-red-700">
          <p className="font-semibold">Connection Error</p>
          <p className="text-sm">
            Unable to connect to the chatbot service. Please ensure the backend
            is running on http://localhost:8080
          </p>
        </div>
      )}

      {error && (
        <div className="bg-yellow-50 border-l-4 border-yellow-500 p-4 text-yellow-700">
          <p className="font-semibold">Error</p>
          <p className="text-sm">{error}</p>
        </div>
      )}

      <ChatWindow messages={messages} loading={loading} />

      <ChatInput onSendMessage={sendMessage} disabled={!isConnected} />
    </div>
  )
}

export default App
