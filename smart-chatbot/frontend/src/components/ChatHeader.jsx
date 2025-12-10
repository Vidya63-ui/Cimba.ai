import React from 'react'

const ChatHeader = ({ onClearChat }) => {
  return (
    <div className="bg-gradient-to-r from-blue-600 to-blue-800 text-white px-6 py-4 shadow-lg flex justify-between items-center">
      <div>
        <h1 className="text-2xl font-bold">Smart Support Chatbot</h1>
        <p className="text-blue-100 text-sm mt-1">
          Powered by AI - Get instant answers
        </p>
      </div>
      <button
        onClick={onClearChat}
        className="bg-blue-700 hover:bg-blue-900 text-white px-4 py-2 rounded-lg transition text-sm font-medium"
      >
        New Chat
      </button>
    </div>
  )
}

export default ChatHeader
