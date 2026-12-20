import { useEffect, useState } from 'react'
import { Pencil, Plus, Target, Trash2 } from 'lucide-react'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, Orcamento, ResumoOrcamentos } from '../api/tipos'
import { FormularioOrcamento } from '../componentes/FormularioOrcamento'
import { SeletorMes } from '../componentes/SeletorMes'
import { mesAtual, moeda, nomeDoMes } from '../util/formato'

type Resultado = { chave: string; resumo: ResumoOrcamentos | null; erro: string | null }
type Edicao = { modo: 'fechado' } | { modo: 'novo' } | { modo: 'editar'; orcamento: Orcamento }

// a cor conta a história: tranquilo, atenção, estourou
function corDaBarra(percentual: number): string {
  if (percentual > 100) return 'bg-red-500'
  if (percentual >= 80) return 'bg-amber-400'
  return 'bg-destaque'
}

export function Orcamentos() {
  const [mes, setMes] = useState(mesAtual)
  const [versao, setVersao] = useState(0)
  const [resultado, setResultado] = useState<Resultado>({ chave: '', resumo: null, erro: null })
  const [despesas, setDespesas] = useState<Categoria[]>([])
  const [edicao, setEdicao] = useState<Edicao>({ modo: 'fechado' })

  // mesmo truque da tela de lançamentos: se o resultado é de outra chave, ainda está carregando
  const chave = `${mes}&v=${versao}`
  const carregando = resultado.chave !== chave

  useEffect(() => {
    let cancelado = false
    api<ResumoOrcamentos>(`/orcamentos?mes=${mes}`)
      .then((r) => !cancelado && setResultado({ chave, resumo: r, erro: null }))
      .catch((e) => !cancelado && setResultado({
        chave, resumo: null, erro: e instanceof ErroApi ? e.message : 'Não foi possível carregar.',
      }))
    return () => { cancelado = true }
    // eslint-disable-next-line react-hooks/exhaustive-deps -- a chave já resume mes + versao
  }, [chave])

  // as categorias de despesa (para o "Novo orçamento")
  useEffect(() => {
    api<Categoria[]>('/categorias?tipo=DESPESA').then(setDespesas).catch(() => setDespesas([]))
  }, [versao])

  async function excluir(orcamento: Orcamento) {
    if (!window.confirm(`Excluir o orçamento de "${orcamento.categoriaNome}" em ${nomeDoMes(mes)}?`)) {
      return
    }
    try {
      await api(`/orcamentos/${orcamento.id}`, { metodo: 'DELETE' })
      setVersao((v) => v + 1)
    } catch (e) {
      window.alert(e instanceof ErroApi ? e.message : 'Não foi possível excluir.')
    }
  }

  function aoSalvar() {
    setEdicao({ modo: 'fechado' })
    setVersao((v) => v + 1)
  }

  const resumo = resultado.chave === chave ? resultado.resumo : null
  // categorias que ainda não têm limite neste mês
  const usadas = new Set(resumo?.orcamentos.map((o) => o.categoriaId))
  const livres = despesas.filter((c) => !usadas.has(c.id))

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h2 className="titulo-pagina">Orçamento</h2>
        <button onClick={() => setEdicao({ modo: 'novo' })} disabled={!resumo || livres.length === 0}
                title={resumo && livres.length === 0 ? 'Todas as categorias de despesa já têm orçamento neste mês' : undefined}
                className="botao-primario">
          <Plus size={16} strokeWidth={2.5} /> Novo orçamento
        </button>
      </div>

      <div className="mt-5">
        <SeletorMes mes={mes} aoMudar={setMes} />
      </div>

      {resultado.erro && !carregando ? (
        <p role="alert" className="cartao mt-4 p-6 text-center text-red-700">{resultado.erro}</p>
      ) : !resumo ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : resumo.orcamentos.length === 0 ? (
        <div className="cartao mt-4 p-8 text-center">
          <p className="font-medium text-slate-800">Nenhum orçamento em {nomeDoMes(mes).toLowerCase()}.</p>
          <p className="mt-1 text-sm text-slate-500">
            Defina quanto quer gastar, no máximo, em cada categoria. Ex.: Alimentação até R$ 800,00.
          </p>
        </div>
      ) : (
        <>
          {/* total do mês: o cartão escuro, igual ao saldo do Resumo */}
          <div className="relative mt-4 overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-lime-900 p-6 text-white">
            <div className="flex flex-wrap items-end justify-between gap-2">
              <div>
                <p className="text-sm text-slate-300">Gasto no mês</p>
                <p className="mt-1 text-3xl font-semibold tabular-nums">
                  {moeda(resumo.totalGasto)}
                  <span className="text-base font-normal text-slate-400"> de {moeda(resumo.totalLimite)}</span>
                </p>
              </div>
              <Restante valor={resumo.totalRestante} escuro />
            </div>
            <Barra percentual={resumo.percentual} escuro />
            <div aria-hidden className="absolute -right-10 -top-10 h-32 w-32 rounded-full bg-destaque/20 blur-2xl" />
          </div>

          {/* um cartão por categoria, em 2 colunas na tela larga */}
          <ul className="mt-4 grid gap-4 md:grid-cols-2">
            {resumo.orcamentos.map((o) => (
              <li key={o.id} className="cartao p-5">
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-center gap-3">
                    <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-slate-100 text-slate-600">
                      <Target size={17} />
                    </span>
                    <div>
                      <p className="font-semibold text-slate-900">{o.categoriaNome}</p>
                      <p className="text-sm tabular-nums text-slate-500">
                        {moeda(o.gasto)} de {moeda(o.limite)}
                      </p>
                    </div>
                  </div>
                  <div className="flex shrink-0">
                    <button onClick={() => setEdicao({ modo: 'editar', orcamento: o })} title="Alterar limite"
                            aria-label={`Alterar limite de ${o.categoriaNome}`} className="botao-icone"><Pencil size={15} /></button>
                    <button onClick={() => excluir(o)} title="Excluir" aria-label={`Excluir orçamento de ${o.categoriaNome}`}
                            className="botao-icone hover:bg-red-50 hover:text-red-600"><Trash2 size={15} /></button>
                  </div>
                </div>
                <Barra percentual={o.percentual} />
                <div className="mt-2 flex items-center justify-between">
                  <span className="text-xs font-medium tabular-nums text-slate-500">{o.percentual.toLocaleString('pt-BR')}%</span>
                  <Restante valor={o.restante} />
                </div>
              </li>
            ))}
          </ul>
        </>
      )}

      {edicao.modo !== 'fechado' && (
        <FormularioOrcamento
          mes={mes}
          orcamento={edicao.modo === 'editar' ? edicao.orcamento : undefined}
          categoriasLivres={livres}
          aoFechar={() => setEdicao({ modo: 'fechado' })}
          aoSalvar={aoSalvar}
        />
      )}
    </div>
  )
}

// escuro = desenhada em cima do cartão escuro (o "trilho" fica translúcido)
function Barra({ percentual, escuro = false }: { percentual: number; escuro?: boolean }) {
  return (
    <div className={`mt-4 h-3 overflow-hidden rounded-full ${escuro ? 'bg-white/10' : 'bg-slate-100'}`} role="progressbar"
         aria-valuenow={percentual} aria-valuemin={0} aria-valuemax={100}>
      {/* a barra para em 100% de largura mesmo quando estoura: o vermelho já avisa */}
      <div className={`h-full rounded-full ${corDaBarra(percentual)}`} style={{ width: `${Math.min(percentual, 100)}%` }} />
    </div>
  )
}

function Restante({ valor, escuro = false }: { valor: number; escuro?: boolean }) {
  return valor < 0
    ? <span className={`text-sm font-medium ${escuro ? 'text-red-300' : 'text-red-600'}`}>Passou {moeda(-valor)}</span>
    : <span className={`text-sm ${escuro ? 'text-slate-300' : 'text-slate-600'}`}>Faltam {moeda(valor)}</span>
}
