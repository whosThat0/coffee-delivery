const KEY = 'kapselkreis.code'

export function loadCode() {
  try { return localStorage.getItem(KEY) || '' } catch { return '' }
}

export function saveCode(code) {
  try { code ? localStorage.setItem(KEY, code) : localStorage.removeItem(KEY) } catch { /* ohne Speicher weiter */ }
}
