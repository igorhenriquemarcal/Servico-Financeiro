import { useEffect, useState, type FormEvent, type ReactNode } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, Conta, Lancamento, LancamentoDados, TipoCategoria } from '../api/tipos'
import { hojeIso, lerValor } from '../util/formato'

const CAMPO =
  'mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20'

type Props = {
  lancamento?: Lancamento // veio preenchido = editar; vazio = novo
  contas: Conta[]
  categorias: Categoria[]
  aoFechar: () => void
  aoSalvar: (salvo: Lancamento) => void
}

// janela (modal) por cima da lista, para criar ou editar um lançamento
export function FormularioLancamento({ lancamento, contas, categorias, aoFechar, aoSalvar }: Props) {
  const editando = lancamento !== undefined

  // o tipo não vai para a API: ele só serve para mostrar as categorias certas
  const [tipo, setTipo] = useState<TipoCategoria>(lancamento?.tipo ?? 'DESPESA')
  const [descricao, setDescricao] = useState(lancamento?.descricao ?? '')
  // o valor fica como TEXTO enquanto a pessoa digita ("50,2" ainda não é um número completo)
  const [valor, setValor] = useState(lancamento ? String(lancamento.valor).replace('.', ',') : '')
  const [dataLancamento, setDataLancamento] = useState(lancamento?.data ?? hojeIso())
  const [contaId, setContaId] = useState(String(lancamento?.contaId ?? contas[0]?.id ?? ''))
  const categoriasDoTipo = categorias.filter((c) => c.tipo === tipo)
  const [categoriaId, setCategoriaId] = useState(String(lancamento?.categoriaId ?? categoriasDoTipo[0]?.id ?? ''))

  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)

  // tecla Esc fecha a janela
  useEffect(() => {
    const aoTeclar = (e: KeyboardEvent) => e.key === 'Escape' && aoFechar()
    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar) // "limpeza" ao fechar
  }, [aoFechar])

  // trocar despesa <-> receita: escolhe a primeira categoria do novo tipo
  function trocarTipo(novo: TipoCategoria) {
    setTipo(novo)
    setCategoriaId(String(categorias.find((c) => c.tipo === novo)?.id ?? ''))
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})

    const numero = lerValor(valor)
    if (!Number.isFinite(numero)) {
      setErrosCampos({ valor: 'Digite um valor, por exemplo 50,25.' })
      return
    }

    const dados: LancamentoDados = {
      descricao,
      valor: numero,
      data: dataLancamento,
      contaId: Number(contaId),
      categoriaId: Number(categoriaId),
    }

    setEnviando(true)
    try {
      const salvo = editando
        ? await api<Lancamento>(`/lancamentos/${lancamento.id}`, { metodo: 'PUT', corpo: dados })
        : await api<Lancamento>('/lancamentos', { metodo: 'POST', corpo: dados })
      aoSalvar(salvo)
    } catch (e) {
      if (e instanceof ErroApi) {
        setErro(e.message)
        setErrosCampos(e.campos)
      } else {
        setErro('Algo deu errado. Tente de novo.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    // fundo escuro: clicar fora da janela também fecha
    <div className="fixed inset-0 z-10 flex items-center justify-center bg-slate-900/40 p-4" onClick={aoFechar}>
      <div role="dialog" aria-modal="true" aria-labelledby="titulo-formulario"
           className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl" onClick={(e) => e.stopPropagation()}>
        <h2 id="titulo-formulario" className="text-lg font-semibold text-slate-900">
          {editando ? 'Editar lançamento' : 'Novo lançamento'}
        </h2>

        <form onSubmit={enviar} noValidate className="mt-4 space-y-4">
          {/* despesa / receita */}
          <div className="grid grid-cols-2 gap-2 rounded-lg bg-slate-100 p-1">
            {(['DESPESA', 'RECEITA'] as const).map((t) => (
              <button key={t} type="button" onClick={() => trocarTipo(t)} aria-pressed={tipo === t}
                      className={`rounded-md py-1.5 text-sm font-medium ${tipo === t
                        ? (t === 'DESPESA' ? 'bg-white text-red-600 shadow-sm' : 'bg-white text-emerald-700 shadow-sm')
                        : 'text-slate-600'}`}>
                {t === 'DESPESA' ? 'Despesa' : 'Receita'}
              </button>
            ))}
          </div>

          <Campo id="descricao" rotulo="Descrição" erro={errosCampos.descricao}>
            <input id="descricao" value={descricao} onChange={(e) => setDescricao(e.target.value)}
                   placeholder="Ex.: Mercado" className={CAMPO} autoFocus />
          </Campo>

          <div className="grid grid-cols-2 gap-3">
            <Campo id="valor" rotulo="Valor (R$)" erro={errosCampos.valor}>
              <input id="valor" inputMode="decimal" value={valor} onChange={(e) => setValor(e.target.value)}
                     placeholder="0,00" className={CAMPO} />
            </Campo>
            <Campo id="data" rotulo="Data" erro={errosCampos.data}>
              <input id="data" type="date" value={dataLancamento}
                     onChange={(e) => setDataLancamento(e.target.value)} className={CAMPO} />
            </Campo>
          </div>

          <Campo id="conta" rotulo="Conta" erro={errosCampos.contaId}>
            <select id="conta" value={contaId} onChange={(e) => setContaId(e.target.value)} className={CAMPO}>
              {contas.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </Campo>

          <Campo id="categoria" rotulo="Categoria" erro={errosCampos.categoriaId}>
            <select id="categoria" value={categoriaId} onChange={(e) => setCategoriaId(e.target.value)} className={CAMPO}>
              {categoriasDoTipo.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </Campo>

          {erro && Object.keys(errosCampos).length === 0 && (
            <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{erro}</p>
          )}

          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={aoFechar}
                    className="rounded-lg px-4 py-2 text-sm text-slate-700 hover:bg-slate-100">Cancelar</button>
            <button type="submit" disabled={enviando}
                    className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700 disabled:opacity-60">
              {enviando ? 'Salvando...' : 'Salvar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

function Campo({ id, rotulo, erro, children }: { id: string; rotulo: string; erro?: string; children: ReactNode }) {
  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium text-slate-700">{rotulo}</label>
      {children}
      {erro && <p className="mt-1 text-sm text-red-600">{erro}</p>}
    </div>
  )
}
