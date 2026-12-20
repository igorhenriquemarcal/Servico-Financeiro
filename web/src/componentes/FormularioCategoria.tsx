import { useState, type FormEvent } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, TipoCategoria } from '../api/tipos'
import { Campo, ESTILO_CAMPO } from './Campo'
import { Janela } from './Janela'

type Props = {
  categoria?: Categoria // veio preenchida = editar; vazia = nova
  tipoInicial: TipoCategoria // para "nova": já vem marcado o tipo da coluna onde a pessoa clicou
  aoFechar: () => void
  aoSalvar: () => void
}

export function FormularioCategoria({ categoria, tipoInicial, aoFechar, aoSalvar }: Props) {
  const editando = categoria !== undefined

  const [nome, setNome] = useState(categoria?.nome ?? '')
  const [tipo, setTipo] = useState<TipoCategoria>(categoria?.tipo ?? tipoInicial)

  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})
    setEnviando(true)
    try {
      const dados = { nome, tipo }
      if (editando) {
        await api(`/categorias/${categoria.id}`, { metodo: 'PUT', corpo: dados })
      } else {
        await api('/categorias', { metodo: 'POST', corpo: dados })
      }
      aoSalvar()
    } catch (e) {
      // ex.: 409 "Você já tem uma categoria de despesa chamada..." ou
      //      409 "Esta categoria tem lançamentos e não pode mudar de tipo..."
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
    <Janela titulo={editando ? 'Editar categoria' : 'Nova categoria'} aoFechar={aoFechar}>
      <form onSubmit={enviar} noValidate className="mt-4 space-y-4">
        <div className="grid grid-cols-2 gap-2 rounded-lg bg-slate-100 p-1">
          {(['DESPESA', 'RECEITA'] as const).map((t) => (
            <button key={t} type="button" onClick={() => setTipo(t)} aria-pressed={tipo === t}
                    className={`rounded-md py-1.5 text-sm font-medium ${tipo === t
                      ? (t === 'DESPESA' ? 'bg-white text-red-600 shadow-sm' : 'bg-white text-emerald-700 shadow-sm')
                      : 'text-slate-600'}`}>
              {t === 'DESPESA' ? 'Despesa' : 'Receita'}
            </button>
          ))}
        </div>

        <Campo id="nome" rotulo="Nome" erro={errosCampos.nome}>
          <input id="nome" value={nome} onChange={(e) => setNome(e.target.value)}
                 placeholder={tipo === 'DESPESA' ? 'Ex.: Pets, Academia' : 'Ex.: Aluguel recebido'}
                 className={ESTILO_CAMPO} autoFocus />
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
