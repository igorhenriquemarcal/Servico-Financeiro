import type { ReactNode } from 'react'

// estilo padrão de input/select dos formulários
// (a classe "campo" está no index.css)
export const ESTILO_CAMPO = 'campo'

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
