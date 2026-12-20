// O formato dos dados que a API devolve (iguais aos records *Response do Java)

export type Usuario = {
  id: number
  nome: string
  email: string
  criadoEm: string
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
