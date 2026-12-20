import { useEffect, useState } from 'react'
import { Pencil, Plus, Trash2, TrendingDown, TrendingUp } from 'lucide-react'

import { api, ErroApi } from '../api/cliente'
import type { Categoria, TipoCategoria } from '../api/tipos'
import { FormularioCategoria } from '../componentes/FormularioCategoria'

type Edicao =
  | { modo: 'fechado' }
  | { modo: 'nova'; tipo: TipoCategoria }
  | { modo: 'editar'; categoria: Categoria }

export function Categorias() {
  const [categorias, setCategorias] = useState<Categoria[] | null>(null) // null = carregando
  const [erro, setErro] = useState<string | null>(null)
  const [versao, setVersao] = useState(0)
  const [edicao, setEdicao] = useState<Edicao>({ modo: 'fechado' })

  useEffect(() => {
    api<Categoria[]>('/categorias')
      .then((lista) => { setCategorias(lista); setErro(null) })
      .catch((e) => setErro(e instanceof ErroApi ? e.message : 'Não foi possível carregar.'))
  }, [versao])

  async function excluir(categoria: Categoria) {
    if (!window.confirm(`Excluir a categoria "${categoria.nome}"?`)) {
      return
    }
    try {
      await api(`/categorias/${categoria.id}`, { metodo: 'DELETE' })
      setVersao((v) => v + 1)
    } catch (e) {
      // ex.: 409 "Esta categoria tem lançamentos e não pode ser excluída..."
      window.alert(e instanceof ErroApi ? e.message : 'Não foi possível excluir.')
    }
  }

  function aoSalvar() {
    setEdicao({ modo: 'fechado' })
    setVersao((v) => v + 1)
  }

  return (
    <div>
      <h2 className="titulo-pagina">Categorias</h2>
      <p className="mt-1 text-sm text-slate-500">
        As etiquetas dos seus lançamentos. Despesas tiram dinheiro das contas; receitas colocam.
      </p>

      {erro ? (
        <p role="alert" className="cartao mt-5 p-6 text-center text-red-700">{erro}</p>
      ) : categorias === null ? (
        <p className="mt-6 text-center text-slate-500">Carregando...</p>
      ) : (
        <div className="mt-6 grid gap-4 md:grid-cols-2">
          {/* a mesma "coluna" desenhada duas vezes: uma para cada tipo */}
          {(['DESPESA', 'RECEITA'] as const).map((tipo) => (
            <Coluna
              key={tipo}
              tipo={tipo}
              categorias={categorias.filter((c) => c.tipo === tipo)}
              aoCriar={() => setEdicao({ modo: 'nova', tipo })}
              aoEditar={(categoria) => setEdicao({ modo: 'editar', categoria })}
              aoExcluir={excluir}
            />
          ))}
        </div>
      )}

      {edicao.modo !== 'fechado' && (
        <FormularioCategoria
          categoria={edicao.modo === 'editar' ? edicao.categoria : undefined}
          tipoInicial={edicao.modo === 'nova' ? edicao.tipo : edicao.categoria.tipo}
          aoFechar={() => setEdicao({ modo: 'fechado' })}
          aoSalvar={aoSalvar}
        />
      )}
    </div>
  )
}

function Coluna({ tipo, categorias, aoCriar, aoEditar, aoExcluir }: {
  tipo: TipoCategoria
  categorias: Categoria[]
  aoCriar: () => void
  aoEditar: (categoria: Categoria) => void
  aoExcluir: (categoria: Categoria) => void
}) {
  const despesa = tipo === 'DESPESA'

  return (
    <section className="cartao p-2">
      <header className="flex items-center justify-between px-3 py-2">
        <h3 className="flex items-center gap-2 font-semibold text-slate-900">
          <span className={`flex h-8 w-8 items-center justify-center rounded-xl ${
            despesa ? 'bg-red-50 text-red-500' : 'bg-emerald-50 text-emerald-600'}`}>
            {despesa ? <TrendingDown size={17} /> : <TrendingUp size={17} />}
          </span>
          {despesa ? 'Despesas' : 'Receitas'} <span className="text-sm font-normal text-slate-400">({categorias.length})</span>
        </h3>
        <button onClick={aoCriar} className="botao-secundario">
          <Plus size={15} strokeWidth={2.5} /> Nova
        </button>
      </header>

      {categorias.length === 0 ? (
        <p className="px-3 py-4 text-sm text-slate-500">Nenhuma categoria de {despesa ? 'despesa' : 'receita'}.</p>
      ) : (
        <ul>
          {categorias.map((c) => (
            <li key={c.id} className="flex items-center justify-between rounded-2xl px-3 py-1.5 text-sm hover:bg-slate-50">
              <span className="text-slate-800">{c.nome}</span>
              <span className="flex">
                <button onClick={() => aoEditar(c)} title="Editar" aria-label={`Editar ${c.nome}`}
                        className="botao-icone"><Pencil size={15} /></button>
                <button onClick={() => aoExcluir(c)} title="Excluir" aria-label={`Excluir ${c.nome}`}
                        className="botao-icone hover:bg-red-50 hover:text-red-600"><Trash2 size={15} /></button>
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
