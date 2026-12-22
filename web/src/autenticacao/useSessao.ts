import { createContext, useContext } from 'react'

import type { Usuario } from '../api/tipos'

// CONTEXTO: um "quadro de avisos" que qualquer tela do site consegue ler.
// Nele fica quem está logado e as ações entrar/sair, sem precisar passar isso de tela em tela.
export type Sessao = {
  usuario: Usuario | null
  carregando: boolean // true enquanto confere se o token guardado ainda vale (ao abrir o site)
  entrar: (email: string, senha: string) => Promise<void>
  cadastrar: (nome: string, email: string, senha: string) => Promise<void> // cria a conta (NÃO entra: falta confirmar o e-mail)
  sair: () => void
}

export const SessaoContexto = createContext<Sessao | null>(null)

// atalho para as telas: const { usuario, sair } = useSessao()
export function useSessao(): Sessao {
  const sessao = useContext(SessaoContexto)
  if (!sessao) {
    throw new Error('useSessao precisa estar dentro do <SessaoProvider>')
  }
  return sessao
}
