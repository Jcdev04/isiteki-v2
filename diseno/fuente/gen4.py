#!/usr/bin/env python3
"""Ronda del 19 de diciembre (noche): entrar con Google, compañero de racha por invitación y la clave del conector.

Reemplaza Entrar y Perfil, quita Entrar-codigo y agrega cinco pantallas. El resto sale igual que en gen3.
"""
import json, os, re
import gen, gen3
from gen3 import *  # noqa: F401,F403

# Íconos nuevos (Tabler, trazo).
gen.ICONS.update({
    'key': ['M16.555 3.843l3.602 3.602a2.877 2.877 0 0 1 0 4.069l-2.643 2.643a2.877 2.877 0 0 1 -4.069 0l-.301 -.301l-6.558 6.558a2 2 0 0 1 -1.239 .578l-.175 .008h-1.172a1 1 0 0 1 -.993 -.883l-.007 -.117v-1.172a2 2 0 0 1 .467 -1.284l.119 -.13l.414 -.414h2v-2h2v-2l2.144 -2.144l-.301 -.301a2.877 2.877 0 0 1 0 -4.069l2.643 -2.643a2.877 2.877 0 0 1 4.069 0z',
            'M15 9h.01'],
    'copy': ['M7 9.667a2.667 2.667 0 0 1 2.667 -2.667h8.666a2.667 2.667 0 0 1 2.667 2.667v8.666a2.667 2.667 0 0 1 -2.667 2.667h-8.666a2.667 2.667 0 0 1 -2.667 -2.667z',
             'M4.012 16.737a2.005 2.005 0 0 1 -1.012 -1.737v-10c0 -1.1 .9 -2 2 -2h10c.75 0 1.158 .385 1.5 1'],
    'share': ['M3 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0', 'M15 6a3 3 0 1 0 6 0a3 3 0 1 0 -6 0', 'M15 18a3 3 0 1 0 6 0a3 3 0 1 0 -6 0',
              'M8.7 10.7l6.6 -3.4', 'M8.7 13.3l6.6 3.4'],
    'user-plus': ['M8 7a4 4 0 1 0 8 0a4 4 0 0 0 -8 0', 'M16 19h6', 'M19 16v6', 'M6 21v-2a4 4 0 0 1 4 -4h4'],
    'link': ['M9 15l6 -6', 'M11 6l.463 -.536a5 5 0 0 1 7.071 7.072l-.534 .464', 'M13 18l-.397 .534a5.068 5.068 0 0 1 -7.127 0a4.972 4.972 0 0 1 0 -7.071l.524 -.463'],
    'ticket': ['M15 5l0 2', 'M15 11l0 2', 'M15 17l0 2',
               'M5 5h14a2 2 0 0 1 2 2v3a2 2 0 0 0 0 4v3a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-3a2 2 0 0 0 0 -4v-3a2 2 0 0 1 2 -2'],
})

SEC = f'font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}'

# La "G" de Google, en sus cuatro colores, como se usa en los botones de "Continuar con Google".
GOOGLE_G = ('<svg width="22" height="22" viewBox="0 0 48 48" aria-hidden="true">'
            '<path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/>'
            '<path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/>'
            '<path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/>'
            '<path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/></svg>')


def secondary(text, icon=None, href=None, h=54, bg=G):
    style = (f'width: 100%; box-sizing: border-box; display: flex; align-items: center; justify-content: center; gap: 8px; height: {h}px; border-radius: 18px; '
             f'background: {bg}; color: {INK}; box-shadow: {SH if bg == W else "none"}; font-size: 17px; font-weight: 700')
    inner = (ic(icon, 22, 2.2) if icon else '') + text
    if href:
        return f'<a href="{href}.dc.html" style="{style}">{inner}</a>'
    return f'<button style="{style}">{inner}</button>'


# ---------- Entrar ----------

def entrar():
    """Un solo paso: Continuar con Google. Ya no hay correo ni código."""
    body = f'''
<div style="flex: 1; display: flex; flex-direction: column; justify-content: center; gap: 32px; padding: 0 24px">
<div style="display: flex; flex-direction: column; gap: 14px">
<span style="display: grid; place-items: center; width: 64px; height: 64px; border-radius: 22px; background: {INK}; color: {W}">{ic('check', 36, 3)}</span>
{h1('Isiteki', 40, 44)}
<div style="font-size: 18px; line-height: 26px; font-weight: 600; color: {T2}">Empieza por lo primero.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 12px">
<a href="Hoy-lista.dc.html" style="display: flex; align-items: center; justify-content: center; gap: 12px; height: 56px; border-radius: 18px; background: {W}; box-shadow: inset 0 0 0 1.5px {LINE}, {SH}; font-size: 17px; font-weight: 700">{GOOGLE_G}Continuar con Google</a>
<div style="padding: 0 4px; {SEC}">No hay contraseña. Usamos tu cuenta de Google solo para saber quién eres.</div>
</div>
</div>'''
    return page('Entrar', body)


# ---------- Perfil ----------

def perfil(extra=''):
    """Racha con: abre el compañero. Conectar con Claude: la dirección y la clave."""
    body = f'''
{back_header('Perfil', '', 'Hoy-lista').replace(sub(''), '')}
<div style="display: flex; align-items: center; gap: 14px; margin: 4px 16px 0; padding: 16px; border-radius: 24px; background: {W}; box-shadow: {SH}">
{avatar(56, 'J', None)}
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 19px; line-height: 26px; font-weight: 800">Jesús</span>
<span style="font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}; overflow-wrap: anywhere">jesus@ejemplo.com</span>
</span>
<button aria-label="Cambiar nombre" style="flex: none; display: grid; place-items: center; width: 48px; height: 48px; border-radius: 50%; background: {G}">{ic('pencil', 20)}</button>
</div>
{gap(16)}
{group(row('link', 'Conectar con Claude', '', 'Conectar-claude') + row('users', 'Racha con', 'Julio', 'Companero') + row('palette', 'Áreas', '4', 'Areas', last=True))}
{gap(16)}
{group(row('alarm', 'Alarma para planificar', '9:30 pm') + row('clock', 'Por horas desde', '7:00 am') + row('layout-list', 'Vista inicial de Hoy', 'Lista', last=True))}
{gap(16)}
{group(row('logout', 'Cerrar sesión', '', 'Entrar', color=RED, last=True))}
{extra}'''
    return page('Perfil y ajustes', body)


# ---------- Conectar con Claude ----------

def conectar_claude():
    """La dirección del conector y la clave, recién creada: se ve una sola vez."""
    def field(label_txt, value, mono=False):
        fam = "; font-family: ui-monospace, 'SF Mono', Menlo, monospace; font-size: 15px" if mono else '; font-size: 15px'
        return (f'<div style="display: flex; flex-direction: column; gap: 8px">{flab(label_txt)}'
                f'<div style="display: flex; align-items: center; gap: 8px; min-height: 56px; padding: 0 6px 0 16px; border-radius: 18px; background: {W}; box-shadow: {SH}">'
                f'<span style="flex: 1; min-width: 0; overflow-wrap: anywhere; font-weight: 600{fam}">{value}</span>'
                f'<button aria-label="Copiar {label_txt.lower()}" style="flex: none; display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 12px; '
                f'border-radius: 14px; background: {G}; font-size: 14px; font-weight: 700">{ic("copy", 18, 2.2)}Copiar</button></div></div>')
    body = f'''
{back_header('Conectar con Claude', 'Para que Claude maneje tus tareas', 'Perfil')}
<div style="display: flex; flex-direction: column; gap: 18px; margin: 8px 16px 0">
<div style="{SEC}; padding: 0 4px">En Claude, agrega un conector propio con esta dirección y tu clave.</div>
{field('Dirección', 'https://tu-proyecto.supabase.co/functions/v1/mcp')}
{field('Tu clave', 'isk_7Qm2rXd9…Lw4p', mono=True)}
<div style="display: flex; align-items: flex-start; gap: 10px; padding: 14px 16px; border-radius: 18px; background: {AMB}; color: {AMB_T}; font-size: 15px; line-height: 22px; font-weight: 600">
<span style="flex: none; display: flex; margin-top: 1px">{ic('key', 20, 2.2)}</span><span>Solo se ve ahora. Guárdala en Claude. Si la pierdes, crea otra.</span></div>
</div>
<div style="flex: none; margin-top: auto; display: flex; flex-direction: column; gap: 2px; padding: 12px 16px 16px">
{primary('Listo', 'check', href='Perfil', h=56)}
{text_btn('Crear otra clave', 'Conectar-claude', RED)}
<div style="text-align: center; {SEC}">Crear otra anula esta. Claude dejará de entrar hasta que pegues la nueva.</div>
</div>'''
    return page('Conectar con Claude', body)


# ---------- Compañero de racha ----------

def companero():
    """Desde Perfil: con quién es la racha, y salir. Salir pregunta antes."""
    inner = f'''
{sheet_title('Racha con Julio', 'Juntos desde el lunes 15 · 6 días')}
<div style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 14px 0 12px; border-radius: 20px; background: {G}">
{avatar(40, 'Ju', None)}<span style="flex: 1; display: flex; flex-direction: column"><span style="font-size: 16px; line-height: 22px; font-weight: 700">Julio</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 500; color: {T2}">Solo ves si confirmó y a qué hora. Nunca sus tareas.</span></span></div>
<div style="display: flex; flex-direction: column; gap: 2px">
<button style="display: flex; align-items: center; justify-content: center; height: 52px; border-radius: 18px; box-shadow: inset 0 0 0 1.5px {RED}; color: {RED}; font-size: 16px; font-weight: 700">Salir de la racha</button>
<div style="padding: 6px 4px 0; text-align: center; {SEC}">Se pierde la racha de 6 días para los dos. Antes te pregunta.</div>
</div>
{text_btn('Cerrar', 'Perfil')}'''
    return perfil(sheet_over(inner)).replace('<title>Perfil y ajustes</title>', '<title>Perfil · compañero de racha</title>')


def racha_sola(extra=''):
    """Racha sin compañero: cuenta solo tus días, e invita a alguien."""
    def hist(d, text, last=False, reset=False):
        border = '' if last else f'; border-bottom: 1px solid {G}'
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 40px{border}; font-size: 14px; line-height: 20px">'
                f'<span style="flex: none; width: 64px; font-weight: 700">{d}</span>'
                f'<span style="flex: 1; font-weight: 500; color: {RED if reset else T2}">{text}</span></div>')
    history = (hist('Mié 23', 'Tú 9:42 pm') + hist('Mar 22', 'Tú 10:05 pm') + hist('Lun 21', 'Tú 9:15 pm')
               + hist('Dom 20', 'Se reinició: faltó un plan', last=True, reset=True))
    body = f'''
{header('Racha', 'Todavía sin compañero')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px; padding: 16px 20px 16px; border-radius: 28px; background: {AMB}; color: {AMB_T}">
<div style="display: flex; align-items: center; gap: 12px">
<span style="flex: none; display: flex; align-items: flex-end; gap: 6px">{ic('flame', 40, 2.2)}<span style="font-size: 68px; line-height: 60px; font-weight: 800; letter-spacing: -0.04em">3</span></span>
<span style="display: flex; flex-direction: column"><span style="font-size: 22px; line-height: 28px; font-weight: 800">días planificando</span>
<span style="font-size: 14px; line-height: 20px; font-weight: 700">Para mañana · jueves 24</span></span>
</div>
<div style="font-size: 14px; line-height: 20px; font-weight: 600">Con un compañero, sube cuando los dos confirman.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{primary('Invitar a alguien', 'user-plus', href='Racha-invitar', h=54)}
{secondary('Tengo un código', 'ticket', href='Racha-codigo', h=54, bg=W)}
</div>
{label('Días planificados')}
<div style="display: flex; flex-direction: column; margin: 0 16px; padding: 2px 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
{history}
</div>
<div style="flex: 1"></div>
{nav('Racha')}
{extra}'''
    return page('Racha · sin compañero', body)


def racha_invitar():
    """El código para el compañero. El servicio no manda nada: lo compartes tú."""
    inner = f'''
{sheet_title('Tu código', 'Pásaselo a tu compañero. Vale 7 días y sirve una vez.')}
<div style="display: grid; place-items: center; height: 84px; border-radius: 20px; background: {G}; font-size: 34px; line-height: 40px; font-weight: 800; letter-spacing: 0.08em; font-family: ui-monospace, 'SF Mono', Menlo, monospace">K7QM-2RXD</div>
<div style="display: flex; gap: 8px">
<div style="flex: 1; display: flex; flex-direction: column">{primary('Compartir', 'share', h=54).replace('<button style="', '<button style="width: 100%; ')}</div>
<div style="flex: 1; display: flex; flex-direction: column">{secondary('Copiar', 'copy', h=54)}</div>
</div>
<div style="padding: 0 4px; text-align: center; {SEC}">Cuando lo acepte, la racha empieza a contar desde el día siguiente.</div>
{text_btn('Cerrar', 'Racha-sola')}'''
    html = racha_sola(sheet_over(inner))
    return html.replace('<title>Racha · sin compañero</title>', '<title>Racha · invitar</title>')


def racha_codigo():
    """Aceptar una invitación: escribir o pegar el código."""
    inner = f'''
{sheet_title('Tengo un código', 'Escribe el código que te pasó tu compañero.')}
<input type="text" value="K7QM-2RXD" aria-label="Código de invitación" style="height: 60px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 18px; outline: 0; background: {W}; font-size: 24px; font-weight: 800; letter-spacing: 0.08em; text-align: center; font-family: ui-monospace, 'SF Mono', Menlo, monospace">
{primary('Aceptar', 'check', href='Racha', h=56)}
<div style="padding: 0 4px; text-align: center; {SEC}">Desde mañana, la racha sube cuando los dos confirman.</div>
{text_btn('Cerrar', 'Racha-sola')}'''
    html = racha_sola(sheet_over(inner))
    return html.replace('<title>Racha · sin compañero</title>', '<title>Racha · tengo un código</title>')


NEW4 = {'Entrar': entrar, 'Perfil': perfil}
TITLES4 = {'Entrar': 'Entrar · con Google'}
ADD4 = [('Conectar-claude', 'Conectar con Claude', conectar_claude, 2350, 3328),
        ('Companero', 'Perfil · compañero de racha', companero, 2820, 3328),
        ('Racha-sola', 'Racha · sin compañero', racha_sola, 3290, 3328),
        ('Racha-invitar', 'Racha · invitar', racha_invitar, 3760, 3328),
        ('Racha-codigo', 'Racha · tengo un código', racha_codigo, 4230, 3328)]
SCREENS4 = [(f, TITLES4.get(f, t), NEW4.get(f, fn)) for f, t, fn in gen3.SCREENS3 if f != 'Entrar-codigo']
SCREENS4 += [(f, t, fn) for f, t, fn, _x, _y in ADD4]


if __name__ == '__main__':
    if os.environ.get('ALT'):
        gen.OUT = os.path.join(gen.HERE, '..', os.environ['ALT'], 'project')
        gen.CHECK = os.path.join(gen.HERE, '..', os.environ['ALT'], 'check')
        os.makedirs(gen.OUT, exist_ok=True); os.makedirs(gen.CHECK, exist_ok=True)
    for f, title, fn in SCREENS4:
        html = gen3.lighten(fn())
        open(os.path.join(gen.OUT, f + '.dc.html'), 'w', encoding='utf-8').write(html)
        plain = html.replace('<script src="./support.js"></script>', '')
        plain = re.sub(r'</?x-dc>|</?helmet>', '', plain)
        plain = re.sub(r'<script type="text/x-dc".*?</script>', '', plain, flags=re.S)
        plain = plain.replace('.dc.html"', '.html"')
        open(os.path.join(gen.CHECK, f + '.html'), 'w', encoding='utf-8').write(plain)
    json.dump([[f, t, x, y] for f, t, _fn, x, y in ADD4] + [['Entrar', TITLES4['Entrar'], None, None]],
              open(os.path.join(gen.HERE, 'boards4.json'), 'w'), ensure_ascii=False)
    print(len(SCREENS4), 'pantallas')
