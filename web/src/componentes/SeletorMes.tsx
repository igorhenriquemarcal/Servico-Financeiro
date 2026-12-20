import { ChevronLeft, ChevronRight } from 'lucide-react'

import { nomeDoMes, somarMeses } from '../util/formato'

// ‹ Dezembro de 2026 ›  — a mesma pílula no Resumo, nos Lançamentos e no Orçamento
export function SeletorMes({ mes, aoMudar }: { mes: string; aoMudar: (novo: string) => void }) {
  return (
    <div className="cartao inline-flex items-center gap-1 p-1">
      <button onClick={() => aoMudar(somarMeses(mes, -1))} aria-label="Mês anterior"
              className="flex h-8 w-8 items-center justify-center rounded-full text-slate-600 hover:bg-slate-100">
        <ChevronLeft size={18} />
      </button>
      <span className="w-40 text-center text-sm font-semibold text-slate-800">{nomeDoMes(mes)}</span>
      <button onClick={() => aoMudar(somarMeses(mes, 1))} aria-label="Próximo mês"
              className="flex h-8 w-8 items-center justify-center rounded-full text-slate-600 hover:bg-slate-100">
        <ChevronRight size={18} />
      </button>
    </div>
  )
}
