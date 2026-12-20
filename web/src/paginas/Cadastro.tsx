import { useState, type FormEvent, type ReactNode } from 'react'
import { Link, Navigate } from 'react-router'

import { ErroApi } from '../api/cliente'
import { useSessao } from '../autenticacao/useSessao'

const CAMPO =
  'mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20'

export function Cadastro() {
  const { usuario, cadastrar } = useSessao()

  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [confirmacao, setConfirmacao] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  // erros por campo, vindos da API: { "senha": "A senha deve ter entre 8 e 72 caracteres." }
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)

  if (usuario) {
    return <Navigate to="/lancamentos" replace />
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})

    // conferência só do site: a API nem sabe que existe "confirmar senha"
    if (senha !== confirmacao) {
      setErrosCampos({ confirmacao: 'As senhas não são iguais.' })
      return
    }

    setEnviando(true)
    try {
      await cadastrar(nome, email, senha)
      // deu certo: já entrou, e o <Navigate> acima leva para "/"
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
    <main className="flex min-h-screen items-center justify-center px-4 py-10">
      <div className="w-full max-w-sm">
        <h1 className="text-center text-2xl font-semibold text-slate-900">Criar conta</h1>
        <p className="mt-1 text-center text-sm text-slate-500">Comece a controlar seus gastos</p>

        <form onSubmit={enviar} noValidate className="mt-8 space-y-4 rounded-xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
          <Campo id="nome" rotulo="Nome" erro={errosCampos.nome}>
            <input id="nome" autoComplete="name" required value={nome}
                   onChange={(e) => setNome(e.target.value)} className={CAMPO} />
          </Campo>

          <Campo id="email" rotulo="E-mail" erro={errosCampos.email}>
            <input id="email" type="email" autoComplete="email" required value={email}
                   onChange={(e) => setEmail(e.target.value)} className={CAMPO} />
          </Campo>

          <Campo id="senha" rotulo="Senha" erro={errosCampos.senha} dica="Mínimo de 8 caracteres.">
            <input id="senha" type="password" autoComplete="new-password" required value={senha}
                   onChange={(e) => setSenha(e.target.value)} className={CAMPO} />
          </Campo>

          <Campo id="confirmacao" rotulo="Confirmar senha" erro={errosCampos.confirmacao}>
            <input id="confirmacao" type="password" autoComplete="new-password" required value={confirmacao}
                   onChange={(e) => setConfirmacao(e.target.value)} className={CAMPO} />
          </Campo>

          {/* erro geral (ex.: e-mail já cadastrado). Erros de campo já aparecem embaixo de cada um */}
          {erro && Object.keys(errosCampos).length === 0 && (
            <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{erro}</p>
          )}

          <button type="submit" disabled={enviando}
                  className="w-full rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-700 disabled:opacity-60">
            {enviando ? 'Criando conta...' : 'Criar conta'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Já tem conta?{' '}
          <Link to="/login" className="font-medium text-emerald-700 hover:underline">Entrar</Link>
        </p>
      </div>
    </main>
  )
}

// um pedaço reaproveitável: rótulo + campo + dica ou erro embaixo
function Campo({ id, rotulo, erro, dica, children }: {
  id: string
  rotulo: string
  erro?: string
  dica?: string
  children: ReactNode
}) {
  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium text-slate-700">{rotulo}</label>
      {children}
      {erro
        ? <p className="mt-1 text-sm text-red-600">{erro}</p>
        : dica && <p className="mt-1 text-xs text-slate-500">{dica}</p>}
    </div>
  )
}
