import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router'

import { SessaoProvider } from './autenticacao/Sessao'
import { useSessao } from './autenticacao/useSessao'
import { Cadastro } from './paginas/Cadastro'
import { Inicio } from './paginas/Inicio'
import { Login } from './paginas/Login'

// "porteiro" das páginas protegidas: sem login, manda para /login
function RotaProtegida() {
  const { usuario, carregando } = useSessao()

  if (carregando) {
    return <p className="p-8 text-center text-slate-500">Carregando...</p>
  }
  if (!usuario) {
    return <Navigate to="/login" replace />
  }
  return <Outlet /> // <Outlet /> = "mostre aqui a página filha" (ex.: Inicio)
}

export default function App() {
  return (
    <SessaoProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/cadastro" element={<Cadastro />} />
          <Route element={<RotaProtegida />}>
            <Route path="/" element={<Inicio />} />
          </Route>
          {/* qualquer endereço desconhecido volta para o início */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </SessaoProvider>
  )
}
