import { ArrowLeftRight, LayoutDashboard, LogOut, PiggyBank, Tags, Target, Wallet, type LucideIcon } from 'lucide-react'
import { useEffect, useRef } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router'

import { useSessao } from '../autenticacao/useSessao'

// os itens do menu: endereço, nome e ícone
const MENU: { para: string; nome: string; icone: LucideIcon }[] = [
  { para: '/resumo', nome: 'Resumo', icone: LayoutDashboard },
  { para: '/lancamentos', nome: 'Lançamentos', icone: ArrowLeftRight },
  { para: '/contas', nome: 'Contas', icone: Wallet },
  { para: '/orcamentos', nome: 'Orçamento', icone: Target },
  { para: '/categorias', nome: 'Categorias', icone: Tags },
]

// "Bom dia" / "Boa tarde" / "Boa noite" conforme a hora do computador
function saudacao(): string {
  const hora = new Date().getHours()
  if (hora < 12) return 'Bom dia'
  if (hora < 18) return 'Boa tarde'
  return 'Boa noite'
}

// "Igor Henrique Marçal" -> "IM" (para o círculo do avatar)
function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/)
  return ((partes[0]?.[0] ?? '') + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase()
}

// a "moldura" das páginas logadas: barra de ícones à esquerda, saudação em cima, a página escolhida no meio
export function Layout() {
  const { usuario, sair } = useSessao()
  const primeiroNome = usuario?.nome.trim().split(/\s+/)[0] ?? ''

  // no celular a barra rola para o lado: ao trocar de página, centraliza a aba ativa
  const { pathname } = useLocation()
  const menuRef = useRef<HTMLElement>(null)
  useEffect(() => {
    const menu = menuRef.current
    // NavLink marca a aba da página atual com aria-current="page"
    const ativa = menu?.querySelector<HTMLElement>('[aria-current="page"]')
    if (!menu || !ativa) return
    // na tela larga a barra é vertical e não rola: scrollWidth == clientWidth, nada acontece
    menu.scrollTo({ left: ativa.offsetLeft - (menu.clientWidth - ativa.offsetWidth) / 2, behavior: 'smooth' })
  }, [pathname])

  return (
    <div className="min-h-screen lg:flex">
      {/* barra lateral (tela larga) / barra no topo (tela estreita) */}
      <aside className="sticky top-0 z-10 bg-fundo/90 p-3 backdrop-blur lg:h-screen lg:p-5">
        <div className="flex items-center gap-2 rounded-full bg-white p-2 shadow-[0_1px_3px_rgba(15,23,42,0.05)]
                        lg:h-full lg:flex-col lg:gap-3 lg:py-4">
          {/* "logo": um quadrado limão com um cofrinho */}
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl bg-destaque text-slate-900"
               title="Serviço Financeiro">
            <PiggyBank size={20} strokeWidth={2.2} />
          </div>

          {/* relative: as posições das abas (offsetLeft) passam a ser contadas a partir da barra.
              mask: as pontas somem num degradê, mostrando que dá para rolar */}
          <nav ref={menuRef}
               className="relative flex min-w-0 flex-1 gap-1 overflow-x-auto [scrollbar-width:none]
                          [mask-image:linear-gradient(to_right,transparent,black_16px,black_calc(100%-16px),transparent)]
                          lg:mt-6 lg:flex-col lg:gap-2 lg:[mask-image:none]">
            {MENU.map(({ para, nome, icone: Icone }) => (
              // NavLink sabe se é a página atual (isActive): o item ativo vira um círculo escuro
              <NavLink key={para} to={para} title={nome} aria-label={nome}
                       className={({ isActive }) =>
                         `flex h-10 shrink-0 items-center justify-center gap-2 rounded-full px-3 text-sm font-medium outline-none transition-colors
                          focus-visible:ring-2 focus-visible:ring-destaque lg:w-10 lg:px-0 ${
                           isActive ? 'bg-slate-900 text-white' : 'text-slate-500 hover:bg-slate-100 hover:text-slate-900'}`}>
                <Icone size={19} />
                {/* tela estreita: nome ao lado do ícone; tela larga: só o ícone (o nome aparece ao passar o mouse) */}
                <span className="lg:hidden">{nome}</span>
              </NavLink>
            ))}
          </nav>

          <button onClick={sair} title="Sair" aria-label="Sair"
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-slate-500 transition-colors
                             hover:bg-red-50 hover:text-red-600">
            <LogOut size={19} />
          </button>
        </div>
      </aside>

      <div className="min-w-0 flex-1">
        <div className="mx-auto max-w-6xl px-4 pb-10 lg:px-6 lg:pt-5">
          {/* saudação + avatar */}
          <header className="flex items-start justify-between gap-4 py-4">
            <div>
              <h1 className="text-2xl font-semibold tracking-tight text-slate-900 sm:text-3xl">
                {saudacao()}, {primeiroNome}
              </h1>
              <p className="mt-1 text-sm text-slate-500">Acompanhe seus gastos, seu orçamento e o saldo das suas contas.</p>
            </div>
            <div title={`${usuario?.nome ?? ''} · ${usuario?.email ?? ''}`}
                 className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-slate-900 text-sm font-semibold text-destaque">
              {iniciais(usuario?.nome ?? '')}
            </div>
          </header>

          <main className="mt-2">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  )
}
