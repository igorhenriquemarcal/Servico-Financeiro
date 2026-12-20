import { NavLink, Outlet } from 'react-router'

import { useSessao } from '../autenticacao/useSessao'

// a "moldura" das páginas logadas: cabeçalho com menu em cima, a página escolhida embaixo
export function Layout() {
  const { usuario, sair } = useSessao()

  // NavLink sabe se é a página atual (isActive) e muda a cor do item do menu
  const item = ({ isActive }: { isActive: boolean }) =>
    `whitespace-nowrap rounded-lg px-3 py-1.5 text-sm font-medium ${isActive ? 'bg-emerald-50 text-emerald-700' : 'text-slate-600 hover:bg-slate-100'}`

  return (
    <div className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3">
          <div className="flex min-w-0 items-center gap-6">
            <span className="whitespace-nowrap font-semibold text-slate-900">Serviço Financeiro</span>
            {/* tela estreita: o menu rola para o lado em vez de quebrar linha */}
            <nav className="flex gap-1 overflow-x-auto [scrollbar-width:none]">
              <NavLink to="/resumo" className={item}>Resumo</NavLink>
              <NavLink to="/lancamentos" className={item}>Lançamentos</NavLink>
              <NavLink to="/contas" className={item}>Contas</NavLink>
              <NavLink to="/orcamentos" className={item}>Orçamento</NavLink>
              <NavLink to="/categorias" className={item}>Categorias</NavLink>
            </nav>
          </div>
          <div className="flex items-center gap-3 text-sm">
            <span className="hidden whitespace-nowrap text-slate-600 lg:inline" title={usuario?.email}>{usuario?.nome}</span>
            <button onClick={sair} className="rounded-lg px-3 py-1.5 text-slate-700 hover:bg-slate-100">
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  )
}
