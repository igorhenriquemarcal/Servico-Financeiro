import type { ReactNode } from 'react'

// estilo padrão de input/select dos formulários
export const ESTILO_CAMPO =
  'mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20'

// rótulo + campo + (erro em vermelho OU dica em cinza) embaixo.
// Usado em todos os formulários do site: mudou aqui, muda em todos.
export function Campo({ id, rotulo, erro, dica, children }: {
  id: string
  rotulo: string
  erro?: string
  dica?: string
  children: ReactNode
}) {
  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium text-slate-700">{rotulo}</label>
      {children}
      {erro
        ? <p className="mt-1 text-sm text-red-600">{erro}</p>
        : dica && <p className="mt-1 text-xs text-slate-500">{dica}</p>}
    </div>
  )
}
