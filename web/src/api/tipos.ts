// O formato dos dados que a API devolve (iguais aos records *Response do Java)

export type Usuario = {
  id: number
  nome: string
  email: string
  criadoEm: string
  emailConfirmado: boolean
}

export type Token = {
  token: string
  tipo: string
  expiraEm: string
}

// "union type": só aceita um desses textos. Faz o papel do enum do Java
export type TipoCategoria = 'DESPESA' | 'RECEITA'
export type TipoConta = 'CONTA_CORRENTE' | 'POUPANCA' | 'CARTAO_CREDITO' | 'DINHEIRO'

export type Conta = {
  id: number
  nome: string
  tipo: TipoConta
  saldoInicial: number
  saldoAtual: number
  criadaEm: string
}

// o que mandamos no POST/PUT /contas
export type ContaDados = {
  nome: string
  tipo: TipoConta
  saldoInicial: number
}

export type Categoria = {
  id: number
  nome: string
  tipo: TipoCategoria
}

export type Lancamento = {
  id: number
  descricao: string
  valor: number
  data: string // "2026-12-10" (ano-mês-dia, sem horário)
  tipo: TipoCategoria
  contaId: number
  contaNome: string
  categoriaId: number
  categoriaNome: string
}

// o que mandamos no POST/PUT /lancamentos
export type LancamentoDados = {
  descricao: string
  valor: number
  data: string
  contaId: number
  categoriaId: number
}

// uma página de resultados (igual ao PaginaResponse<T> do Java)
export type Pagina<T> = {
  conteudo: T[]
  pagina: number
  tamanho: number
  totalElementos: number
  totalPaginas: number
}

// um limite de gasto de uma categoria de despesa num mês
export type Orcamento = {
  id: number
  categoriaId: number
  categoriaNome: string
  mes: string // "2026-12"
  limite: number
  gasto: number
  restante: number // negativo = estourou
  percentual: number // 85.1 = 85,1% do limite
}

// GET /orcamentos?mes=2026-12
export type ResumoOrcamentos = {
  mes: string
  totalLimite: number
  totalGasto: number
  totalRestante: number
  percentual: number
  orcamentos: Orcamento[]
}

// GET /dashboard?mes=2026-12
export type Dashboard = {
  mes: string
  receitas: number
  despesas: number
  resultado: number // receitas - despesas
  saldoContas: number // saldo atual somado de todas as contas
  gastosPorCategoria: { categoriaId: number; nome: string; valor: number; percentual: number }[]
  evolucao: { mes: string; receitas: number; despesas: number }[]
}

// resposta simples da API com um texto para mostrar. Ex.: { mensagem: "E-mail confirmado!" }
export type Mensagem = { mensagem: string }
