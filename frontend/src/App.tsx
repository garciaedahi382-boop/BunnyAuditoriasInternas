import { useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'

function App() {
  const [count, setCount] = useState(0)

  return (
    <div className="min-h-screen bg-gray-900 text-gray-200 flex flex-col items-center justify-center gap-4 p-8">
      <div className="flex items-center gap-6">
        <a href="https://vite.dev" target="_blank">
          <img src={viteLogo} className="h-20" alt="Vite logo" />
        </a>
        <a href="https://react.dev" target="_blank">
          <img src={reactLogo} className="h-20" alt="React logo" />
        </a>
      </div>
      <h1 className="text-4xl font-bold text-white">
        BunnyAuditoriasFrontend
      </h1>
      <p className="text-lg text-gray-400">
        Vite + React + TypeScript + Tailwind CSS 4 🚀
      </p>
      <button
        className="rounded-lg bg-indigo-600 px-6 py-3 font-semibold text-white transition-colors hover:bg-indigo-500"
        onClick={() => setCount((c) => c + 1)}
      >
        Count is {count}
      </button>
      <p className="text-sm text-gray-500">
        Edit <code className="rounded bg-gray-800 px-2 py-1">src/App.tsx</code> y guarda para ver HMR
      </p>
    </div>
  )
}

export default App