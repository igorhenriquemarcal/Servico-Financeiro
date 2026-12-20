import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import {
  Bar, BarChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts'

import { api, ErroApi } from '../api/cliente'
import type { Dashboard as DadosDashboard } from '../api/tipos'
import { mesAtual, mesCurto, moeda, nomeDoMes, somarMeses } from '../util/formato'

type Resultado = { chave: string; dados: DadosDashboard | null; erro: string | null }

// uma cor para cada fatia da rosca (se tiver mais categorias que cores, elas se repetem)
const CORES = ['#10b981', '#3b82f6', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#84cc16', '#64748b']

export function Dashboard() {
  const [mes, setMes] = useState(mesAtual)
  const [resultado, setResultado] = useState<Resultado>({ chave: '', dados: null, erro: null })

  const carregando = resultado.chave !== mes

  useEffect(() => {
    let cancelado = false
    api<DadosDashboard>(`/dashboard?mes=${mes}`)
      .then((d) => !cancelado && setResultado({ chave: mes, dados: d, erro: null }))
      .catch((e) => !cancelado && setResultado({
        chave: mes, dados: null, erro: e instanceof ErroApi ? e.message : 'Não foi possível carregar.',
      }))
    return () => { cancelado = true }
  }, [mes])

  const dados = carregando ? null : resultado.dados

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold text-slate-900">Resumo</h1>
        <div className="flex items-center gap-1">
          <button onClick={() => setMes(somarMeses(mes, -1))} aria-label="Mês anterior"
                  className="rounded-lg px-2 py-1 text-slate-600 hover:bg-slate-100">‹</button>
          <span className="w-40 text-center font-medium text-slate-800">{nomeDoMes(mes)}</span>
          <button onClick={() => setMes(somarMeses(mes, 1))} aria-label="Próximo mês"
                  className="rounded-lg px-2 py-1 text-slate-600 hover:bg-slate-100">›</button>
        </div>
      </div>

      {resultado.erro && !carregando ? (
        <p role="alert" className="mt-6 rounded-xl bg-white p-6 text-center text-red-700 ring-1 ring-slate-200">{resultado.erro}</p>
      ) : !dados ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : (
        <>
          {/* os 4 números principais */}
          <div className="mt-6 grid grid-cols-2 gap-4 lg:grid-cols-4">
            <Cartao titulo="Receitas" valor={dados.receitas} cor="text-emerald-700" />
            <Cartao titulo="Despesas" valor={dados.despesas} cor="text-red-600" />
            <Cartao titulo="Resultado do mês" valor={dados.resultado}
                    cor={dados.resultado < 0 ? 'text-red-600' : 'text-slate-900'}
                    dica={dados.resultado < 0 ? 'Gastou mais do que ganhou' : 'Receitas menos despesas'} />
            <Cartao titulo="Saldo das contas" valor={dados.saldoContas}
                    cor={dados.saldoContas < 0 ? 'text-red-600' : 'text-slate-900'} dica="Hoje, somando todas" />
          </div>

          <div className="mt-4 grid gap-4 lg:grid-cols-2">
            {/* rosca: para onde foi o dinheiro */}
            <section className="rounded-xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
              <h2 className="font-medium text-slate-900">Gastos por categoria</h2>
              {dados.gastosPorCategoria.length === 0 ? (
                <p className="py-16 text-center text-sm text-slate-500">
                  Nenhuma despesa em {nomeDoMes(mes).toLowerCase()}.{' '}
                  <Link to="/lancamentos" className="text-emerald-700 underline">Lançar uma despesa</Link>
                </p>
              ) : (
                <div className="mt-2 flex flex-col items-center gap-4 sm:flex-row">
                  <div className="h-56 w-56 shrink-0">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        {/* innerRadius vazio no meio = rosca em vez de pizza */}
                        <Pie data={dados.gastosPorCategoria} dataKey="valor" nameKey="nome"
                             innerRadius="55%" outerRadius="90%" paddingAngle={2}>
                          {dados.gastosPorCategoria.map((g, i) => (
                            <Cell key={g.categoriaId} fill={CORES[i % CORES.length]} />
                          ))}
                        </Pie>
                        <Tooltip formatter={(valor) => moeda(Number(valor))} />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                  {/* legenda feita à mão: dá para mostrar valor e % lado a lado */}
                  <ul className="w-full space-y-1.5 text-sm">
                    {dados.gastosPorCategoria.map((g, i) => (
                      <li key={g.categoriaId} className="flex items-center gap-2">
                        <span className="h-3 w-3 shrink-0 rounded-sm" style={{ backgroundColor: CORES[i % CORES.length] }} />
                        <span className="flex-1 truncate text-slate-700">{g.nome}</span>
                        <span className="tabular-nums text-slate-900">{moeda(g.valor)}</span>
                        <span className="w-12 text-right tabular-nums text-slate-500">
                          {g.percentual.toLocaleString('pt-BR')}%
                        </span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </section>

            {/* barras: como vêm sendo os últimos meses */}
            <section className="rounded-xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
              <h2 className="font-medium text-slate-900">Últimos 6 meses</h2>
              <div className="mt-2 h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={dados.evolucao} margin={{ top: 8, right: 8, left: 8, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                    <XAxis dataKey="mes" tickFormatter={mesCurto} tick={{ fontSize: 12, fill: '#64748b' }} />
                    {/* eixo em milhares para caber: 5000 -> "5 mil" */}
                    <YAxis width={56} tick={{ fontSize: 12, fill: '#64748b' }}
                           tickFormatter={(v: number) => v >= 1000 ? `${(v / 1000).toLocaleString('pt-BR')} mil` : String(v)} />
                    <Tooltip formatter={(valor) => moeda(Number(valor))} labelFormatter={(m) => nomeDoMes(String(m))} />
                    <Legend wrapperStyle={{ fontSize: 13 }} />
                    <Bar dataKey="receitas" name="Receitas" fill="#10b981" radius={[4, 4, 0, 0]} />
                    <Bar dataKey="despesas" name="Despesas" fill="#ef4444" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>
          </div>
        </>
      )}
    </div>
  )
}

function Cartao({ titulo, valor, cor, dica }: { titulo: string; valor: number; cor: string; dica?: string }) {
  return (
    <div className="rounded-xl bg-white p-4 shadow-sm ring-1 ring-slate-200">
      <p className="text-sm text-slate-500">{titulo}</p>
      <p className={`mt-1 text-xl font-semibold tabular-nums sm:text-2xl ${cor}`}>{moeda(valor)}</p>
      {dica && <p className="mt-0.5 text-xs text-slate-400">{dica}</p>}
    </div>
  )
}
