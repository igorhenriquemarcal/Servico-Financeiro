import type { ReactNode } from 'react'

import { Logo } from './Logo'

// moldura das telas de quem ainda não entrou (login, cadastro, esqueci a senha...):
// logo + título + subtítulo + cartão branco no meio da tela + um rodapé opcional (links)
export function TelaPublica({ titulo, subtitulo, rodape, children }: {
  titulo: string
  subtitulo?: string
  rodape?: ReactNode
  children: ReactNode
}) {
  return (
    <main className="flex min-h-screen items-center justify-center px-4 py-10">
      <div className="w-full max-w-sm">
        <div className="flex justify-center"><Logo /></div>
        <h1 className="mt-4 text-center text-2xl font-semibold text-slate-900">{titulo}</h1>
        {subtitulo && <p className="mt-1 text-center text-sm text-slate-500">{subtitulo}</p>}
        <div className="cartao mt-8 p-7">{children}</div>
        {rodape && <p className="mt-6 text-center text-sm text-slate-600">{rodape}</p>}
      </div>
    </main>
  )
}
