import type { ReactNode } from 'react'
import { CircleAlert, CircleCheck, Info, type LucideIcon } from 'lucide-react'

type Tipo = 'sucesso' | 'erro' | 'atencao'

const ESTILO: Record<Tipo, { classe: string; icone: LucideIcon }> = {
  sucesso: { classe: 'bg-emerald-50 text-emerald-800', icone: CircleCheck },
  erro: { classe: 'bg-red-50 text-red-700', icone: CircleAlert },
  atencao: { classe: 'bg-amber-50 text-amber-800', icone: Info },
}

// caixinha colorida com ícone para mensagens: deu certo (verde), deu errado (vermelho), atenção (amarelo)
export function Aviso({ tipo, children }: { tipo: Tipo; children: ReactNode }) {
  const { classe, icone: Icone } = ESTILO[tipo]
  return (
    // role="alert": leitores de tela (para quem não enxerga) anunciam a mensagem assim que ela aparece
    <div role="alert" className={`flex gap-2 rounded-2xl px-3 py-2.5 text-sm ${classe}`}>
      <Icone size={18} className="mt-px shrink-0" />
      <div className="min-w-0">{children}</div>
    </div>
  )
}
