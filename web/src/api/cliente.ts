// O "garçom" do site: toda conversa com a API passa por aqui.
// Ele coloca a pulseira (o token) em cada pedido e traduz os erros da API para o site.

const CHAVE_TOKEN = 'sf.token'
const CHAVE_EXPIRA = 'sf.expiraEm'

// --- guarda do token -------------------------------------------------------
// localStorage: um "bolso" do navegador que continua lá mesmo se você fechar a aba.
// Simples para começar. (Em produção há opções mais seguras, como cookie HttpOnly: veremos depois.)

export function tokenSalvo(): string | null {
  const token = localStorage.getItem(CHAVE_TOKEN)
  const expiraEm = localStorage.getItem(CHAVE_EXPIRA)
  // pulseira vencida não serve: jogamos fora antes mesmo de tentar usar
  if (!token || !expiraEm || new Date(expiraEm) <= new Date()) {
    apagarToken()
    return null
  }
  return token
}

export function salvarToken(token: string, expiraEm: string) {
  localStorage.setItem(CHAVE_TOKEN, token)
  localStorage.setItem(CHAVE_EXPIRA, expiraEm)
}

export function apagarToken() {
  localStorage.removeItem(CHAVE_TOKEN)
  localStorage.removeItem(CHAVE_EXPIRA)
}

// --- erros -----------------------------------------------------------------
// a API sempre responde erro no formato { erro: "...", campos: { ... } }
export class ErroApi extends Error {
  status: number
  campos: Record<string, string>
  // código fixo de alguns erros, para o site reagir (ex.: "EMAIL_NAO_CONFIRMADO" mostra o botão reenviar)
  codigo?: string

  constructor(status: number, mensagem: string, campos: Record<string, string> = {}, codigo?: string) {
    super(mensagem)
    this.status = status
    this.campos = campos
    this.codigo = codigo
  }
}

// quem quiser saber quando a sessão caiu (token vencido/inválido) se inscreve aqui
let aoPerderSessao: () => void = () => {}
export function quandoPerderSessao(funcao: () => void) {
  aoPerderSessao = funcao
}

// --- o pedido em si --------------------------------------------------------
// <T> = o formato da resposta esperada (ex.: Usuario). O TypeScript usa isso para autocompletar.
export async function api<T>(caminho: string, opcoes: { metodo?: string; corpo?: unknown } = {}): Promise<T> {
  const cabecalhos: Record<string, string> = { 'Content-Type': 'application/json' }
  const token = tokenSalvo()
  if (token) {
    cabecalhos.Authorization = `Bearer ${token}` // a pulseira do show
  }

  let resposta: Response
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: opcoes.metodo ?? 'GET',
      headers: cabecalhos,
      body: opcoes.corpo === undefined ? undefined : JSON.stringify(opcoes.corpo),
    })
  } catch {
    throw new ErroApi(0, 'Não foi possível falar com o servidor. A API está ligada?')
  }

  // 401 com token = a pulseira venceu ou é inválida: desloga
  if (resposta.status === 401 && token) {
    apagarToken()
    aoPerderSessao()
  }

  if (resposta.status === 204) {
    return undefined as T // "deu certo, sem conteúdo" (ex.: DELETE)
  }

  const corpo = await resposta.json().catch(() => null)
  if (!resposta.ok) {
    // proxy sem a API ligada responde 500/502/504 sem o nosso formato de erro
    const mensagem = corpo?.erro ?? (resposta.status >= 500
      ? 'Não foi possível falar com o servidor. A API está ligada?'
      : 'Algo deu errado. Tente de novo.')
    throw new ErroApi(resposta.status, mensagem, corpo?.campos ?? {}, corpo?.codigo)
  }
  return corpo as T
}
