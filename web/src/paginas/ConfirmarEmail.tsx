import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router'

import { api, ErroApi } from '../api/cliente'
import type { Mensagem } from '../api/tipos'
import { Aviso } from '../componentes/Aviso'
import { TelaPublica } from '../componentes/TelaPublica'

type Estado = { tipo: 'confirmando' } | { tipo: 'ok'; mensagem: string } | { tipo: 'erro'; mensagem: string }

// aberta pelo link do e-mail: /confirmar-email?token=...  Confirma sozinha ao abrir.
export function ConfirmarEmail() {
  const [parametros] = useSearchParams()
  const token = parametros.get('token') ?? ''
  const [estado, setEstado] = useState<Estado>(
    token ? { tipo: 'confirmando' } : { tipo: 'erro', mensagem: 'Link incompleto: abra o link do e-mail de novo.' })

  // o link só vale UMA vez. Em desenvolvimento, o React (StrictMode) roda o useEffect 2 vezes
  // de propósito, e a segunda tentativa daria "link já usado". O useRef lembra que já pedimos.
  const jaPediu = useRef(false)

  useEffect(() => {
    if (!token || jaPediu.current) return
    jaPediu.current = true
    api<Mensagem>('/auth/confirmar-email', { metodo: 'POST', corpo: { token } })
      .then((r) => setEstado({ tipo: 'ok', mensagem: r.mensagem }))
      .catch((e) => setEstado({
        tipo: 'erro', mensagem: e instanceof ErroApi ? e.message : 'Não foi possível confirmar. Tente de novo.',
      }))
  }, [token])

  return (
    <TelaPublica titulo="Confirmação de e-mail">
      {estado.tipo === 'confirmando' && <p className="text-center text-slate-500">Confirmando seu e-mail...</p>}
      {estado.tipo === 'ok' && (
        <div className="space-y-4">
          <Aviso tipo="sucesso">{estado.mensagem}</Aviso>
          <Link to="/login" className="w-full botao-primario">Entrar</Link>
        </div>
      )}
      {estado.tipo === 'erro' && (
        <div className="space-y-4">
          <Aviso tipo="erro">{estado.mensagem}</Aviso>
          <p className="text-sm text-slate-600">
            Para receber um link novo, tente entrar: se o e-mail ainda não estiver confirmado,
            aparece o botão <strong>Reenviar e-mail de confirmação</strong>.
          </p>
          <Link to="/login" className="w-full botao-primario">Ir para o login</Link>
        </div>
      )}
    </TelaPublica>
  )
}
