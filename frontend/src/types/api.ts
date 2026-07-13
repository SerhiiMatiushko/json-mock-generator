export interface FieldDescription {
  path: string
  type: string
  format: string
  exampleValue: unknown
  description: string
  mockGenerationRule: string
}

export interface AnalyzeJsonResponse {
  success: boolean
  description: string
  generationPrompt: string
  fields: FieldDescription[]
}

export interface GenerateMockJsonResponse {
  success: boolean
  mockJson: string
}

export interface ApiErrorBody {
  success: false
  code?: string
  message?: string
  details?: Record<string, string>
}
