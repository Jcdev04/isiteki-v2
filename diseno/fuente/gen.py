#!/usr/bin/env python3
"""Genera las mesas de trabajo (.dc.html) del estilo C para el lienzo de Claude Design."""
import json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'canvas', 'project')
CHECK = os.path.join(HERE, '..', 'canvas', 'check')
ICONS = json.load(open(os.path.join(HERE, 'icons.json')))

G, W, INK, T2, LINE = '#ECEFF5', '#FFFFFF', '#111827', '#4B5565', '#DDE2EA'
SH = '0 1px 2px rgba(17, 24, 39, 0.08)'
SH2 = '0 8px 24px rgba(17, 24, 39, 0.08)'
AMB, AMB_T, AMB_I = '#FFE7A3', '#3D2600', '#7A4B00'
RED = '#B42318'
AREAS = {
    'trabajo': dict(name='Trabajo', icon='briefcase', strong='#1D4ED8', text='#1D4ED8', tint='#DBE7FF'),
    'tindivo': dict(name='Tindivo', icon='rocket', strong='#C2410C', text='#9A3412', tint='#FFE4CC'),
    'finanzas': dict(name='Finanzas', icon='coin', strong='#15803D', text='#166534', tint='#D3F5DE'),
    'personal': dict(name='Personal', icon='heart', strong='#6D28D9', text='#5B21B6', tint='#E9DDFF'),
    'none': dict(name='Sin área', icon='tag', strong='#4B5565', text='#4B5565', tint='#E2E6EE'),
}


def ic(name, size=22, sw=2, color='currentColor'):
    paths = ''.join(f'<path d="{p}"/>' for p in ICONS[name])
    return (f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" stroke="{color}" '
            f'stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">{paths}</svg>')


PAGE = '''<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8">
<title>@TITLE@</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@500;600;700;800&display=swap" rel="stylesheet">
<style>
body{margin:0}
a{color:inherit;text-decoration:none}a:hover{color:inherit}
button{font:inherit;color:inherit;background:none;border:0;padding:0;cursor:pointer;text-align:left}
input{font:inherit;color:inherit}
input::placeholder{color:#5B6475;opacity:1}
</style>
</helmet>
<div style="position: relative; width: 390px; height: 844px; box-sizing: border-box; display: flex; flex-direction: column; background: @BG@; color: @FG@; font-family: 'Plus Jakarta Sans', system-ui, sans-serif; overflow: hidden">
@BODY@
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":390,"height":844}}'>
class Component extends DCLogic {
renderVals() {
return {};
}
}
</script>
</body>
</html>
'''


def page(title, body, bg=G, fg=INK):
    return PAGE.replace('@TITLE@', title).replace('@BG@', bg).replace('@FG@', fg).replace('@BODY@', body.strip())


# ---------- piezas compartidas ----------

TABS = [('Hoy', 'sun', 'Hoy-lista'), ('Inbox', 'inbox', 'Inbox'), ('Semana', 'calendar', 'Semana'),
        ('Hábitos', 'repeat', 'Habitos'), ('Racha', 'flame', 'Racha')]


def nav(active):
    items = ''
    for label, icon, f in TABS:
        on = label == active
        cur = ' aria-current="page"' if on else ''
        items += (f'<a href="{f}.dc.html"{cur} style="display: flex; flex-direction: column; align-items: center; '
                  f'justify-content: center; gap: 4px; font-size: 13px; font-weight: {800 if on else 600}; '
                  f'color: {INK if on else T2}">{ic(icon, 24, 2.4 if on else 2)}{label}</a>\n')
    return (f'<nav style="flex: none; display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); height: 68px; '
            f'background: {W}; border-top: 1px solid {LINE}">\n{items}</nav>')


def capture(ph='¿Qué tienes en la cabeza?'):
    return (f'<label style="flex: none; display: flex; align-items: center; gap: 10px; height: 52px; margin: auto 16px 10px; '
            f'padding: 0 16px 0 8px; border-radius: 26px; background: {W}; box-shadow: {SH}">'
            f'<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 50%; '
            f'background: {INK}; color: {W}">{ic("plus", 20, 2.4)}</span>'
            f'<input type="text" placeholder="{ph}" aria-label="Capturar una tarea" style="flex: 1; min-width: 0; height: 100%; '
            f'border: 0; outline: 0; background: transparent; font-size: 16px; font-weight: 500"></label>')


def h1(text, size=30, lh=36):
    return (f'<h1 style="margin: 0; font-size: {size}px; line-height: {lh}px; font-weight: 800; '
            f'letter-spacing: -0.02em">{text}</h1>')


def sub(text):
    return f'<div style="font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">{text}</div>'


def header(title, subtitle, right=''):
    return (f'<div style="flex: none; display: flex; align-items: center; justify-content: space-between; gap: 8px; '
            f'padding: 16px 16px 8px 20px"><div style="display: flex; flex-direction: column">{h1(title)}{sub(subtitle)}</div>'
            f'<div style="display: flex; align-items: center; gap: 8px">{right}</div></div>')


def back_header(title, subtitle, back, right=''):
    return (f'<div style="flex: none; display: flex; align-items: center; gap: 4px; padding: 16px 16px 8px 8px">'
            f'<a href="{back}.dc.html" aria-label="Volver" style="flex: none; display: grid; place-items: center; width: 44px; '
            f'height: 44px">{ic("chevron-left", 26, 2.2)}</a>'
            f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">{h1(title, 26, 32)}{sub(subtitle)}</div>'
            f'{right}</div>')


def pill_link(href, icon, text, bg=W, fg=INK, label=''):
    aria = f' aria-label="{label}"' if label else ''
    return (f'<a href="{href}.dc.html"{aria} style="display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 14px; '
            f'border-radius: 22px; background: {bg}; color: {fg}; box-shadow: {SH}; font-size: 14px; font-weight: 700">'
            f'{ic(icon, 18, 2.2)}{text}</a>')


def avatar(size=44, text='J', href='Perfil'):
    inner = (f'display: grid; place-items: center; width: {size}px; height: {size}px; border-radius: 50%; '
             f'background: {INK}; color: {W}; font-size: {round(size * 0.4)}px; font-weight: 800')
    if href:
        return f'<a href="{href}.dc.html" aria-label="Perfil y ajustes" style="flex: none; {inner}">{text}</a>'
    return f'<span style="flex: none; {inner}">{text}</span>'


def tile(area, size=36, radius=12, isz=20):
    a = AREAS[area]
    return (f'<span style="flex: none; display: grid; place-items: center; width: {size}px; height: {size}px; '
            f'border-radius: {radius}px; background: {a["tint"]}; color: {a["text"]}">{ic(a["icon"], isz)}</span>')


def box(area, done=False, label=''):
    a = AREAS[area]
    if done:
        mark = (f'<span style="display: grid; place-items: center; width: 28px; height: 28px; border-radius: 10px; '
                f'background: {a["strong"]}; color: {W}">{ic("check", 18, 3)}</span>')
    else:
        mark = (f'<span style="width: 28px; height: 28px; box-sizing: border-box; border: 2.5px solid {a["strong"]}; '
                f'border-radius: 10px"></span>')
    return (f'<button aria-label="{label}" style="flex: none; display: grid; place-items: center; width: 44px; '
            f'height: 44px">{mark}</button>')


def when(text, color=T2):
    return (f'<span style="display: inline-flex; align-items: center; gap: 4px; color: {color}">'
            f'{ic("clock", 14, 2.2)}{text}</span>')


def task(title, area, time=None, done=False, h=64):
    a = AREAS[area]
    t = when(time) if time else f'<span style="color: {T2}">Sin hora</span>'
    deco = f'; text-decoration: line-through; color: {T2}' if done else ''
    return (f'<div style="display: flex; align-items: center; gap: 8px; min-height: {h}px; padding: 0 14px 0 8px; '
            f'border-radius: 22px; background: {W}; box-shadow: {SH}">'
            f'{box(area, done, ("Deshacer: " if done else "Marcar hecha: ") + title)}'
            f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
            f'<span style="font-size: 16px; line-height: 22px; font-weight: 700{deco}">{title}</span>'
            f'<span style="display: flex; align-items: center; gap: 6px; font-size: 13px; line-height: 18px; font-weight: 600">'
            f'{t}<span style="color: {T2}">·</span><span style="color: {a["text"]}">{a["name"]}</span></span></div>'
            f'{tile(area)}</div>')


def label(text, right=''):
    return (f'<div style="display: flex; align-items: center; justify-content: space-between; padding: 14px 20px 8px; '
            f'font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}"><span>{text}</span>{right}</div>')


def primary(text, icon=None, href=None, h=54, bg=INK, fg=W, margin='0'):
    style = (f'display: flex; align-items: center; justify-content: center; gap: 8px; height: {h}px; margin: {margin}; '
             f'border-radius: 18px; background: {bg}; color: {fg}; font-size: 17px; font-weight: 700')
    inner = (ic(icon, 22, 2.4) if icon else '') + text
    if href:
        return f'<a href="{href}.dc.html" style="{style}">{inner}</a>'
    return f'<button style="{style}">{inner}</button>'


def chip(text, on=False, icon=None, h=44):
    bg, fg = (INK, W) if on else (W, INK)
    pressed = ' aria-pressed="true"' if on else ' aria-pressed="false"'
    return (f'<button{pressed} style="display: flex; align-items: center; gap: 6px; height: {h}px; padding: 0 14px; '
            f'border-radius: {h // 2}px; background: {bg}; color: {fg}; box-shadow: {SH}; font-size: 14px; font-weight: 700">'
            f'{ic(icon, 18, 2.2) if icon else ""}{text}</button>')


def row(icon, title, value='', href=None, color=INK, last=False):
    border = '' if last else f'; border-bottom: 1px solid {G}'
    tag, attr = ('a', f' href="{href}.dc.html"') if href else ('button', '')
    return (f'<{tag}{attr} style="display: flex; align-items: center; gap: 12px; min-height: 56px; padding: 0 12px 0 12px; '
            f'width: 100%; box-sizing: border-box{border}; color: {color}">'
            f'<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 12px; '
            f'background: {G}">{ic(icon, 20)}</span>'
            f'<span style="flex: 1; font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
            f'<span style="font-size: 14px; font-weight: 600; color: {T2}">{value}</span>'
            f'{ic("chevron-right", 20, 2.2, T2)}</{tag}>')


def group(rows):
    return (f'<div style="display: flex; flex-direction: column; margin: 0 16px; border-radius: 22px; background: {W}; '
            f'box-shadow: {SH}; overflow: hidden">{rows}</div>')


# ---------- pantallas ----------

def hoy_header(view):
    other = pill_link('Hoy-horas', 'clock', 'Por horas') if view == 'lista' else pill_link('Hoy-lista', 'list', 'Lista')
    racha = (f'<a href="Racha.dc.html" aria-label="Racha: 6 días juntos" style="display: flex; align-items: center; gap: 4px; '
             f'height: 44px; padding: 0 12px; border-radius: 22px; background: {AMB}; color: {AMB_T}; font-size: 16px; '
             f'font-weight: 800">{ic("flame", 20, 2.2)}6</a>')
    return header('Hoy', 'Mié 23 dic', other + racha + avatar())


def hoy_lista():
    a = AREAS['trabajo']
    first = f'''
<div style="margin: 0 16px; padding: 18px 20px 20px; border-radius: 28px; background: {W}; box-shadow: {SH2}; display: flex; flex-direction: column; gap: 12px">
<div style="display: flex; align-items: center; gap: 12px">
{tile('trabajo', 44, 14, 22)}
<div style="flex: 1; display: flex; flex-direction: column">
<span style="font-size: 15px; line-height: 20px; font-weight: 700; color: {a['text']}">Lo primero</span>
<span style="font-size: 14px; line-height: 18px; font-weight: 500; color: {T2}">Trabajo</span>
</div>
<span style="display: flex; align-items: center; gap: 5px; height: 32px; padding: 0 12px; border-radius: 16px; background: {G}; font-size: 14px; font-weight: 700">{ic('clock', 16, 2.2)}9:00 – 10:30 am</span>
</div>
<div style="font-size: 25px; line-height: 30px; font-weight: 800; letter-spacing: -0.02em; text-wrap: balance">Probar el bot con datos reales</div>
<div style="display: flex; align-items: center; gap: 6px; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">{ic('star', 16)}Paso de Entregar el bot · viernes</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 8px; height: 52px; border-radius: 18px; background: {a['strong']}; color: {W}; font-size: 17px; font-weight: 700">{ic('check', 22, 2.4)}Hecha</button>
</div>'''
    habits = ''
    for icon, area, done, name in [('droplet', 'personal', True, 'Tomar agua'), ('coin', 'tindivo', True, 'Números de Tindivo'),
                                   ('walk', 'personal', False, 'Caminar'), ('book', 'personal', False, 'Leer')]:
        ar = AREAS[area]
        if done:
            st = f'background: {ar["strong"]}; color: {W}'
        else:
            st = f'background: {W}; color: {ar["text"]}; box-sizing: border-box; border: 2px solid {ar["strong"]}'
        habits += (f'<span role="img" aria-label="{name}: {"hecho" if done else "pendiente"}" style="display: grid; '
                   f'place-items: center; width: 36px; height: 36px; border-radius: 50%; {st}">'
                   f'{ic("check", 18, 3) if done else ic(icon, 18)}</span>')
    body = f'''
{hoy_header('lista')}
{first}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{task('Avanzar login de Tindivo', 'tindivo', '11:00 am')}
{task('Llamar al banco', 'finanzas')}
</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; margin: 0 16px; font-size: 14px; font-weight: 700">2 más anotadas para hoy{ic('chevron-down', 18, 2.2)}</button>
<a href="Habitos.dc.html" style="display: flex; align-items: center; gap: 10px; min-height: 60px; margin: 0 16px; padding: 0 12px 0 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<span style="flex: 1; display: flex; flex-direction: column">
<span style="display: flex; align-items: center; gap: 6px; font-size: 15px; line-height: 20px; font-weight: 700">{ic('repeat', 16, 2.2)}Hábitos</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">2 de 4 hoy</span>
</span>
<span style="display: flex; gap: 6px">{habits}</span>
</a>
<a href="Dia.dc.html" style="display: flex; align-items: center; gap: 12px; min-height: 60px; margin: 8px 16px 0; padding: 0 14px 0 12px; border-radius: 22px; background: {AMB}; color: {AMB_T}">
<span style="flex: none; display: grid; place-items: center; width: 40px; height: 40px; border-radius: 14px; background: {W}">{ic('sunrise', 22)}</span>
<span style="flex: 1; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">Planifica mañana</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600">Julio ya confirmó · faltas tú</span>
</span>
{ic('chevron-right', 20, 2.2)}
</a>
{capture()}
{nav('Hoy')}'''
    return page('Hoy · lista', body)


def hoy_horas():
    H = 46  # px por hora
    first, last = 8, 17

    def y(t):
        return round((t - first) * H) + 12

    lines = ''
    for hr in range(first, last + 1):
        lab = f'{hr if hr <= 12 else hr - 12} {"am" if hr < 12 else "pm"}'
        lines += (f'<div style="position: absolute; left: 0; right: 12px; top: {y(hr) - 9}px; display: flex; align-items: center; '
                  f'gap: 8px"><span style="flex: none; width: 46px; text-align: right; font-size: 13px; line-height: 18px; '
                  f'font-weight: 600; color: {T2}">{lab}</span><span style="flex: 1; height: 1px; background: {LINE}"></span></div>\n')

    def block(t0, t1, title, area, note='', done=False, habit=False):
        a = AREAS[area]
        hgt = y(t1) - y(t0) - 3
        deco = '; text-decoration: line-through' if done else ''
        bg = G if done else a['tint']
        fg = T2 if done else a['text']
        extra = (f'<span style="font-size: 13px; line-height: 18px; font-weight: 600">{note}</span>' if note and hgt >= 44 else '')
        pre = ic('repeat', 14, 2.4) if habit else ''
        dirn = 'column' if hgt >= 44 else 'row'
        return (f'<div style="position: absolute; left: 62px; right: 12px; top: {y(t0) + 1}px; height: {hgt}px; box-sizing: border-box; '
                f'padding: {"8px 12px" if hgt >= 44 else "0 12px"}; border-radius: {12 if hgt >= 44 else 9}px; background: {bg}; color: {fg}; display: flex; '
                f'flex-direction: {dirn}; {"align-items: center; gap: 6px; " if dirn == "row" else "gap: 1px; "}overflow: hidden">'
                f'{pre}<span style="font-size: {15 if hgt >= 44 else 13}px; line-height: {20 if hgt >= 44 else 18}px; font-weight: 700; color: {T2 if done else INK}{deco}; '
                f'white-space: nowrap; overflow: hidden; text-overflow: ellipsis">{title}</span>{extra}</div>\n')

    blocks = (block(8, 8.5, 'Responder correos', 'trabajo', done=True)
              + block(9, 10.5, 'Probar el bot con datos reales', 'trabajo', 'Lo primero · hasta 10:30 am')
              + block(11, 12, 'Avanzar login de Tindivo', 'tindivo', '11:00 am – 12:00 pm')
              + block(15, 15.5, 'Revisar métricas de la semana', 'trabajo')
              + block(16, 16.5, 'Caminar 20 minutos', 'personal', habit=True))
    now = (f'<div role="img" aria-label="Ahora: 10:15 am" style="position: absolute; left: 56px; right: 12px; top: {y(10.25) - 5}px; '
           f'display: flex; align-items: center"><span style="flex: none; width: 10px; height: 10px; border-radius: 50%; '
           f'background: {RED}"></span><span style="flex: 1; height: 2px; background: {RED}"></span></div>')

    def loose(title, area):
        a = AREAS[area]
        return (f'<div style="display: flex; align-items: center; gap: 4px; min-height: 52px; padding: 0 6px 0 4px; border-radius: 18px; '
                f'background: {W}; box-shadow: {SH}">{box(area, False, "Marcar hecha: " + title)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 13px; line-height: 16px; font-weight: 600; color: {a["text"]}">{a["name"]}</span></span>'
                f'<a href="Cuando.dc.html" style="display: flex; align-items: center; gap: 5px; height: 44px; padding: 0 12px; '
                f'border-radius: 22px; background: {G}; font-size: 14px; font-weight: 700">{ic("clock-plus", 18)}Poner hora</a></div>')

    body = f'''
{hoy_header('horas')}
{label('Sin hora', f'<span style="font-weight: 600">2 tareas</span>').replace('padding: 14px 20px 8px', 'padding: 2px 20px 6px')}
<div style="display: flex; flex-direction: column; gap: 6px; margin: 0 16px">
{loose('Llamar al banco', 'finanzas')}
{loose('Ordenar el escritorio', 'personal')}
</div>
<div style="position: relative; flex: none; height: {y(last) + 14}px; margin: 10px 16px 0; border-radius: 22px; background: {W}; box-shadow: {SH}; overflow: hidden">
{lines}{blocks}{now}
</div>
{capture()}
{nav('Hoy')}'''
    return page('Hoy · por horas', body)


def inbox():
    items = ''
    data = [('Cotizar pasajes para enero', 'none'), ('Pedir factura del hosting', 'finanzas'),
            ('Idea: cupones para negocios', 'tindivo'), ('Revisar contrato de alquiler', 'personal'),
            ('Responder a Víctor', 'trabajo')]
    for title, area in data:
        a = AREAS[area]

        def b(icon, text, href=None):
            st = (f'flex: 1; display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; '
                  f'border-radius: 14px; background: {G}; font-size: 14px; font-weight: 700')
            if href:
                return f'<a href="{href}.dc.html" style="{st}">{ic(icon, 18)}{text}</a>'
            return f'<button style="{st}">{ic(icon, 18)}{text}</button>'
        items += f'''<div style="display: flex; flex-direction: column; gap: 8px; padding: 10px 12px 12px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="display: flex; align-items: center; gap: 10px">
<button aria-label="Área: {a['name']}. Cambiar" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px; background: {a['tint']}; color: {a['text']}">{ic(a['icon'], 22)}</button>
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {a['text']}">{a['name']}</span>
</span>
</div>
<div style="display: flex; gap: 6px">{b('sun', 'Hoy')}{b('sunrise', 'Mañana')}{b('calendar-plus', 'Otro día', 'Cuando')}</div>
</div>
'''
    body = f'''
{header('Inbox', '5 por decidir')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{items}</div>
{capture()}
{nav('Inbox')}'''
    return page('Inbox', body)


def cuando():
    def day(top, num, on=False, icon=None):
        bg, fg, sc = (INK, W, W) if on else (G, INK, T2)
        mid = ic(icon, 22) if icon else f'<span style="font-size: 18px; line-height: 22px; font-weight: 800">{num}</span>'
        return (f'<button aria-pressed="{"true" if on else "false"}" style="display: flex; flex-direction: column; align-items: center; '
                f'justify-content: center; gap: 2px; height: 60px; border-radius: 16px; background: {bg}; color: {fg}">'
                f'<span style="font-size: 13px; line-height: 16px; font-weight: 700; color: {sc}">{top}</span>{mid}</button>')

    def opt(text, on=False):
        bg, fg = (INK, W) if on else (G, INK)
        return (f'<button aria-pressed="{"true" if on else "false"}" style="flex: 1; display: flex; align-items: center; '
                f'justify-content: center; height: 44px; border-radius: 14px; background: {bg}; color: {fg}; font-size: 14px; '
                f'font-weight: 700; white-space: nowrap">{text}</button>')

    def lab(text, hint=''):
        return (f'<div style="display: flex; align-items: baseline; gap: 8px; font-size: 14px; line-height: 20px; font-weight: 700">'
                f'{text}<span style="font-weight: 500; color: {T2}">{hint}</span></div>')
    body = f'''
{header('Inbox', '5 por decidir')}
<div style="margin: 0 16px; padding: 14px 16px; border-radius: 22px; background: {W}; font-size: 16px; line-height: 22px; font-weight: 700">Revisar contrato de alquiler</div>
<div style="position: absolute; inset: 0; background: rgba(17, 24, 39, 0.5)"></div>
<div style="position: absolute; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; gap: 14px; padding: 10px 20px 20px; border-radius: 28px 28px 0 0; background: {W}">
<span style="align-self: center; width: 40px; height: 4px; border-radius: 2px; background: {LINE}"></span>
<div style="display: flex; flex-direction: column; gap: 2px">
<h2 style="margin: 0; font-size: 22px; line-height: 28px; font-weight: 800; letter-spacing: -0.02em">¿Cuándo?</h2>
{sub('Revisar contrato de alquiler')}
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Día')}
<div style="display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 6px">
{day('Hoy', 23)}{day('Mañana', 24)}{day('Vie', 25)}{day('Sáb', 26, True)}{day('Dom', 27)}{day('Lun', 28)}{day('Mar', 29)}{day('Otra', 0, icon='calendar-plus')}
</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Hora', 'No es obligatoria')}
<div style="display: flex; gap: 6px">{opt('Sin hora')}{opt('9:00 am')}{opt('3:00 pm', True)}{opt('Otra hora')}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Dura', 'Para verla en la vista por horas')}
<div style="display: flex; gap: 6px">{opt('30 min')}{opt('1 hora', True)}{opt('2 horas')}</div>
</div>
{primary('Guardar para el sábado 26', href='Inbox', margin='4px 0 0')}
<button style="display: flex; align-items: center; justify-content: center; height: 44px; font-size: 15px; font-weight: 700; color: {T2}">Dejar sin fecha</button>
</div>'''
    return page('Cuándo · día y hora', body)


def dia():
    def chosen(n, title, area, time):
        a = AREAS[area]
        t = (f'<a href="Cuando.dc.html" style="display: inline-flex; align-items: center; gap: 4px; color: {INK}">{ic("clock", 14, 2.2)}{time}</a>'
             if time else f'<a href="Cuando.dc.html" style="display: inline-flex; align-items: center; gap: 4px; color: {INK}; text-decoration: underline">{ic("clock-plus", 14, 2.2)}Poner hora</a>')
        return (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 60px">'
                f'<span style="flex: none; display: grid; place-items: center; width: 30px; height: 30px; border-radius: 50%; '
                f'background: {INK}; color: {W}; font-size: 15px; font-weight: 800">{n}</span>'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="display: flex; align-items: center; gap: 6px; font-size: 13px; line-height: 20px; font-weight: 600">{t}'
                f'<span style="color: {T2}">·</span><span style="color: {a["text"]}">{a["name"]}</span></span></span>'
                f'<button style="flex: none; height: 44px; padding: 0 4px; font-size: 14px; font-weight: 700; color: {T2}; '
                f'text-decoration: underline">Quitar</button></div>')

    def cand(title, area, origin):
        a = AREAS[area]
        return (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 60px; padding: 0 8px 0 12px; border-radius: 20px; '
                f'background: {W}; box-shadow: {SH}">{tile(area)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{origin}</span></span>'
                f'<button style="flex: none; display: flex; align-items: center; height: 44px; padding: 0 16px; border-radius: 22px; '
                f'background: {G}; font-size: 14px; font-weight: 700">Elegir</button></div>')
    body = f'''
{back_header('Jueves 24', 'Mañana', 'Hoy-lista')}
<div style="display: flex; flex-direction: column; margin: 0 16px; padding: 14px 16px 12px; border-radius: 24px; background: {W}; box-shadow: {SH2}">
<div style="display: flex; align-items: center; justify-content: space-between; font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}"><span>Tu plan</span><span>2 de 3</span></div>
{chosen(1, 'Preparar la demo', 'trabajo', '9:00 am')}
{chosen(2, 'Comprar regalo de Juan', 'personal', None)}
<div style="display: flex; align-items: center; justify-content: center; min-height: 48px; border-radius: 14px; border: 2px dashed {LINE}; font-size: 14px; font-weight: 600; color: {T2}">Puedes elegir una más</div>
</div>
<a href="Habitos.dc.html" style="display: flex; align-items: center; gap: 8px; min-height: 48px; margin: 4px 16px 0; padding: 0 8px; font-size: 14px; font-weight: 600; color: {T2}">{ic('repeat', 18, 2.2)}<span style="flex: 1">4 hábitos se repiten solos este día</span>{ic('chevron-right', 18, 2.2)}</a>
{label('Pendientes e Inbox').replace('padding: 14px 20px 8px', 'padding: 4px 20px 8px')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cand('Llamar al banco', 'finanzas', 'Quedó de hoy')}
{cand('Ordenar el escritorio', 'personal', 'Quedó de hoy')}
{cand('Pedir factura del hosting', 'finanzas', 'Inbox')}
{cand('Cotizar pasajes para enero', 'none', 'Inbox')}
</div>
<div style="flex: none; margin-top: auto; padding: 12px 16px 16px">
{primary('Confirmar mi día', 'check', href='Racha', h=56)}
</div>'''
    return page('Planificar mañana', body)


def semana():
    def arrow(icon, lab):
        return (f'<button aria-label="{lab}" style="display: grid; place-items: center; width: 44px; height: 44px; border-radius: 50%; '
                f'background: {W}; box-shadow: {SH}">{ic(icon, 22, 2.2)}</button>')
    seg = ''.join(f'<span style="flex: {n}; background: {AREAS[k]["strong"]}"></span>'
                  for k, n in [('trabajo', 7), ('tindivo', 4), ('personal', 2), ('finanzas', 1)])
    leg = ''.join(f'<span style="display: flex; align-items: center; gap: 5px"><span style="width: 10px; height: 10px; border-radius: 3px; '
                  f'background: {AREAS[k]["strong"]}"></span>{AREAS[k]["name"]} {n}</span>'
                  for k, n in [('trabajo', 7), ('tindivo', 4), ('personal', 2), ('finanzas', 1)])

    def dots(areas):
        return ''.join(f'<span style="width: 10px; height: 10px; border-radius: 50%; background: {AREAS[k]["strong"]}"></span>' for k in areas)

    def line(text, area=None, time=None, star=False, muted=False):
        lead = (f'<span style="flex: none; color: {AREAS[area]["text"]}">{ic("star", 16, 2.2)}</span>' if star
                else f'<span style="flex: none; width: 10px; height: 10px; border-radius: 50%; background: {AREAS[area]["strong"]}"></span>' if area else '')
        tm = f'<span style="flex: none; font-size: 13px; font-weight: 600; color: {T2}">{time}</span>' if time else ''
        return (f'<span style="display: flex; align-items: center; gap: 8px; font-size: 14px; line-height: 22px; '
                f'font-weight: {600 if muted else 700}; color: {T2 if muted else INK}">{lead}'
                f'<span style="flex: 1; min-width: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis">{text}</span>{tm}</span>')

    def day(dow, num, content, today=False, href=None):
        ring = f'; box-shadow: inset 0 0 0 2px {INK}' if today else f'; box-shadow: {SH}'
        tag, attr = ('a', f' href="{href}.dc.html"') if href else ('div', '')
        badge = (f'<span style="font-size: 13px; line-height: 16px; font-weight: 800">Hoy</span>' if today
                 else f'<span style="font-size: 13px; line-height: 16px; font-weight: 700; color: {T2}">{dow}</span>')
        return (f'<{tag}{attr} style="display: flex; align-items: center; gap: 12px; min-height: 48px; padding: 8px 14px 8px 12px; '
                f'box-sizing: border-box; border-radius: 18px; background: {W}{ring}">'
                f'<span style="flex: none; width: 40px; display: flex; flex-direction: column; align-items: center">{badge}'
                f'<span style="font-size: 18px; line-height: 22px; font-weight: 800">{num}</span></span>'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">{content}</span></{tag}>\n')
    days = (day('Lun', 21, f'<span style="display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; color: {T2}"><span style="display: flex; gap: 3px">{dots(["trabajo"] * 3 + ["tindivo"] * 2 + ["personal"])}</span>6 hechas</span>')
            + day('Mar', 22, f'<span style="display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; color: {T2}"><span style="display: flex; gap: 3px">{dots(["trabajo"] * 3 + ["tindivo"] * 2 + ["personal"])}</span>6 hechas · 1 pendiente</span>')
            + day('Mié', 23, line('Probar el bot con datos reales', 'trabajo', '9:00 am') + line('Avanzar login de Tindivo', 'tindivo', '11:00 am')
                  + line('Llamar al banco', 'finanzas', 'Sin hora') + line('2 hechas · 2 más anotadas', muted=True), today=True, href='Hoy-lista')
            + day('Jue', 24, line('Preparar la demo', 'trabajo', '9:00 am') + line('Comprar regalo de Juan', 'personal', 'Sin hora')
                  + line('Sin confirmar todavía', muted=True), href='Dia')
            + day('Vie', 25, line('Entregar el bot', 'trabajo', 'Misión', star=True), href='Mision')
            + day('Sáb', 26, line('Cumpleaños de Juan', 'personal', 'Misión', star=True))
            + day('Dom', 27, line('Nada anotado', muted=True)))
    body = f'''
{header('Semana', '21 – 27 de diciembre', arrow('chevron-left', 'Semana anterior') + arrow('chevron-right', 'Semana siguiente'))}
<div style="display: flex; flex-direction: column; gap: 10px; margin: 0 16px; padding: 14px 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="font-size: 16px; line-height: 22px; font-weight: 800">14 tareas hechas</div>
<div style="display: flex; gap: 2px; height: 12px; border-radius: 6px; overflow: hidden">{seg}</div>
<div style="display: flex; flex-wrap: wrap; gap: 4px 12px; font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{leg}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 6px; margin: 10px 16px 0">
{days}</div>
<div style="flex: 1"></div>
{nav('Semana')}'''
    return page('Semana', body)


def racha():
    def who(ini, name, text, ok):
        mark = (f'<span style="display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; background: #15803D; '
                f'color: {W}">{ic("check", 18, 3)}</span>' if ok else
                f'<span style="display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; background: {AMB}; '
                f'color: {AMB_T}">{ic("clock", 18, 2.4)}</span>')
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 14px 0 12px; border-radius: 20px; '
                f'background: {W}; box-shadow: {SH}">{avatar(40, ini, None)}'
                f'<span style="flex: 1; display: flex; flex-direction: column"><span style="font-size: 16px; line-height: 22px; '
                f'font-weight: 700">{name}</span><span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{text}</span>'
                f'</span>{mark}</div>')

    def hist(d, text, last=False, reset=False):
        border = '' if last else f'; border-bottom: 1px solid {G}'
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 44px{border}; font-size: 14px; line-height: 20px">'
                f'<span style="flex: none; width: 64px; font-weight: 700">{d}</span>'
                f'<span style="flex: 1; font-weight: 600; color: {RED if reset else T2}">{text}</span></div>')
    body = f'''
{header('Racha', 'Tú y Julio')}
<div style="display: flex; flex-direction: column; align-items: center; margin: 0 16px; padding: 18px 20px 20px; border-radius: 28px; background: {AMB}; color: {AMB_T}">
<span style="display: flex; align-items: flex-end; gap: 8px">{ic('flame', 44, 2.2)}<span style="font-size: 76px; line-height: 72px; font-weight: 800; letter-spacing: -0.04em">6</span></span>
<span style="margin-top: 4px; font-size: 20px; line-height: 26px; font-weight: 800">días juntos</span>
<span style="margin-top: 6px; font-size: 14px; line-height: 20px; font-weight: 600; text-align: center">Sube cuando los dos confirman su mañana antes de las 11:59 pm.</span>
</div>
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{who('J', 'Tú', 'Pendiente · tienes hasta las 11:59 pm', False)}
{who('Ju', 'Julio', 'Confirmó a las 8:55 pm', True)}
</div>
{primary('Planificar mañana', 'sunrise', href='Dia', margin='12px 16px 0')}
{label('Últimos días')}
<div style="display: flex; flex-direction: column; margin: 0 16px; padding: 2px 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
{hist('Mar 22', 'Tú 9:42 pm · Julio 9:10 pm')}
{hist('Lun 21', 'Tú 10:05 pm · Julio 8:30 pm')}
{hist('Dom 20', 'Tú 9:15 pm · Julio 11:20 pm')}
{hist('Jue 17', 'Se reinició: faltó un plan', last=True, reset=True)}
</div>
<div style="flex: 1"></div>
{nav('Racha')}'''
    return page('Racha', body)


HABITS = [
    ('droplet', 'personal', 'Tomar agua al despertar', 'Todos los días · 7:00 am', True, 'ddd....'),
    ('coin', 'tindivo', 'Revisar números de Tindivo', 'Lun a vie · sin hora', True, 'dxd..--'),
    ('walk', 'personal', 'Caminar 20 minutos', 'Todos los días · 4:00 pm', False, 'ddt....'),
    ('book', 'personal', 'Leer 20 minutos', 'Todos los días · 9:30 pm', False, 'xdt....'),
]


def habitos():
    cards = ''
    for icon, area, name, freq, done, week in HABITS:
        a = AREAS[area]
        dots = ''
        for i, (letter, st) in enumerate(zip('LMMJVSD', week)):
            base = 'display: grid; place-items: center; width: 30px; height: 30px; border-radius: 50%; font-size: 13px; font-weight: 700; box-sizing: border-box'
            names = ['lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado', 'domingo']
            if st == 'd':
                dots += f'<span role="img" aria-label="{names[i]}: hecho" style="{base}; background: {a["strong"]}; color: {W}">{letter}</span>'
            elif st == 'x':
                dots += f'<span role="img" aria-label="{names[i]}: no se hizo" style="{base}; background: {LINE}; color: {T2}">{letter}</span>'
            elif st == 't':
                dots += f'<span role="img" aria-label="{names[i]}: hoy, pendiente" style="{base}; border: 2px solid {a["strong"]}; color: {INK}">{letter}</span>'
            elif st == '-':
                dots += f'<span role="img" aria-label="{names[i]}: no toca" style="{base}; color: {T2}">–</span>'
            else:
                dots += f'<span role="img" aria-label="{names[i]}: falta" style="{base}; border: 1.5px solid {LINE}; color: {T2}">{letter}</span>'
        if done:
            chk = (f'<button aria-label="Deshacer: {name}" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; '
                   f'border-radius: 50%; background: {a["strong"]}; color: {W}">{ic("check", 22, 3)}</button>')
        else:
            chk = (f'<button aria-label="Marcar hecho: {name}" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; '
                   f'border-radius: 50%; box-sizing: border-box; border: 2.5px solid {a["strong"]}; color: {a["text"]}">{ic("check", 22, 2.4)}</button>')
        cards += f'''<div style="display: flex; flex-direction: column; gap: 10px; padding: 12px 12px 12px 12px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="display: flex; align-items: center; gap: 10px">
<span style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px; background: {a['tint']}; color: {a['text']}">{ic(icon, 22)}</span>
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">{name}</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{freq}</span>
</span>
{chk}
</div>
<div style="display: flex; justify-content: space-between; padding: 0 2px">{dots}</div>
</div>
'''
    body = f'''
{header('Hábitos', 'Hoy: 2 de 4', pill_link('Habito-nuevo', 'plus', 'Nuevo', INK, W))}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cards}</div>
<div style="margin: 12px 24px 0; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">Aparecen solos en Hoy los días que tocan. No cuentan en tus 3 tareas del día ni en la racha con Julio.</div>
<div style="flex: 1"></div>
{nav('Hábitos')}'''
    return page('Hábitos', body)


def habito_nuevo():
    def lab(text, hint=''):
        return (f'<div style="display: flex; align-items: baseline; gap: 8px; padding: 0 4px; font-size: 14px; line-height: 20px; font-weight: 700">'
                f'{text}<span style="font-weight: 500; color: {T2}">{hint}</span></div>')
    days = ''.join(f'<button aria-pressed="true" aria-label="{n}" style="display: grid; place-items: center; width: 44px; height: 44px; '
                   f'border-radius: 50%; background: {INK}; color: {W}; font-size: 15px; font-weight: 700">{l}</button>'
                   for l, n in zip('LMMJVSD', ['lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado', 'domingo']))
    areas = ''.join(chip(AREAS[k]['name'], k == 'personal', AREAS[k]['icon']) for k in ['trabajo', 'tindivo', 'finanzas', 'personal'])
    body = f'''
{back_header('Nuevo hábito', 'Algo que quieres repetir', 'Habitos')}
<div style="display: flex; flex-direction: column; gap: 18px; margin: 8px 16px 0">
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('¿Qué quieres repetir?')}
<input type="text" value="Leer 20 minutos" aria-label="Nombre del hábito" style="height: 56px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 18px; outline: 0; background: {W}; font-size: 17px; font-weight: 700">
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Se repite')}
<div style="display: flex; flex-wrap: wrap; gap: 6px">{chip('Todos los días', True)}{chip('Lun a vie')}{chip('Elegir días')}</div>
<div style="display: flex; justify-content: space-between; padding: 4px 2px 0">{days}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Hora', 'No es obligatoria')}
<div style="display: flex; flex-wrap: wrap; gap: 6px">{chip('Sin hora')}{chip('9:30 pm', True, 'clock')}{chip('Otra hora')}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Área')}
<div style="display: flex; flex-wrap: wrap; gap: 6px">{areas}</div>
</div>
</div>
<div style="flex: none; margin-top: auto; display: flex; flex-direction: column; gap: 10px; padding: 12px 16px 16px">
<div style="padding: 0 8px; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}; text-align: center">Aparece en Hoy los días que toca. No cuenta en tus 3 tareas.</div>
{primary('Guardar hábito', 'check', href='Habitos', h=56)}
</div>'''
    return page('Nuevo hábito', body)


def mision():
    a = AREAS['trabajo']
    bar = ''.join(f'<span style="flex: 1; height: 10px; border-radius: 5px; background: {a["strong"] if i == 0 else LINE}"></span>' for i in range(3))
    body = f'''
{back_header('Entregar el bot', 'Misión · Trabajo', 'Semana', f'<span style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px; background: {a["tint"]}; color: {a["text"]}">{ic("star", 24, 2.2)}</span>')}
<div style="display: flex; flex-direction: column; gap: 12px; margin: 4px 16px 0; padding: 16px; border-radius: 24px; background: {W}; box-shadow: {SH2}">
<div style="display: flex; align-items: center; gap: 10px">
{ic('calendar', 22)}
<span style="flex: 1; font-size: 17px; line-height: 24px; font-weight: 800">Viernes 25 de diciembre</span>
<span style="display: flex; align-items: center; height: 30px; padding: 0 12px; border-radius: 15px; background: {AMB}; color: {AMB_T}; font-size: 14px; font-weight: 700">En 2 días</span>
</div>
<div style="display: flex; gap: 4px">{bar}</div>
<div style="font-size: 14px; line-height: 20px; font-weight: 600; color: {T2}">1 de 3 pasos hechos</div>
</div>
{label('Pasos')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{task('Definir las respuestas del bot', 'trabajo', 'Lun 21', done=True)}
{task('Probar el bot con datos reales', 'trabajo', 'Hoy · 9:00 am')}
{task('Preparar la demo', 'trabajo', 'Mañana · 9:00 am')}
</div>
<label style="display: flex; align-items: center; gap: 10px; height: 52px; margin: 8px 16px 0; padding: 0 16px 0 8px; border-radius: 26px; background: {W}; box-shadow: {SH}">
<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 50%; background: {INK}; color: {W}">{ic('plus', 20, 2.4)}</span>
<input type="text" placeholder="Agregar un paso" aria-label="Agregar un paso" style="flex: 1; min-width: 0; height: 100%; border: 0; outline: 0; background: transparent; font-size: 16px; font-weight: 500">
</label>
<div style="flex: none; margin-top: auto; padding: 12px 16px 16px">
<button style="display: flex; align-items: center; justify-content: center; gap: 8px; width: 100%; height: 56px; box-sizing: border-box; border: 2px solid {INK}; border-radius: 18px; background: {W}; font-size: 17px; font-weight: 700">{ic('star', 22, 2.2)}Marcar misión cumplida</button>
</div>'''
    return page('Misión', body)


def perfil():
    body = f'''
{back_header('Perfil', 'Tu cuenta y ajustes', 'Hoy-lista')}
<div style="display: flex; align-items: center; gap: 14px; margin: 4px 16px 0; padding: 16px; border-radius: 24px; background: {W}; box-shadow: {SH2}">
{avatar(56, 'J', None)}
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 19px; line-height: 26px; font-weight: 800">Jesús</span>
<span style="font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">jesus@ejemplo.com</span>
</span>
<button style="flex: none; display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 14px; border-radius: 22px; background: {G}; font-size: 14px; font-weight: 700">{ic('pencil', 18)}Editar</button>
</div>
{label('Organizar')}
{group(row('palette', 'Áreas', '4', 'Areas') + row('repeat', 'Hábitos', '4', 'Habitos') + row('users', 'Compañero de racha', 'Julio', 'Racha', last=True))}
{label('Mi día')}
{group(row('alarm', 'Alarma para planificar', '9:30 pm', 'Alarma') + row('sun', 'Mi día empieza', '8:00 am') + row('layout-list', 'Hoy se abre en', 'Lista', last=True))}
{label('App')}
{group(row('moon', 'Tema', 'Claro') + row('logout', 'Cerrar sesión', '', 'Entrar', color=RED, last=True))}
'''
    return page('Perfil y ajustes', body)


def areas():
    counts = {'trabajo': 7, 'tindivo': 4, 'finanzas': 1, 'personal': 2}
    rows = ''
    for i, k in enumerate(['trabajo', 'tindivo', 'finanzas', 'personal']):
        a = AREAS[k]
        on = k == 'tindivo'
        border = '' if i == 3 else f'; border-bottom: 1px solid {G}'
        rows += (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 6px 0 12px{border}">'
                 f'{tile(k, 40, 14, 22)}<span style="flex: 1; display: flex; flex-direction: column">'
                 f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{a["name"]}</span>'
                 f'<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{counts[k]} hecha{"s" if counts[k] != 1 else ""} esta semana</span></span>'
                 f'<button aria-label="Editar {a["name"]}" aria-pressed="{"true" if on else "false"}" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; '
                 f'border-radius: 50%; {"background: " + INK + "; color: " + W if on else "color: " + T2}">{ic("pencil", 20)}</button></div>')
    sw = ''
    for name, c in [('Azul', '#1D4ED8'), ('Naranja', '#C2410C'), ('Verde', '#15803D'), ('Morado', '#6D28D9'), ('Rosa', '#BE185D'), ('Turquesa', '#0F766E')]:
        on = c == '#C2410C'
        ring = f'; box-shadow: 0 0 0 3px {W}, 0 0 0 6px {INK}' if on else ''
        sw += (f'<button aria-label="{name}" aria-pressed="{"true" if on else "false"}" style="display: grid; place-items: center; width: 40px; height: 40px; '
               f'border-radius: 50%; background: {c}; color: {W}{ring}">{ic("check", 20, 3) if on else ""}</button>')
    icons = ''
    for name, i in [('Cohete', 'rocket'), ('Maletín', 'briefcase'), ('Moneda', 'coin'), ('Corazón', 'heart'), ('Casa', 'home'), ('Libro', 'book')]:
        on = i == 'rocket'
        st = f'background: #FFE4CC; color: #9A3412; box-shadow: inset 0 0 0 2.5px #C2410C' if on else f'background: {G}; color: {INK}'
        icons += (f'<button aria-label="{name}" aria-pressed="{"true" if on else "false"}" style="display: grid; place-items: center; width: 44px; height: 44px; '
                  f'border-radius: 14px; {st}">{ic(i, 22)}</button>')

    def lab(text):
        return f'<div style="font-size: 14px; line-height: 20px; font-weight: 700">{text}</div>'
    body = f'''
{back_header('Áreas', 'Las partes de tu vida', 'Perfil', pill_link('Areas', 'plus', 'Nueva', INK, W))}
{group(rows)}
<div style="display: flex; flex-direction: column; gap: 10px; margin: 12px 16px 0; padding: 16px; border-radius: 24px; background: {W}; box-shadow: {SH2}">
<div style="font-size: 17px; line-height: 24px; font-weight: 800">Editar Tindivo</div>
{lab('Nombre')}
<input type="text" value="Tindivo" aria-label="Nombre del área" style="height: 52px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 16px; outline: 0; background: {W}; font-size: 16px; font-weight: 700">
{lab('Color')}
<div style="display: flex; justify-content: space-between; padding: 4px 6px">{sw}</div>
{lab('Ícono')}
<div style="display: flex; justify-content: space-between">{icons}</div>
{primary('Guardar', 'check', h=52, margin='6px 0 0')}
<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; font-size: 15px; font-weight: 700; color: {RED}">{ic('trash', 18)}Eliminar área</button>
</div>
<div style="margin: 10px 24px 0; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">Si eliminas un área, sus tareas pasan a Sin área.</div>
'''
    return page('Áreas', body)


def alarma():
    body = f'''
<div style="flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px; padding: 0 28px; text-align: center">
<span style="display: grid; place-items: center; width: 76px; height: 76px; border-radius: 26px; background: {W}; color: {AMB_T}">{ic('alarm', 40, 2.2)}</span>
<div style="margin-top: 10px; font-size: 68px; line-height: 72px; font-weight: 800; letter-spacing: -0.04em">9:30 pm</div>
{h1('Hora de planificar mañana', 26, 32)}
<div style="font-size: 16px; line-height: 24px; font-weight: 600">Julio ya confirmó su día. Faltas tú.</div>
<div style="display: flex; align-items: center; gap: 8px; margin-top: 14px; height: 44px; padding: 0 18px; border-radius: 22px; background: {W}; font-size: 15px; font-weight: 700">{ic('flame', 20, 2.2)}Llevan 6 días juntos</div>
</div>
<div style="flex: none; display: flex; flex-direction: column; gap: 6px; padding: 0 16px 20px">
{primary('Planificar ahora', 'sunrise', href='Dia', h=58)}
<button style="display: flex; align-items: center; justify-content: center; height: 52px; font-size: 16px; font-weight: 700">Recordarme en 30 minutos</button>
</div>'''
    return page('Alarma para planificar', body, AMB, AMB_T)


def entrar():
    body = f'''
<div style="flex: 1; display: flex; flex-direction: column; justify-content: center; gap: 28px; padding: 0 24px">
<div style="display: flex; flex-direction: column; gap: 14px">
<span style="display: grid; place-items: center; width: 64px; height: 64px; border-radius: 22px; background: {INK}; color: {W}">{ic('check', 36, 3)}</span>
{h1('Isiteki', 40, 44)}
<div style="font-size: 18px; line-height: 26px; font-weight: 600; color: {T2}">Empieza por lo primero.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 10px">
<label for="correo" style="padding: 0 4px; font-size: 14px; line-height: 20px; font-weight: 700">Tu correo</label>
<input id="correo" type="email" placeholder="nombre@correo.com" style="height: 56px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 18px; outline: 0; background: {W}; font-size: 17px; font-weight: 600">
{primary('Enviarme un código', 'mail', href='Hoy-lista', h=56, margin='4px 0 0')}
<div style="padding: 0 4px; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">Te llega un código de 6 números. No hay contraseña.</div>
</div>
</div>'''
    return page('Entrar', body)


SCREENS = [
    # (archivo, título en el lienzo, función, fila, columna)
    ('Hoy-lista', 'Hoy · lista', hoy_lista, 0, 0),
    ('Hoy-horas', 'Hoy · por horas', hoy_horas, 0, 1),
    ('Inbox', 'Inbox', inbox, 0, 2),
    ('Cuando', 'Cuándo · día y hora', cuando, 0, 3),
    ('Dia', 'Planificar mañana', dia, 0, 4),
    ('Semana', 'Semana', semana, 1, 0),
    ('Racha', 'Racha', racha, 1, 1),
    ('Habitos', 'Hábitos', habitos, 1, 2),
    ('Habito-nuevo', 'Nuevo hábito', habito_nuevo, 1, 3),
    ('Mision', 'Misión', mision, 1, 4),
    ('Perfil', 'Perfil y ajustes', perfil, 2, 0),
    ('Areas', 'Áreas', areas, 2, 1),
    ('Alarma', 'Alarma para planificar', alarma, 2, 2),
    ('Entrar', 'Entrar', entrar, 2, 3),
]
Y0 = 1400


def boards():
    out = {}
    for f, title, _, r, c in SCREENS:
        out[f + '.dc.html'] = {'x': c * 470, 'y': Y0 + r * 964, 'w': 390, 'h': 844, 'title': title, 'radius': 32,
                               'is_interactive': True}
    return out


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(CHECK, exist_ok=True)
    for f, title, fn, r, c in SCREENS:
        html = fn()
        open(os.path.join(OUT, f + '.dc.html'), 'w', encoding='utf-8').write(html)
        plain = html.replace('<script src="./support.js"></script>', '')
        plain = re.sub(r'</?x-dc>|</?helmet>', '', plain)
        plain = re.sub(r'<script type="text/x-dc".*?</script>', '', plain, flags=re.S)
        plain = plain.replace('.dc.html"', '.html"')
        open(os.path.join(CHECK, f + '.html'), 'w', encoding='utf-8').write(plain)
        print(f, len(html))
    json.dump(boards(), open(os.path.join(HERE, 'boards.json'), 'w'), ensure_ascii=False)
