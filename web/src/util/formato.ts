import type { TipoConta } from '../api/tipos'

// Formatadores: transformam o dado "cru" da API no jeito brasileiro de ler

const REAIS = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

// 3749.85 -> "R$ 3.749,85"
export function moeda(valor: number): string {
  return REAIS.format(valor)
}

// "2026-12-10" -> "10/12/2026"
// (cortamos o texto em vez de usar new Date(): new Date("2026-12-10") é meia-noite em Londres,
//  que no Brasil ainda é dia 09 — o famoso bug do "dia anterior")
export function data(textoIso: string): string {
  const [ano, mes, dia] = textoIso.split('-')
  return `${dia}/${mes}/${ano}`
}

// hoje no formato da API: "2026-12-20"
export function hojeIso(): string {
  const agora = new Date()
  const mes = String(agora.getMonth() + 1).padStart(2, '0')
  const dia = String(agora.getDate()).padStart(2, '0')
  return `${agora.getFullYear()}-${mes}-${dia}`
}

// --- mês ("2026-12") -------------------------------------------------------

export function mesAtual(): string {
  return hojeIso().slice(0, 7)
}

// somarMeses("2026-12", 1) -> "2027-01"
export function somarMeses(mes: string, quantidade: number): string {
  const [ano, numero] = mes.split('-').map(Number)
  const total = ano * 12 + (numero - 1) + quantidade
  return `${Math.floor(total / 12)}-${String((total % 12) + 1).padStart(2, '0')}`
}

const NOMES_MESES = ['Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
  'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro']

// "2026-12" -> "Dezembro de 2026"
export function nomeDoMes(mes: string): string {
  const [ano, numero] = mes.split('-').map(Number)
  return `${NOMES_MESES[numero - 1]} de ${ano}`
}

// "2026-12" -> "Dez/26" (para os rótulos curtos dos gráficos)
export function mesCurto(mes: string): string {
  const [ano, numero] = mes.split('-').map(Number)
  return `${NOMES_MESES[numero - 1].slice(0, 3)}/${String(ano).slice(2)}`
}

// o que a pessoa digita no campo valor -> número
// "50,25" -> 50.25 · "1.234,56" -> 1234.56 · "50.25" -> 50.25 · "abc" -> NaN
export function lerValor(texto: string): number {
  const limpo = texto.trim().replace(/^R\$\s*/, '')
  if (limpo.includes(',')) {
    return Number(limpo.replace(/\./g, '').replace(',', '.'))
  }
  return Number(limpo)
}

// --- tipo de conta -------------------------------------------------------------

export const NOMES_TIPO_CONTA: Record<TipoConta, string> = {
  CONTA_CORRENTE: 'Conta corrente',
  POUPANCA: 'Poupança',
  CARTAO_CREDITO: 'Cartão de crédito',
  DINHEIRO: 'Dinheiro',
}
