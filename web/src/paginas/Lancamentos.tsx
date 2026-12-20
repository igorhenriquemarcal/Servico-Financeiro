import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, Conta, Lancamento, Pagina, TipoCategoria } from '../api/tipos'
import { FormularioLancamento } from '../componentes/FormularioLancamento'
import { data, mesAtual, moeda, nomeDoMes, somarMeses } from '../util/formato'

const TAMANHO_PAGINA = 20

type Resultado = {
  chave: string // de qual pedido é este resultado (ver "carregando" abaixo)
  pagina: Pagina<Lancamento> | null
  erro: string | null
}

// o formulário pode estar fechado, aberto para criar, ou aberto para editar um lançamento
type Edicao = { modo: 'fechado' } | { modo: 'novo' } | { modo: 'editar'; lancamento: Lancamento }

export function Lancamentos() {
  // filtros
  const [mes, setMes] = useState(mesAtual)
  const [tipo, setTipo] = useState<TipoCategoria | ''>('')
  const [contaId, setContaId] = useState('')
  const [categoriaId, setCategoriaId] = useState('')
  const [pagina, setPagina] = useState(0)
  // aumenta a cada criação/edição/exclusão: força a lista a buscar de novo
  const [versao, setVersao] = useState(0)

  const [contas, setContas] = useState<Conta[]>([])
  const [categorias, setCategorias] = useState<Categoria[]>([])
  const [resultado, setResultado] = useState<Resultado>({ chave: '', pagina: null, erro: null })
  const [edicao, setEdicao] = useState<Edicao>({ modo: 'fechado' })

  // contas e categorias: carregadas uma vez, para os filtros e o formulário
  useEffect(() => {
    api<Conta[]>('/contas').then(setContas).catch(() => setContas([]))
    api<Categoria[]>('/categorias').then(setCategorias).catch(() => setCategorias([]))
  }, [versao])

  // monta a URL com os filtros que estão preenchidos: /lancamentos?mes=2026-12&tipo=DESPESA&pagina=0...
  const parametros = new URLSearchParams({ mes, pagina: String(pagina), tamanho: String(TAMANHO_PAGINA) })
  if (tipo) parametros.set('tipo', tipo)
  if (contaId) parametros.set('contaId', contaId)
  if (categoriaId) parametros.set('categoriaId', categoriaId)
  const chave = `${parametros}&v=${versao}`

  // "carregando" não precisa de um useState próprio: se o resultado guardado
  // é de outro pedido (outra chave), a resposta do pedido atual ainda não chegou
  const carregando = resultado.chave !== chave

  // useEffect: roda de novo sempre que a chave (os filtros) muda
  useEffect(() => {
    let cancelado = false // se o filtro mudar antes da resposta chegar, ignoramos a resposta velha
    api<Pagina<Lancamento>>(`/lancamentos?${parametros}`)
      .then((p) => !cancelado && setResultado({ chave, pagina: p, erro: null }))
      .catch((e) => !cancelado && setResultado({
        chave, pagina: null, erro: e instanceof ErroApi ? e.message : 'Não foi possível carregar.',
      }))
    return () => { cancelado = true }
    // eslint-disable-next-line react-hooks/exhaustive-deps -- a chave já resume os parâmetros
  }, [chave])

  // mudar um filtro volta para a primeira página
  function filtrar(acao: () => void) {
    acao()
    setPagina(0)
  }

  async function excluir(lancamento: Lancamento) {
    if (!window.confirm(`Excluir "${lancamento.descricao}" (${moeda(lancamento.valor)})?`)) {
      return
    }
    try {
      await api(`/lancamentos/${lancamento.id}`, { metodo: 'DELETE' })
      setVersao((v) => v + 1)
    } catch (e) {
      window.alert(e instanceof ErroApi ? e.message : 'Não foi possível excluir.')
    }
  }

  function aoSalvar(salvo: Lancamento) {
    setEdicao({ modo: 'fechado' })
    // pula para o mês do lançamento salvo, para a pessoa ver ele na lista
    setMes(salvo.data.slice(0, 7))
    setPagina(0)
    setVersao((v) => v + 1)
  }

  const lista = resultado.pagina
  const categoriasDoFiltro = categorias.filter((c) => !tipo || c.tipo === tipo)
  const semContas = contas.length === 0

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold text-slate-900">Lançamentos</h1>
        <button
          onClick={() => setEdicao({ modo: 'novo' })}
          disabled={semContas}
          title={semContas ? 'Crie uma conta antes de lançar' : undefined}
          className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700 disabled:opacity-50"
        >
          + Novo lançamento
        </button>
      </div>

      {semContas && (
        <p className="mt-4 rounded-lg bg-amber-50 px-4 py-3 text-sm text-amber-800">
          Você ainda não tem nenhuma conta (banco, carteira, cartão).{' '}
          <Link to="/contas" className="font-medium underline">Cadastre uma conta</Link> para começar a lançar.
        </p>
      )}

      {/* filtros */}
      <div className="mt-6 flex flex-wrap items-center gap-3 rounded-xl bg-white p-3 shadow-sm ring-1 ring-slate-200">
        <div className="flex items-center gap-1">
          <button onClick={() => filtrar(() => setMes(somarMeses(mes, -1)))} aria-label="Mês anterior"
                  className="rounded-lg px-2 py-1 text-slate-600 hover:bg-slate-100">‹</button>
          <span className="w-40 text-center font-medium text-slate-800">{nomeDoMes(mes)}</span>
          <button onClick={() => filtrar(() => setMes(somarMeses(mes, 1)))} aria-label="Próximo mês"
                  className="rounded-lg px-2 py-1 text-slate-600 hover:bg-slate-100">›</button>
        </div>

        <select value={tipo} aria-label="Tipo" className="rounded-lg border border-slate-300 px-2 py-1.5 text-sm"
                onChange={(e) => filtrar(() => { setTipo(e.target.value as TipoCategoria | ''); setCategoriaId('') })}>
          <option value="">Despesas e receitas</option>
          <option value="DESPESA">Só despesas</option>
          <option value="RECEITA">Só receitas</option>
        </select>

        <select value={contaId} aria-label="Conta" className="rounded-lg border border-slate-300 px-2 py-1.5 text-sm"
                onChange={(e) => filtrar(() => setContaId(e.target.value))}>
          <option value="">Todas as contas</option>
          {contas.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>

        <select value={categoriaId} aria-label="Categoria" className="rounded-lg border border-slate-300 px-2 py-1.5 text-sm"
                onChange={(e) => filtrar(() => setCategoriaId(e.target.value))}>
          <option value="">Todas as categorias</option>
          {/* optgroup separa despesas e receitas: existem dois "Outros", um de cada tipo */}
          {(['DESPESA', 'RECEITA'] as const).filter((t) => !tipo || t === tipo).map((t) => (
            <optgroup key={t} label={t === 'DESPESA' ? 'Despesas' : 'Receitas'}>
              {categoriasDoFiltro.filter((c) => c.tipo === t)
                .map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </optgroup>
          ))}
        </select>
      </div>

      {/* lista */}
      <div className="mt-4 overflow-hidden rounded-xl bg-white shadow-sm ring-1 ring-slate-200">
        {resultado.erro && !carregando ? (
          <p role="alert" className="p-6 text-center text-red-700">{resultado.erro}</p>
        ) : !lista || (carregando && lista.conteudo.length === 0) ? (
          <p className="p-6 text-center text-slate-500">Carregando...</p>
        ) : lista.conteudo.length === 0 ? (
          <p className="p-6 text-center text-slate-500">Nenhum lançamento em {nomeDoMes(mes).toLowerCase()}.</p>
        ) : (
          <table className={`w-full text-sm ${carregando ? 'opacity-60' : ''}`}>
            <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-4 py-2 font-medium">Data</th>
                <th className="px-4 py-2 font-medium">Descrição</th>
                <th className="hidden px-4 py-2 font-medium md:table-cell">Categoria</th>
                <th className="hidden px-4 py-2 font-medium md:table-cell">Conta</th>
                <th className="px-4 py-2 text-right font-medium">Valor</th>
                <th className="px-4 py-2"><span className="sr-only">Ações</span></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {lista.conteudo.map((l) => (
                <tr key={l.id} className="hover:bg-slate-50">
                  <td className="whitespace-nowrap px-4 py-2 text-slate-600">{data(l.data)}</td>
                  <td className="px-4 py-2 text-slate-900">{l.descricao}</td>
                  <td className="hidden px-4 py-2 text-slate-600 md:table-cell">{l.categoriaNome}</td>
                  <td className="hidden px-4 py-2 text-slate-600 md:table-cell">{l.contaNome}</td>
                  {/* despesa em vermelho com "−", receita em verde com "+" */}
                  <td className={`whitespace-nowrap px-4 py-2 text-right font-medium tabular-nums ${l.tipo === 'DESPESA' ? 'text-red-600' : 'text-emerald-700'}`}>
                    {l.tipo === 'DESPESA' ? '− ' : '+ '}{moeda(l.valor)}
                  </td>
                  <td className="whitespace-nowrap px-4 py-2 text-right">
                    <button onClick={() => setEdicao({ modo: 'editar', lancamento: l })}
                            className="rounded px-2 py-1 text-slate-600 hover:bg-slate-100">Editar</button>
                    <button onClick={() => excluir(l)}
                            className="rounded px-2 py-1 text-red-600 hover:bg-red-50">Excluir</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {/* paginação: só aparece quando há mais de uma página */}
      {lista && lista.totalPaginas > 1 && (
        <div className="mt-4 flex items-center justify-between text-sm text-slate-600">
          <span>{lista.totalElementos} lançamentos</span>
          <div className="flex items-center gap-2">
            <button onClick={() => setPagina(pagina - 1)} disabled={pagina === 0}
                    className="rounded-lg px-3 py-1.5 hover:bg-slate-100 disabled:opacity-40">‹ Anterior</button>
            <span>Página {pagina + 1} de {lista.totalPaginas}</span>
            <button onClick={() => setPagina(pagina + 1)} disabled={pagina + 1 >= lista.totalPaginas}
                    className="rounded-lg px-3 py-1.5 hover:bg-slate-100 disabled:opacity-40">Próxima ›</button>
          </div>
        </div>
      )}

      {edicao.modo !== 'fechado' && (
        <FormularioLancamento
          lancamento={edicao.modo === 'editar' ? edicao.lancamento : undefined}
          contas={contas}
          categorias={categorias}
          aoFechar={() => setEdicao({ modo: 'fechado' })}
          aoSalvar={aoSalvar}
        />
      )}
    </div>
  )
}
