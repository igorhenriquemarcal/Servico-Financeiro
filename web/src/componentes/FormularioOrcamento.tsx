import { useState, type FormEvent } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, Orcamento } from '../api/tipos'
import { lerValor, nomeDoMes } from '../util/formato'
import { Campo, ESTILO_CAMPO } from './Campo'
import { Janela } from './Janela'

type Props = {
  mes: string // o mês que está aberto na tela ("2026-12")
  orcamento?: Orcamento // veio preenchido = editar; vazio = novo
  categoriasLivres: Categoria[] // despesas que ainda NÃO têm orçamento neste mês
  aoFechar: () => void
  aoSalvar: () => void
}

export function FormularioOrcamento({ mes, orcamento, categoriasLivres, aoFechar, aoSalvar }: Props) {
  const editando = orcamento !== undefined

  const [categoriaId, setCategoriaId] = useState(
    String(orcamento?.categoriaId ?? categoriasLivres[0]?.id ?? ''))
  const [limite, setLimite] = useState(orcamento ? String(orcamento.limite).replace('.', ',') : '')

  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})

    const valor = lerValor(limite)
    if (limite.trim() === '' || !Number.isFinite(valor)) {
      setErrosCampos({ limite: 'Digite o limite, por exemplo 800,00.' })
      return
    }

    const dados = { categoriaId: Number(categoriaId), mes, limite: valor }
    setEnviando(true)
    try {
      if (editando) {
        await api(`/orcamentos/${orcamento.id}`, { metodo: 'PUT', corpo: dados })
      } else {
        await api('/orcamentos', { metodo: 'POST', corpo: dados })
      }
      aoSalvar()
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
    <Janela titulo={editando ? 'Alterar limite' : 'Novo orçamento'} aoFechar={aoFechar}>
      <p className="mt-1 text-sm text-slate-500">{nomeDoMes(mes)}</p>
      <form onSubmit={enviar} noValidate className="mt-4 space-y-4">
        <Campo id="categoria" rotulo="Categoria de despesa" erro={errosCampos.categoriaId}>
          {editando ? (
            // ao alterar, a categoria fica fixa: para outra categoria, crie outro orçamento
            <input id="categoria" value={orcamento.categoriaNome} disabled
                   className={`${ESTILO_CAMPO} bg-slate-50 text-slate-500`} />
          ) : (
            <select id="categoria" value={categoriaId} onChange={(e) => setCategoriaId(e.target.value)}
                    className={ESTILO_CAMPO}>
              {categoriasLivres.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          )}
        </Campo>

        <Campo id="limite" rotulo="Limite do mês (R$)" erro={errosCampos.limite}
               dica="Quanto você quer gastar, no máximo, nesta categoria neste mês.">
          <input id="limite" inputMode="decimal" value={limite} onChange={(e) => setLimite(e.target.value)}
                 placeholder="0,00" className={ESTILO_CAMPO} autoFocus />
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
    </Janela>
  )
}
