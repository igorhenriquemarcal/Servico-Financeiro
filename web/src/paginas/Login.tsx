import { useState, type FormEvent } from 'react'
import { Link, Navigate } from 'react-router'

import { ErroApi } from '../api/cliente'
import { useSessao } from '../autenticacao/useSessao'

export function Login() {
  const { usuario, entrar } = useSessao()

  // useState: a "memória" da tela. Quando muda, o React redesenha só o que precisa.
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  // já está logado? vai direto para o início
  if (usuario) {
    return <Navigate to="/lancamentos" replace />
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault() // sem isso o navegador recarregaria a página inteira
    setErro(null)
    setEnviando(true)
    try {
      await entrar(email, senha)
      // deu certo: o usuario muda no contexto e o <Navigate> acima leva para "/"
    } catch (e) {
      setErro(e instanceof ErroApi ? e.message : 'Algo deu errado. Tente de novo.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center px-4">
      <div className="w-full max-w-sm">
        <h1 className="text-center text-2xl font-semibold text-slate-900">Serviço Financeiro</h1>
        <p className="mt-1 text-center text-sm text-slate-500">Entre para controlar seus gastos</p>

        <form onSubmit={enviar} className="mt-8 space-y-4 rounded-xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
          <div>
            <label htmlFor="email" className="block text-sm font-medium text-slate-700">E-mail</label>
            <input
              id="email"
              type="email"
              autoComplete="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20"
            />
          </div>

          <div>
            <label htmlFor="senha" className="block text-sm font-medium text-slate-700">Senha</label>
            <input
              id="senha"
              type="password"
              autoComplete="current-password"
              required
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20"
            />
          </div>

          {erro && (
            <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{erro}</p>
          )}

          <button
            type="submit"
            disabled={enviando}
            className="w-full rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-700 disabled:opacity-60"
          >
            {enviando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Ainda não tem conta?{' '}
          <Link to="/cadastro" className="font-medium text-emerald-700 hover:underline">Criar conta</Link>
        </p>
      </div>
    </main>
  )
}
