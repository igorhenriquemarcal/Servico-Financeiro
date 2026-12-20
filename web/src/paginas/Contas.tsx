import { useEffect, useState } from 'react'
import { Banknote, CreditCard, Landmark, Pencil, PiggyBank, Plus, Trash2, Wallet, type LucideIcon } from 'lucide-react'

import { api, ErroApi } from '../api/cliente'
import type { Conta, TipoConta } from '../api/tipos'
import { FormularioConta } from '../componentes/FormularioConta'
import { moeda, NOMES_TIPO_CONTA } from '../util/formato'

// um ícone para cada tipo de conta
const ICONE_TIPO: Record<TipoConta, LucideIcon> = {
  CONTA_CORRENTE: Landmark,
  POUPANCA: PiggyBank,
  CARTAO_CREDITO: CreditCard,
  DINHEIRO: Banknote,
}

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
        <h2 className="titulo-pagina">Contas</h2>
        <button onClick={() => setEdicao({ modo: 'nova' })}
                className="botao-primario">
          <Plus size={16} strokeWidth={2.5} /> Nova conta
        </button>
      </div>

      {erro ? (
        <p role="alert" className="cartao mt-5 p-6 text-center text-red-700">{erro}</p>
      ) : contas === null ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : contas.length === 0 ? (
        <div className="cartao mt-5 p-8 text-center">
          <p className="font-medium text-slate-800">Você ainda não tem nenhuma conta.</p>
          <p className="mt-1 text-sm text-slate-500">
            Cadastre onde seu dinheiro fica: banco, poupança, cartão de crédito ou a carteira.
          </p>
        </div>
      ) : (
        <>
          {/* saldo total: o cartão escuro, igual ao do Resumo */}
          <div className="relative mt-5 overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-lime-900 p-6 text-white">
            <div className="flex items-center gap-2 text-sm text-slate-300">
              <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-destaque"><Wallet size={17} /></span>
              Saldo total
            </div>
            <p className={`mt-4 text-3xl font-semibold tabular-nums ${total < 0 ? 'text-red-300' : ''}`}>{moeda(total)}</p>
            <p className="mt-1 text-xs text-slate-400">
              {contas.length} {contas.length === 1 ? 'conta' : 'contas'}
            </p>
            <div aria-hidden className="absolute -right-10 -top-10 h-32 w-32 rounded-full bg-destaque/20 blur-2xl" />
          </div>

          <ul className="mt-4 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {contas.map((c) => {
              const Icone = ICONE_TIPO[c.tipo]
              return (
              <li key={c.id} className="cartao p-5">
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-center gap-3">
                    <span className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slate-100 text-slate-700">
                      <Icone size={19} />
                    </span>
                    <div>
                      <p className="font-semibold text-slate-900">{c.nome}</p>
                      <p className="text-xs text-slate-500">{NOMES_TIPO_CONTA[c.tipo]}</p>
                    </div>
                  </div>
                  <div className="flex shrink-0">
                    <button onClick={() => setEdicao({ modo: 'editar', conta: c })} title="Editar"
                            aria-label={`Editar ${c.nome}`} className="botao-icone"><Pencil size={15} /></button>
                    <button onClick={() => excluir(c)} title="Excluir" aria-label={`Excluir ${c.nome}`}
                            className="botao-icone hover:bg-red-50 hover:text-red-600"><Trash2 size={15} /></button>
                  </div>
                </div>
                <p className={`mt-4 text-2xl font-semibold tabular-nums ${c.saldoAtual < 0 ? 'text-red-600' : 'text-slate-900'}`}>
                  {moeda(c.saldoAtual)}
                </p>
                <p className="text-xs text-slate-500">Saldo inicial: {moeda(c.saldoInicial)}</p>
              </li>
              )
            })}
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
