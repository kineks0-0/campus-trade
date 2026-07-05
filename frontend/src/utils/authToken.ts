const tokenStorageKey = 'campus_trade_token'

export function readToken(): string | null {
  return window.localStorage.getItem(tokenStorageKey)
}

export function writeToken(token: string): void {
  window.localStorage.setItem(tokenStorageKey, token)
}

export function clearToken(): void {
  window.localStorage.removeItem(tokenStorageKey)
}
