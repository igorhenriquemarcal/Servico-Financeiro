import { useState, type FormEvent } from 'react'
import { Link } from 'react-router'

import { api, ErroApi } from '../api/cliente'
import type { Mensagem } from '../api/tipos'
import { Aviso } from '../componentes/Aviso'
import { Campo, ESTILO_CAMPO as CAMPO } from '../componentes/Campo'
import { TelaPublica } from '../componentes/TelaPublica'

// "Esqueci minha senha": pede o link de criar nova senha por e-mail
export function EsqueciSenha() {
  const [email, setEmail] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [erroCampo, setErroCampo] = useState<string | undefined>()
  const [enviando, setEnviando] = useState(false)
  // a mensagem da API depois de pedir (é sempre a mesma, exista o e-mail ou não)
  const [enviado, setEnviado] = useState<string | null>(null)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErroCampo(undefined)
    setEnviando(true)
    try {
      const resposta = await api<Mensagem>('/auth/esqueci-senha', { metodo: 'POST', corpo: { email } })
      setEnviado(resposta.mensagem)
    } catch (e) {
      if (e instanceof ErroApi) {
        setErro(e.message)
        setErroCampo(e.campos.email)
      } else {
        setErro('Algo deu errado. Tente de novo.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <TelaPublica titulo="Esqueci minha senha" subtitulo="Vamos mandar um link para você criar uma nova"
                 rodape={<>Lembrou? <Link to="/login" className="link">Entrar</Link></>}>
      {enviado ? (
        <div className="space-y-3">
          <Aviso tipo="sucesso">{enviado}</Aviso>
          <p className="text-sm text-slate-600">O link vale por 1 hora. Não chegou? Olhe a caixa de spam.</p>
        </div>
      ) : (
        <form onSubmit={enviar} noValidate className="space-y-4">
          <Campo id="email" rotulo="E-mail da sua conta" erro={erroCampo}>
            <input id="email" type="email" autoComplete="email" required value={email}
                   onChange={(e) => setEmail(e.target.value)} className={CAMPO} />
          </Campo>
          {erro && !erroCampo && <Aviso tipo="erro">{erro}</Aviso>}
          <button type="submit" disabled={enviando} className="w-full botao-primario">
            {enviando ? 'Enviando...' : 'Enviar link'}
          </button>
        </form>
      )}
    </TelaPublica>
  )
}
