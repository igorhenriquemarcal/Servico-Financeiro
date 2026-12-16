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
