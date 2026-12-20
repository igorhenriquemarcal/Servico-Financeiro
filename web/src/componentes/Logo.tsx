import { PiggyBank } from 'lucide-react'

// o quadrado limão com o cofrinho (o mesmo do topo da barra lateral)
export function Logo({ tamanho = 48 }: { tamanho?: number }) {
  return (
    <span className="inline-flex items-center justify-center rounded-2xl bg-destaque text-slate-900"
          style={{ width: tamanho, height: tamanho }}>
      <PiggyBank size={tamanho / 2} strokeWidth={2.2} />
    </span>
  )
}
