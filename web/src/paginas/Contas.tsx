import { useEffect, useState } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Conta } from '../api/tipos'
import { FormularioConta } from '../componentes/FormularioConta'
import { moeda, NOMES_TIPO_CONTA } from '../util/formato'

type Edicao = { modo: 'fechado' } | { modo: 'nova' } | { modo: 'editar'; conta: Conta }

export function Contas() {
  const [contas, setContas] = useState<Conta[] | null>(null) // null = ainda carregando
  const [erro, setErro] = useState<string | null>(null)
  const [versao, setVersao] = useState(0) // aumenta para buscar de novo
  const [edicao, setEdicao] = useState<Edicao>({ modo: 'fechado' })

  useEffect(() => {
    api<Conta[]>('/contas')
      .then((lista) => { setContas(lista); setErro(null) })
      .catch((e) => setErro(e instanceof ErroApi ? e.message : 'Não foi possível carregar.'))
  }, [versao])

  async function excluir(conta: Conta) {
    if (!window.confirm(`Excluir a conta "${conta.nome}"?`)) {
      return
    }
    try {
      await api(`/contas/${conta.id}`, { metodo: 'DELETE' })
      setVersao((v) => v + 1)
    } catch (e) {
      // ex.: 409 "Esta conta tem lançamentos e não pode ser excluída..."
      window.alert(e instanceof ErroApi ? e.message : 'Não foi possível excluir.')
    }
  }

  function aoSalvar() {
    setEdicao({ modo: 'fechado' })
    setVersao((v) => v + 1)
  }

  // reduce: soma o saldo de todas as contas (começando do zero)
  const total = (contas ?? []).reduce((soma, c) => soma + c.saldoAtual, 0)

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold text-slate-900">Contas</h1>
        <button onClick={() => setEdicao({ modo: 'nova' })}
                className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700">
          + Nova conta
        </button>
      </div>

      {erro ? (
        <p role="alert" className="mt-6 rounded-xl bg-white p-6 text-center text-red-700 ring-1 ring-slate-200">{erro}</p>
      ) : contas === null ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : contas.length === 0 ? (
        <div className="mt-6 rounded-xl bg-white p-8 text-center ring-1 ring-slate-200">
          <p className="font-medium text-slate-800">Você ainda não tem nenhuma conta.</p>
          <p className="mt-1 text-sm text-slate-500">
            Cadastre onde seu dinheiro fica: banco, poupança, cartão de crédito ou a carteira.
          </p>
        </div>
      ) : (
        <>
          <div className="mt-6 rounded-xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
            <p className="text-sm text-slate-500">Saldo total</p>
            <p className={`mt-1 text-3xl font-semibold tabular-nums ${total < 0 ? 'text-red-600' : 'text-slate-900'}`}>
              {moeda(total)}
            </p>
          </div>

          <ul className="mt-4 grid gap-4 sm:grid-cols-2">
            {contas.map((c) => (
              <li key={c.id} className="rounded-xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="font-medium text-slate-900">{c.nome}</p>
                    <p className="text-sm text-slate-500">{NOMES_TIPO_CONTA[c.tipo]}</p>
                  </div>
                  <div className="flex shrink-0 gap-1 text-sm">
                    <button onClick={() => setEdicao({ modo: 'editar', conta: c })}
                            className="rounded px-2 py-1 text-slate-600 hover:bg-slate-100">Editar</button>
                    <button onClick={() => excluir(c)}
                            className="rounded px-2 py-1 text-red-600 hover:bg-red-50">Excluir</button>
                  </div>
                </div>
                <p className={`mt-4 text-2xl font-semibold tabular-nums ${c.saldoAtual < 0 ? 'text-red-600' : 'text-slate-900'}`}>
                  {moeda(c.saldoAtual)}
                </p>
                <p className="text-xs text-slate-500">Saldo inicial: {moeda(c.saldoInicial)}</p>
              </li>
            ))}
          </ul>
        </>
      )}

      {edicao.modo !== 'fechado' && (
        <FormularioConta
          conta={edicao.modo === 'editar' ? edicao.conta : undefined}
          aoFechar={() => setEdicao({ modo: 'fechado' })}
          aoSalvar={aoSalvar}
        />
      )}
    </div>
  )
}
