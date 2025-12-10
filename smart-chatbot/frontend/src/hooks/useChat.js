import { useState, useCallback } from 'react'
import { chatAPI } from '@/services/api'

export const useChat = () => {
  const [messages, setMessages] = useState([
    {
      id: '1',
      text: 'Hello! I\'m your customer support chatbot. How can I help you today?',
      sender: 'bot',
      timestamp: new Date(),
      retrievedFAQs: [],
    },
  ])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const sendMessage = useCallback(async (userMessage) => {
    if (!userMessage.trim()) return

    // Add user message to chat
    const userMessageObj = {
      id: Date.now().toString(),
      text: userMessage,
      sender: 'user',
      timestamp: new Date(),
    }

    setMessages((prev) => [...prev, userMessageObj])
    setLoading(true)
    setError(null)

    try {
      // Call the chatbot API
      const response = await chatAPI.sendQuery(userMessage)

      // Add bot response to chat
      const botMessageObj = {
        id: (Date.now() + 1).toString(),
        text: response.data.response,
        sender: 'bot',
        timestamp: new Date(),
        retrievedFAQs: response.data.retrievedFAQs || [],
      }

      setMessages((prev) => [...prev, botMessageObj])
    } catch (err) {
      setError(err.message || 'Failed to send message')
      const errorMessageObj = {
        id: (Date.now() + 2).toString(),
        text: 'Sorry, I encountered an error. Please try again.',
        sender: 'bot',
        timestamp: new Date(),
      }
      setMessages((prev) => [...prev, errorMessageObj])
    } finally {
      setLoading(false)
    }
  }, [])

  const clearMessages = useCallback(() => {
    setMessages([
      {
        id: '1',
        text: 'Hello! I\'m your customer support chatbot. How can I help you today?',
        sender: 'bot',
        timestamp: new Date(),
        retrievedFAQs: [],
      },
    ])
    setError(null)
  }, [])

  return {
    messages,
    loading,
    error,
    sendMessage,
    clearMessages,
  }
}
