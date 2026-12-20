import { useState, type FormEvent } from 'react'

import { api, ErroApi } from '../api/cliente'
import type { Conta, ContaDados, TipoConta } from '../api/tipos'
import { lerValor, NOMES_TIPO_CONTA } from '../util/formato'
import { Campo, ESTILO_CAMPO } from './Campo'
import { Janela } from './Janela'

type Props = {
  conta?: Conta // veio preenchida = editar; vazia = nova
  aoFechar: () => void
  aoSalvar: () => void
}

export function FormularioConta({ conta, aoFechar, aoSalvar }: Props) {
  const editando = conta !== undefined

  const [nome, setNome] = useState(conta?.nome ?? '')
  const [tipo, setTipo] = useState<TipoConta>(conta?.tipo ?? 'CONTA_CORRENTE')
  const [saldoInicial, setSaldoInicial] = useState(conta ? String(conta.saldoInicial).replace('.', ',') : '')

  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setErrosCampos({})

    // vazio = começa com zero
    const saldo = saldoInicial.trim() === '' ? 0 : lerValor(saldoInicial)
    if (!Number.isFinite(saldo)) {
      setErrosCampos({ saldoInicial: 'Digite um valor, por exemplo 1.500,00 ou -200,00.' })
      return
    }

    const dados: ContaDados = { nome, tipo, saldoInicial: saldo }
    setEnviando(true)
    try {
      if (editando) {
        await api(`/contas/${conta.id}`, { metodo: 'PUT', corpo: dados })
      } else {
        await api('/contas', { metodo: 'POST', corpo: dados })
      }
      aoSalvar()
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

  return (
    <Janela titulo={editando ? 'Editar conta' : 'Nova conta'} aoFechar={aoFechar}>
      <form onSubmit={enviar} noValidate className="mt-4 space-y-4">
        <Campo id="nome" rotulo="Nome" erro={errosCampos.nome}>
          <input id="nome" value={nome} onChange={(e) => setNome(e.target.value)}
                 placeholder="Ex.: Nubank, Carteira" className={ESTILO_CAMPO} autoFocus />
        </Campo>

        <Campo id="tipo" rotulo="Tipo" erro={errosCampos.tipo}>
          <select id="tipo" value={tipo} onChange={(e) => setTipo(e.target.value as TipoConta)} className={ESTILO_CAMPO}>
            {/* Object.entries transforma { CONTA_CORRENTE: 'Conta corrente', ... } em pares [chave, nome] */}
            {Object.entries(NOMES_TIPO_CONTA).map(([valor, texto]) => (
              <option key={valor} value={valor}>{texto}</option>
            ))}
          </select>
        </Campo>

        <Campo id="saldoInicial" rotulo="Saldo inicial (R$)" erro={errosCampos.saldoInicial}
               dica="Quanto tinha na conta quando você começou a usar o sistema. Pode ser negativo.">
          <input id="saldoInicial" inputMode="decimal" value={saldoInicial}
                 onChange={(e) => setSaldoInicial(e.target.value)} placeholder="0,00" className={ESTILO_CAMPO} />
        </Campo>

        {erro && Object.keys(errosCampos).length === 0 && (
          <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{erro}</p>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" onClick={aoFechar}
                  className="rounded-lg px-4 py-2 text-sm text-slate-700 hover:bg-slate-100">Cancelar</button>
          <button type="submit" disabled={enviando}
                  className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700 disabled:opacity-60">
            {enviando ? 'Salvando...' : 'Salvar'}
          </button>
        </div>
      </form>
    </Janela>
  )
}
