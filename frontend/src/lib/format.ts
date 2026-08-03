export function formatCurrency(value: number | null | undefined): string {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value ?? 0)
}

export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '-'
  const [y, m, d] = iso.split('T')[0].split('-')
  if (!y || !m || !d) return iso
  return `${d}/${m}/${y}`
}

export function today(): string {
  const now = new Date()
  const off = now.getTimezoneOffset()
  return new Date(now.getTime() - off * 60000).toISOString().slice(0, 10)
}

export function shiftDate(iso: string, days: number): string {
  const d = new Date(`${iso}T00:00:00`)
  d.setDate(d.getDate() + days)
  const off = d.getTimezoneOffset()
  return new Date(d.getTime() - off * 60000).toISOString().slice(0, 10)
}

export function periodFromKey(key: string): { start: string; end: string } {
  const t = today()
  const [year, month] = t.split('-').map(Number)
  switch (key) {
    case 'hoje':
      return { start: t, end: t }
    case 'semana': {
      const d = new Date(`${t}T00:00:00`)
      const day = d.getDay()
      return { start: shiftDate(t, -((day + 6) % 7)), end: shiftDate(t, 6 - ((day + 6) % 7)) }
    }
    case 'mes':
      return { start: t.slice(0, 8) + '01', end: t }
    case 'ano':
      return { start: `${year}-01-01`, end: `${year}-12-31` }
    case '30dias':
      return { start: shiftDate(t, -29), end: t }
    case '12meses': {
      const months = year * 12 + month - 1 - 11
      const startYear = Math.floor(months / 12)
      const startMonth = (months % 12) + 1
      return { start: `${startYear}-${String(startMonth).padStart(2, '0')}-01`, end: t }
    }
    default:
      return { start: t.slice(0, 8) + '01', end: t }
  }
}
