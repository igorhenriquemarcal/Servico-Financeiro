import { useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router'

import { api, ErroApi } from '../api/cliente'
import type { Mensagem } from '../api/tipos'
import { Aviso } from '../componentes/Aviso'
import { Campo, ESTILO_CAMPO as CAMPO } from '../componentes/Campo'
import { TelaPublica } from '../componentes/TelaPublica'

// aberta pelo link do e-mail: /nova-senha?token=...  A pessoa escolhe a senha nova.
export function NovaSenha() {
  const [parametros] = useSearchParams()
  const token = parametros.get('token') ?? ''

  const [senha, setSenha] = useState('')
  const [confirmacao, setConfirmacao] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)
  const [pronto, setPronto] = useState<string | null>(null)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})
    if (senha !== confirmacao) {
      setErrosCampos({ confirmacao: 'As senhas não são iguais.' })
      return
    }
    setEnviando(true)
    try {
      const resposta = await api<Mensagem>('/auth/redefinir-senha', {
        metodo: 'POST', corpo: { token, novaSenha: senha },
      })
      setPronto(resposta.mensagem)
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

  if (!token) {
    return (
      <TelaPublica titulo="Nova senha">
        <div className="space-y-4">
          <Aviso tipo="erro">Link incompleto: abra o link do e-mail de novo.</Aviso>
          <Link to="/esqueci-senha" className="w-full botao-primario">Pedir um link novo</Link>
        </div>
      </TelaPublica>
    )
  }

  if (pronto) {
    return (
      <TelaPublica titulo="Nova senha">
        <div className="space-y-4">
          <Aviso tipo="sucesso">{pronto}</Aviso>
          <Link to="/login" className="w-full botao-primario">Entrar</Link>
        </div>
      </TelaPublica>
    )
  }

  // erro geral = link vencido/usado (os erros de campo já aparecem embaixo de cada campo)
  const linkInvalido = erro && Object.keys(errosCampos).length === 0

  return (
    <TelaPublica titulo="Nova senha" subtitulo="Escolha uma senha nova para a sua conta"
                 rodape={<><Link to="/login" className="link">Voltar para o login</Link></>}>
      <form onSubmit={enviar} noValidate className="space-y-4">
        <Campo id="senha" rotulo="Nova senha" erro={errosCampos.novaSenha} dica="Mínimo de 8 caracteres.">
          <input id="senha" type="password" autoComplete="new-password" required value={senha}
                 onChange={(e) => setSenha(e.target.value)} className={CAMPO} />
        </Campo>
        <Campo id="confirmacao" rotulo="Confirmar nova senha" erro={errosCampos.confirmacao}>
          <input id="confirmacao" type="password" autoComplete="new-password" required value={confirmacao}
                 onChange={(e) => setConfirmacao(e.target.value)} className={CAMPO} />
        </Campo>
        {linkInvalido && (
          <Aviso tipo="erro">
            {erro} <Link to="/esqueci-senha" className="font-semibold underline">Pedir um link novo</Link>
          </Aviso>
        )}
        <button type="submit" disabled={enviando} className="w-full botao-primario">
          {enviando ? 'Salvando...' : 'Salvar nova senha'}
        </button>
      </form>
    </TelaPublica>
  )
}
