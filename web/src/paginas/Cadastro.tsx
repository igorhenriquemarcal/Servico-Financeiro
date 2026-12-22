import { useState, type FormEvent } from 'react'
import { Link, Navigate } from 'react-router'

import { ErroApi } from '../api/cliente'
import { useSessao } from '../autenticacao/useSessao'
import { Aviso } from '../componentes/Aviso'
import { BotaoReenviar } from '../componentes/BotaoReenviar'
import { Campo, ESTILO_CAMPO as CAMPO } from '../componentes/Campo'
import { TelaPublica } from '../componentes/TelaPublica'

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
  // depois de criar a conta, a tela troca o formulário pelo "confira seu e-mail"
  const [criada, setCriada] = useState(false)

  if (usuario) {
    return <Navigate to="/resumo" replace />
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
      setCriada(true)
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

  if (criada) {
    return (
      <TelaPublica titulo="Confira seu e-mail" subtitulo="Falta só um passo"
                   rodape={<>Já confirmou? <Link to="/login" className="link">Entrar</Link></>}>
        <Aviso tipo="sucesso">
          Conta criada! Enviamos um link para <strong className="break-words">{email.trim().toLowerCase()}</strong>.
          Abra o e-mail e clique em <strong>Confirmar e-mail</strong> para poder entrar.
        </Aviso>
        <div className="mt-4 text-sm text-slate-600">
          Não chegou? Olhe também a caixa de spam.
          <BotaoReenviar email={email} />
        </div>
      </TelaPublica>
    )
  }

  return (
    <TelaPublica titulo="Criar conta" subtitulo="Comece a controlar seus gastos"
                 rodape={<>Já tem conta? <Link to="/login" className="link">Entrar</Link></>}>
      <form onSubmit={enviar} noValidate className="space-y-4">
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
        {erro && Object.keys(errosCampos).length === 0 && <Aviso tipo="erro">{erro}</Aviso>}

        <button type="submit" disabled={enviando} className="w-full botao-primario">
          {enviando ? 'Criando conta...' : 'Criar conta'}
        </button>
      </form>
    </TelaPublica>
  )
}
