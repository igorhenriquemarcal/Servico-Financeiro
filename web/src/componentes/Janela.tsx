import { useEffect, type ReactNode } from 'react'

// janela (modal) por cima da página. Fecha com Esc ou clicando no fundo escuro.
export function Janela({ titulo, aoFechar, children }: {
  titulo: string
  aoFechar: () => void
  children: ReactNode
}) {
  // tecla Esc fecha a janela
  useEffect(() => {
    const aoTeclar = (e: KeyboardEvent) => e.key === 'Escape' && aoFechar()
    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar) // "limpeza" ao fechar
  }, [aoFechar])

  return (
    <div className="fixed inset-0 z-10 flex items-center justify-center bg-slate-900/40 p-4 backdrop-blur-sm" onClick={aoFechar}>
      {/* stopPropagation: clique DENTRO da janela não "vaza" para o fundo (senão fecharia) */}
      <div role="dialog" aria-modal="true" aria-labelledby="titulo-janela"
           className="w-full max-w-md rounded-3xl bg-white p-7 shadow-xl" onClick={(e) => e.stopPropagation()}>
        <h2 id="titulo-janela" className="text-lg font-semibold text-slate-900">{titulo}</h2>
        {children}
      </div>
    </div>
  )
}
