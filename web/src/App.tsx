import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router'

import { SessaoProvider } from './autenticacao/Sessao'
import { useSessao } from './autenticacao/useSessao'
import { Layout } from './componentes/Layout'
import { Cadastro } from './paginas/Cadastro'
import { Categorias } from './paginas/Categorias'
import { ConfirmarEmail } from './paginas/ConfirmarEmail'
import { Contas } from './paginas/Contas'
import { Dashboard } from './paginas/Dashboard'
import { EsqueciSenha } from './paginas/EsqueciSenha'
import { Lancamentos } from './paginas/Lancamentos'
import { Login } from './paginas/Login'
import { NovaSenha } from './paginas/NovaSenha'
import { Orcamentos } from './paginas/Orcamentos'

// "porteiro" das páginas protegidas: sem login, manda para /login
function RotaProtegida() {
  const { usuario, carregando } = useSessao()

  if (carregando) {
    return <p className="p-8 text-center text-slate-500">Carregando...</p>
  }
  if (!usuario) {
    return <Navigate to="/login" replace />
  }
  return <Outlet /> // <Outlet /> = "mostre aqui a página filha"
}

export default function App() {
  return (
    <SessaoProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/cadastro" element={<Cadastro />} />
          {/* páginas abertas pelos links dos e-mails (funcionam sem login) */}
          <Route path="/confirmar-email" element={<ConfirmarEmail />} />
          <Route path="/esqueci-senha" element={<EsqueciSenha />} />
          <Route path="/nova-senha" element={<NovaSenha />} />
          <Route element={<RotaProtegida />}>
            {/* todas as páginas logadas ficam dentro da moldura (cabeçalho + menu) */}
            <Route element={<Layout />}>
              <Route path="/resumo" element={<Dashboard />} />
              <Route path="/lancamentos" element={<Lancamentos />} />
              <Route path="/contas" element={<Contas />} />
              <Route path="/orcamentos" element={<Orcamentos />} />
              <Route path="/categorias" element={<Categorias />} />
            </Route>
          </Route>
          {/* início e qualquer endereço desconhecido vão para o resumo (dashboard) */}
          <Route path="*" element={<Navigate to="/resumo" replace />} />
        </Routes>
      </BrowserRouter>
    </SessaoProvider>
  )
}
