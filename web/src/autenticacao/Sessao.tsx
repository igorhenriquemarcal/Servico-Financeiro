import { useCallback, useEffect, useState, type ReactNode } from 'react'

import { api, apagarToken, quandoPerderSessao, salvarToken, tokenSalvo } from '../api/cliente'
import type { Token, Usuario } from '../api/tipos'
import { SessaoContexto } from './useSessao'

// o "dono" do quadro de avisos: guarda quem está logado e oferece entrar/sair para o site todo
export function SessaoProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(null)
  // se tem token guardado, começamos "carregando" até a API confirmar de quem ele é
  const [carregando, setCarregando] = useState(() => tokenSalvo() !== null)

  const sair = useCallback(() => {
    apagarToken()
    setUsuario(null)
  }, [])

  // ao abrir o site: se tem token guardado, pergunta à API "de quem é essa pulseira?"
  useEffect(() => {
    quandoPerderSessao(() => setUsuario(null))

    if (!tokenSalvo()) {
      return
    }
    api<Usuario>('/usuarios/eu')
      .then(setUsuario)
      .catch(() => apagarToken())
      .finally(() => setCarregando(false))
  }, [])

  async function entrar(email: string, senha: string) {
    const resposta = await api<Token>('/auth/login', { metodo: 'POST', corpo: { email, senha } })
    salvarToken(resposta.token, resposta.expiraEm)
    setUsuario(await api<Usuario>('/usuarios/eu'))
  }

  // cria a conta e já entra: ninguém quer digitar e-mail e senha duas vezes seguidas
  async function cadastrar(nome: string, email: string, senha: string) {
    await api<Usuario>('/usuarios', { metodo: 'POST', corpo: { nome, email, senha } })
    await entrar(email, senha)
  }

  return (
    <SessaoContexto.Provider value={{ usuario, carregando, entrar, cadastrar, sair }}>
      {children}
    </SessaoContexto.Provider>
  )
}
