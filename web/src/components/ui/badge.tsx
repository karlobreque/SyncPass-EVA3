import type { HTMLAttributes } from 'react'
import { cn } from '../../lib/utils'

type BadgeTone = 'success' | 'danger' | 'neutral'

const toneClass: Record<BadgeTone, string> = {
  success: 'status-chip-success',
  danger: 'status-chip-danger',
  neutral: '',
}

export function Badge({
  tone = 'neutral',
  className,
  ...props
}: HTMLAttributes<HTMLSpanElement> & { tone?: BadgeTone }) {
  return <span className={cn('status-chip', toneClass[tone], className)} {...props} />
}
