import { Button } from '../ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card'

export function AuthCard({ onSignIn }: { onSignIn: () => void }) {
  return (
    <Card className="p-6 sm:p-8">
      <CardHeader className="mb-5 flex justify-center">
        <div className="brand-mark h-14 w-14 text-2xl">S</div>
      </CardHeader>
      <CardContent>
        <p className="text-center text-[10px] font-bold uppercase tracking-[0.16em] text-[var(--brand-dark)]">
          Acceso institucional
        </p>
        <CardTitle className="mt-1 text-center">Bienvenido de vuelta</CardTitle>
        <CardDescription className="mt-2 text-center">
          Ingresa con tu cuenta Duoc UC para gestionar proyectos, eventos y asistencias.
        </CardDescription>

        <Button size="lg" className="mt-6" onClick={onSignIn}>
          Iniciar sesión
        </Button>

        <p className="mt-5 text-center text-xs text-[var(--muted)]">
          Autenticación segura mediante AWS Cognito
        </p>
      </CardContent>
    </Card>
  )
}
