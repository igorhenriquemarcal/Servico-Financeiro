import { useState, type FormEvent } from 'react'
import { Link, Navigate } from 'react-router'

import { ErroApi } from '../api/cliente'
import { useSessao } from '../autenticacao/useSessao'
import { Aviso } from '../componentes/Aviso'
import { BotaoReenviar } from '../componentes/BotaoReenviar'
import { TelaPublica } from '../componentes/TelaPublica'

export function Login() {
  const { usuario, entrar } = useSessao()

  // useState: a "memória" da tela. Quando muda, o React redesenha só o que precisa.
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  // senha certa, mas o e-mail ainda não foi confirmado: mostra o aviso amarelo com "reenviar"
  const [faltaConfirmar, setFaltaConfirmar] = useState(false)
  const [enviando, setEnviando] = useState(false)

  // já está logado? vai direto para o início
  if (usuario) {
    return <Navigate to="/resumo" replace />
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault() // sem isso o navegador recarregaria a página inteira
    setErro(null)
    setFaltaConfirmar(false)
    setEnviando(true)
    try {
      await entrar(email, senha)
      // deu certo: o usuario muda no contexto e o <Navigate> acima leva para "/resumo"
    } catch (e) {
      if (e instanceof ErroApi && e.codigo === 'EMAIL_NAO_CONFIRMADO') {
        setFaltaConfirmar(true)
      } else {
        setErro(e instanceof ErroApi ? e.message : 'Algo deu errado. Tente de novo.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <TelaPublica titulo="Serviço Financeiro" subtitulo="Entre para controlar seus gastos"
                 rodape={<>Ainda não tem conta? <Link to="/cadastro" className="link">Criar conta</Link></>}>
      <form onSubmit={enviar} className="space-y-4">
        <div>
          <label htmlFor="email" className="block text-sm font-medium text-slate-700">E-mail</label>
          <input id="email" type="email" autoComplete="email" required value={email}
                 onChange={(e) => setEmail(e.target.value)} className="campo" />
        </div>

        <div>
          <div className="flex items-baseline justify-between">
            <label htmlFor="senha" className="block text-sm font-medium text-slate-700">Senha</label>
            <Link to="/esqueci-senha" className="text-xs font-medium text-slate-500 hover:text-slate-900 hover:underline">
              Esqueci minha senha
            </Link>
          </div>
          <input id="senha" type="password" autoComplete="current-password" required value={senha}
                 onChange={(e) => setSenha(e.target.value)} className="campo" />
        </div>

        {erro && <Aviso tipo="erro">{erro}</Aviso>}
        {faltaConfirmar && (
          <Aviso tipo="atencao">
            Falta confirmar seu e-mail. Abra o link que enviamos para você.
            <BotaoReenviar email={email} />
          </Aviso>
        )}

        <button type="submit" disabled={enviando} className="w-full botao-primario">
          {enviando ? 'Entrando...' : 'Entrar'}
        </button>
      </form>
    </TelaPublica>
  )
}
