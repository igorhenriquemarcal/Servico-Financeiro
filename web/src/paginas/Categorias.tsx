import { useEffect, useState } from 'react'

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
      <h1 className="text-2xl font-semibold text-slate-900">Categorias</h1>
      <p className="mt-1 text-sm text-slate-500">
        As etiquetas dos seus lançamentos. Despesas tiram dinheiro das contas; receitas colocam.
      </p>

      {erro ? (
        <p role="alert" className="mt-6 rounded-xl bg-white p-6 text-center text-red-700 ring-1 ring-slate-200">{erro}</p>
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
    <section className="rounded-xl bg-white shadow-sm ring-1 ring-slate-200">
      <header className="flex items-center justify-between border-b border-slate-100 px-4 py-3">
        <h2 className={`font-medium ${despesa ? 'text-red-600' : 'text-emerald-700'}`}>
          {despesa ? 'Despesas' : 'Receitas'} <span className="text-sm text-slate-400">({categorias.length})</span>
        </h2>
        <button onClick={aoCriar} className="rounded-lg px-2 py-1 text-sm font-medium text-emerald-700 hover:bg-emerald-50">
          + Nova
        </button>
      </header>

      {categorias.length === 0 ? (
        <p className="p-4 text-sm text-slate-500">Nenhuma categoria de {despesa ? 'despesa' : 'receita'}.</p>
      ) : (
        <ul className="divide-y divide-slate-100">
          {categorias.map((c) => (
            <li key={c.id} className="flex items-center justify-between px-4 py-2 text-sm hover:bg-slate-50">
              <span className="text-slate-800">{c.nome}</span>
              <span className="flex gap-1">
                <button onClick={() => aoEditar(c)} className="rounded px-2 py-1 text-slate-600 hover:bg-slate-100">Editar</button>
                <button onClick={() => aoExcluir(c)} className="rounded px-2 py-1 text-red-600 hover:bg-red-50">Excluir</button>
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
