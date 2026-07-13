import type {
  AnalyzeJsonResponse,
  ApiErrorBody,
  GenerateMockJsonResponse,
} from '../types/api'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(message: string, public readonly code?: string) {
    super(message)
    this.name = 'ApiError'
  }
}

async function post<T>(path: string, body: unknown): Promise<T> {
  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify(body),
    })
  } catch {
    throw new ApiError('Не вдалося з’єднатися з backend. Перевірте, чи він запущений на порту 8080.', 'NETWORK_ERROR')
  }

  if (!response.ok) {
    let error: ApiErrorBody | undefined
    try {
      error = (await response.json()) as ApiErrorBody
    } catch {
      throw new ApiError(`Сервер повернув помилку ${response.status}.`)
    }
    const details = error.details ? Object.values(error.details)[0] : undefined
    throw new ApiError(details || error.message || 'Не вдалося виконати запит.', error.code)
  }
  return response.json() as Promise<T>
}

export function analyzeJson(jsonInput: string) {
  return post<AnalyzeJsonResponse>('/api/json/analyze', { jsonInput })
}

export function generateMockJson(sourceJson: string, generationPrompt: string) {
  return post<GenerateMockJsonResponse>('/api/json/generate-mock', {
    sourceJson,
    generationPrompt,
  })
}
