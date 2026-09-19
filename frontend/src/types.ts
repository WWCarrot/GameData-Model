export interface ApiResponse<T> { code: number; message: string; data: T }
export interface PageResponse<T> { items: T[]; total: number; page: number; size: number; totalPages: number }
export interface Game {
  id: string
  name: string
  platforms: string[]
  genre: string
  price: number
  rating: number
  review_distribution: { good: number; medium: number; poor: number }
  tags: string[]
  release_date: string
  developer: string
  description: string
}
export interface Recommendation { game: Game; matchScore: number; reason: string }
export interface NamedCount { name: string; count: number }
export interface Overview {
  totalGames: number
  freeGames: number
  averageRating: number
  totalUsers: number
  totalFavorites: number
  totalRatings: number
  totalBehaviors: number
  topGenres: NamedCount[]
  popularGames: NamedCount[]
}
export interface AuthData {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: { id: number; username: string; role: string }
}
export interface AgentStatus { provider: string; aiEnabled: boolean; description: string }
export interface AgentChat {
  conversationId: number
  provider: string
  aiGenerated: boolean
  answer: string
  recommendations: Recommendation[]
  durationMs: number
}
