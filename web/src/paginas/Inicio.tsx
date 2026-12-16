import { useSessao } from '../autenticacao/useSessao'

// página inicial (provisória): nas próximas etapas vira a tela de lançamentos
export function Inicio() {
  const { usuario, sair } = useSessao()

  return (
    <div className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-4 py-3">
          <span className="font-semibold text-slate-900">Serviço Financeiro</span>
          <div className="flex items-center gap-4 text-sm">
            <span className="text-slate-600">{usuario?.email}</span>
            <button onClick={sair} className="rounded-lg px-3 py-1.5 text-slate-700 hover:bg-slate-100">
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-10">
        <h1 className="text-2xl font-semibold text-slate-900">Olá, {usuario?.nome}! 👋</h1>
        <p className="mt-2 text-slate-600">
          Você está logado. Em breve, aqui vão aparecer seus lançamentos, contas e categorias.
        </p>
      </main>
    </div>
  )
}
