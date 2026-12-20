import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import {
  ArrowDownLeft, ArrowUpRight, Scale, TrendingDown, TrendingUp, Wallet, type LucideIcon,
} from 'lucide-react'
import { Bar, BarChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

import { api, ErroApi } from '../api/cliente'
import type { Dashboard as DadosDashboard, Lancamento, Pagina } from '../api/tipos'
import { SeletorMes } from '../componentes/SeletorMes'
import { data, mesAtual, mesCurto, moeda, nomeDoMes } from '../util/formato'

type Resultado = {
  chave: string
  dados: DadosDashboard | null
  ultimos: Lancamento[]
  erro: string | null
}

// cores das fatias da rosca, na mesma "família" do visual (limão, escuro, tons suaves)
const CORES = ['#c6f04a', '#0f172a', '#38bdf8', '#f59e0b', '#a78bfa', '#fb7185', '#2dd4bf', '#94a3b8']

// balão escuro do gráfico (como o "$8,689.20" da referência)
const ESTILO_BALAO = {
  contentStyle: { background: '#0f172a', border: 'none', borderRadius: 12, padding: '8px 12px' },
  labelStyle: { color: '#fff', fontWeight: 600, marginBottom: 4 },
  itemStyle: { color: '#e2e8f0' },
}

const QUANTOS_ULTIMOS = 6

// opções de período do gráfico de barras
const PERIODOS = [3, 6, 12] as const
type Periodo = (typeof PERIODOS)[number] // 3 | 6 | 12

export function Dashboard() {
  const [mes, setMes] = useState(mesAtual)
  const [periodo, setPeriodo] = useState<Periodo>(6)
  const [resultado, setResultado] = useState<Resultado>({ chave: '', dados: null, ultimos: [], erro: null })

  // a chave junta mês e período: mudar qualquer um dos dois busca de novo
  const chave = `${mes}|${periodo}`
  const carregando = resultado.chave !== chave

  useEffect(() => {
    let cancelado = false
    // Promise.all: faz os 2 pedidos AO MESMO TEMPO e espera os dois chegarem
    Promise.all([
      api<DadosDashboard>(`/dashboard?mes=${mes}&meses=${periodo}`),
      api<Pagina<Lancamento>>(`/lancamentos?mes=${mes}&tamanho=${QUANTOS_ULTIMOS}`),
    ])
      .then(([d, pagina]) => !cancelado && setResultado({ chave, dados: d, ultimos: pagina.conteudo, erro: null }))
      .catch((e) => !cancelado && setResultado({
        chave, dados: null, ultimos: [], erro: e instanceof ErroApi ? e.message : 'Não foi possível carregar.',
      }))
    return () => { cancelado = true }
  }, [chave]) // eslint-disable-line react-hooks/exhaustive-deps -- a chave já resume mes e periodo

  // enquanto carrega, continua mostrando os números anteriores (meio apagados), sem piscar a tela toda
  const dados = resultado.dados
  // o mês anterior está na evolução (penúltimo item), para comparar
  const anterior = dados?.evolucao.at(-2)

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h2 className="titulo-pagina">Resumo do mês</h2>
        <SeletorMes mes={mes} aoMudar={setMes} />
      </div>

      {resultado.erro && !carregando ? (
        <p role="alert" className="cartao mt-6 p-6 text-center text-red-700">{resultado.erro}</p>
      ) : !dados ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : (
        <div className={`transition-opacity ${carregando ? 'opacity-60' : ''}`}>
          {/* os 4 números principais */}
          <div className="mt-5 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <Cartao titulo="Receitas" valor={dados.receitas} icone={TrendingUp} corIcone="bg-emerald-50 text-emerald-600"
                    variacao={variacao(dados.receitas, anterior?.receitas)} subirEhBom />
            <Cartao titulo="Despesas" valor={dados.despesas} icone={TrendingDown} corIcone="bg-red-50 text-red-500"
                    variacao={variacao(dados.despesas, anterior?.despesas)} subirEhBom={false} />
            <Cartao titulo="Resultado do mês" valor={dados.resultado} icone={Scale} corIcone="bg-sky-50 text-sky-600"
                    dica={dados.resultado < 0 ? 'Gastou mais do que ganhou' : 'Receitas menos despesas'} />

            {/* saldo: o cartão escuro, como o "cartão de crédito" da referência */}
            <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-lime-900 p-5 text-white">
              <div className="flex items-center gap-2 text-sm text-slate-300">
                <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-destaque">
                  <Wallet size={17} />
                </span>
                Saldo das contas
              </div>
              <p className={`mt-4 text-2xl font-semibold tabular-nums ${dados.saldoContas < 0 ? 'text-red-300' : ''}`}>
                {moeda(dados.saldoContas)}
              </p>
              <p className="mt-1 text-xs text-slate-400">Hoje, somando todas · <Link to="/contas" className="text-destaque hover:underline">ver contas</Link></p>
              {/* "brilho" decorativo no canto */}
              <div aria-hidden className="absolute -right-8 -top-8 h-28 w-28 rounded-full bg-destaque/20 blur-2xl" />
            </div>
          </div>

          <div className="mt-4 grid gap-4 lg:grid-cols-5">
            {/* rosca: para onde foi o dinheiro */}
            <section className="cartao p-5 lg:col-span-2">
              <h3 className="font-semibold text-slate-900">Gastos por categoria</h3>
              {dados.gastosPorCategoria.length === 0 ? (
                <p className="py-16 text-center text-sm text-slate-500">
                  Nenhuma despesa em {nomeDoMes(mes).toLowerCase()}.{' '}
                  <Link to="/lancamentos" className="link">Lançar uma despesa</Link>
                </p>
              ) : (
                <>
                  <div className="relative mx-auto mt-2 h-52 w-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        {/* innerRadius = buraco no meio: rosca em vez de pizza */}
                        <Pie data={dados.gastosPorCategoria} dataKey="valor" nameKey="nome"
                             innerRadius="62%" outerRadius="100%" paddingAngle={2} cornerRadius={6} stroke="none">
                          {dados.gastosPorCategoria.map((g, i) => (
                            <Cell key={g.categoriaId} fill={CORES[i % CORES.length]} />
                          ))}
                        </Pie>
                        <Tooltip formatter={(valor) => moeda(Number(valor))} {...ESTILO_BALAO} />
                      </PieChart>
                    </ResponsiveContainer>
                    {/* total no meio da rosca */}
                    <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
                      <span className="text-xs text-slate-500">Total</span>
                      <span className="text-lg font-semibold tabular-nums text-slate-900">{moeda(dados.despesas)}</span>
                    </div>
                  </div>
                  <ul className="mt-4 space-y-2 text-sm">
                    {dados.gastosPorCategoria.map((g, i) => (
                      <li key={g.categoriaId} className="flex items-center gap-2">
                        <span className="h-2.5 w-2.5 shrink-0 rounded-full" style={{ backgroundColor: CORES[i % CORES.length] }} />
                        <span className="flex-1 truncate text-slate-600">{g.nome}</span>
                        <span className="font-medium tabular-nums text-slate-900">{moeda(g.valor)}</span>
                        <span className="w-12 text-right text-xs tabular-nums text-slate-400">
                          {g.percentual.toLocaleString('pt-BR')}%
                        </span>
                      </li>
                    ))}
                  </ul>
                </>
              )}
            </section>

            {/* barras: os últimos meses, com o mês escolhido em destaque */}
            <section className="cartao p-5 lg:col-span-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-semibold text-slate-900">Últimos {periodo} meses</h3>
                {/* botões de período: o escolhido fica escuro */}
                <div role="group" aria-label="Período do gráfico" className="flex rounded-full bg-slate-100 p-1">
                  {PERIODOS.map((p) => (
                    <button key={p} onClick={() => setPeriodo(p)} aria-pressed={p === periodo}
                            className={`rounded-full px-3 py-1 text-xs font-semibold transition-colors ${
                              p === periodo ? 'bg-slate-900 text-white' : 'text-slate-500 hover:text-slate-900'}`}>
                      {p} meses
                    </button>
                  ))}
                </div>
              </div>
              <div className="mt-4 h-72">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={dados.evolucao} barGap={4} margin={{ top: 8, right: 4, left: 4, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="4 4" vertical={false} stroke="#e2e8f0" />
                    <XAxis dataKey="mes" tickFormatter={mesCurto} axisLine={false} tickLine={false}
                           tick={{ fontSize: 12, fill: '#64748b' }} />
                    {/* eixo em milhares para caber: 5000 -> "5 mil" */}
                    <YAxis width={52} axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#94a3b8' }}
                           tickFormatter={(v: number) => v >= 1000 ? `${(v / 1000).toLocaleString('pt-BR')} mil` : String(v)} />
                    <Tooltip cursor={{ fill: '#f1f5f9', radius: 12 }} formatter={(valor) => moeda(Number(valor))}
                             labelFormatter={(m) => nomeDoMes(String(m))} {...ESTILO_BALAO} />
                    {/* o texto da legenda fica cinza (senão "Receitas" sairia em limão, difícil de ler) */}
                    <Legend iconType="circle" wrapperStyle={{ fontSize: 13 }}
                            formatter={(nome) => <span className="text-slate-600">{nome}</span>} />
                    {/* Cell pinta cada barra: o último mês (o escolhido) forte, os outros clarinhos */}
                    <Bar dataKey="receitas" name="Receitas" fill="#c6f04a" radius={[8, 8, 8, 8]} maxBarSize={28}>
                      {dados.evolucao.map((m, i) => (
                        <Cell key={m.mes} fill={i === dados.evolucao.length - 1 ? '#c6f04a' : '#e8f7bd'} />
                      ))}
                    </Bar>
                    <Bar dataKey="despesas" name="Despesas" fill="#0f172a" radius={[8, 8, 8, 8]} maxBarSize={28}>
                      {dados.evolucao.map((m, i) => (
                        <Cell key={m.mes} fill={i === dados.evolucao.length - 1 ? '#0f172a' : '#cbd5e1'} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>
          </div>

          {/* os lançamentos mais recentes do mês */}
          <section className="cartao mt-4 p-5">
            <div className="flex items-center justify-between">
              <h3 className="font-semibold text-slate-900">Últimos lançamentos</h3>
              <Link to="/lancamentos" className="botao-secundario">Ver todos</Link>
            </div>
            {resultado.ultimos.length === 0 ? (
              <p className="py-8 text-center text-sm text-slate-500">Nenhum lançamento em {nomeDoMes(mes).toLowerCase()}.</p>
            ) : (
              <ul className="mt-2 divide-y divide-slate-100">
                {resultado.ultimos.map((l) => {
                  const receita = l.tipo === 'RECEITA'
                  return (
                    <li key={l.id} className="flex items-center gap-3 py-3">
                      <span className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full ${
                        receita ? 'bg-emerald-50 text-emerald-600' : 'bg-red-50 text-red-500'}`}>
                        {receita ? <ArrowDownLeft size={18} /> : <ArrowUpRight size={18} />}
                      </span>
                      <div className="min-w-0 flex-1">
                        <p className="truncate font-medium text-slate-900">{l.descricao}</p>
                        <p className="truncate text-xs text-slate-500">{l.categoriaNome} · {l.contaNome}</p>
                      </div>
                      <span className="hidden text-sm text-slate-500 sm:inline">{data(l.data)}</span>
                      <span className={`w-32 text-right font-semibold tabular-nums ${receita ? 'text-emerald-600' : 'text-slate-900'}`}>
                        {receita ? '+' : '−'} {moeda(l.valor)}
                      </span>
                    </li>
                  )
                })}
              </ul>
            )}
          </section>
        </div>
      )}
    </div>
  )
}

// quanto mudou em relação ao mês anterior, em % (null = não dá para comparar)
function variacao(atual: number, anterior: number | undefined): number | null {
  if (!anterior) return null // sem mês anterior ou anterior zerado: dividir por zero não faz sentido
  return ((atual - anterior) / anterior) * 100
}

function Cartao({ titulo, valor, icone: Icone, corIcone, variacao, subirEhBom, dica }: {
  titulo: string
  valor: number
  icone: LucideIcon
  corIcone: string
  variacao?: number | null
  subirEhBom?: boolean // receita subir = bom (verde); despesa subir = ruim (vermelho)
  dica?: string
}) {
  const temVariacao = variacao !== undefined && variacao !== null
  const bom = temVariacao && (variacao >= 0) === subirEhBom
  return (
    <div className="cartao p-5">
      <div className="flex items-center gap-2 text-sm text-slate-500">
        <span className={`flex h-8 w-8 items-center justify-center rounded-xl ${corIcone}`}><Icone size={17} /></span>
        {titulo}
      </div>
      <div className="mt-4 flex items-end justify-between gap-2">
        <p className={`text-2xl font-semibold tabular-nums ${valor < 0 ? 'text-red-600' : 'text-slate-900'}`}>{moeda(valor)}</p>
        {temVariacao && (
          <span title="Comparado ao mês anterior"
                className={`mb-1 rounded-full px-2 py-0.5 text-xs font-medium tabular-nums ${
                  bom ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-600'}`}>
            {variacao >= 0 ? '+' : ''}{variacao.toLocaleString('pt-BR', { maximumFractionDigits: 1 })}%
          </span>
        )}
      </div>
      <p className="mt-1 text-xs text-slate-400">{dica ?? 'Comparado ao mês anterior'}</p>
    </div>
  )
}
