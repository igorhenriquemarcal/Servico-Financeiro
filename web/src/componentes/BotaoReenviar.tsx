import { useState } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Mensagem } from '../api/tipos'

// "Não recebeu? Reenviar e-mail": pede um novo link de confirmação para a API.
// Depois de clicar, o botão vira a mensagem da API (e não deixa clicar de novo).
export function BotaoReenviar({ email }: { email: string }) {
  const [estado, setEstado] = useState<'parado' | 'enviando' | 'enviado'>('parado')
  const [mensagem, setMensagem] = useState('')

  async function reenviar() {
    setEstado('enviando')
    try {
      const resposta = await api<Mensagem>('/auth/reenviar-confirmacao', { metodo: 'POST', corpo: { email } })
      setMensagem(resposta.mensagem)
      setEstado('enviado')
    } catch (e) {
      setMensagem(e instanceof ErroApi ? e.message : 'Não foi possível reenviar. Tente de novo.')
      setEstado('parado')
    }
  }

  if (estado === 'enviado') {
    return <p className="mt-2 text-sm">{mensagem}</p>
  }
  return (
    <>
      <button type="button" onClick={reenviar} disabled={estado === 'enviando'}
              className="mt-2 font-semibold underline decoration-2 underline-offset-4 disabled:opacity-50">
        {estado === 'enviando' ? 'Enviando...' : 'Reenviar e-mail de confirmação'}
      </button>
      {mensagem && <p className="mt-1 text-sm">{mensagem}</p>}
    </>
  )
}
