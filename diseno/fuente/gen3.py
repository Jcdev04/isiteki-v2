#!/usr/bin/env python3
"""Rondas tercera y cuarta: simplifica las pantallas con la segunda revisión de Codex y corrige con la tercera (pantalla por pantalla)."""
import json, os, re
import gen, gen2
from gen import *  # noqa: F401,F403

# El hábito de Tindivo usaba la moneda, que es el ícono de Finanzas.
for i, h in enumerate(gen.HABITS):
    if h[0] == 'coin':
        gen.HABITS[i] = ('rocket',) + tuple(h[1:])

for i, h in enumerate(gen.HABITS):
    if h[2] == 'Leer 20 minutos':
        gen.HABITS[i] = h[:3] + ('Todos los días · 8:00 pm',) + tuple(h[4:])

SEC = f'font-size: 13px; line-height: 18px; font-weight: 500; color: {T2}'


def flab(text, right=''):
    return (f'<div style="display: flex; align-items: baseline; justify-content: space-between; gap: 8px; font-size: 14px; '
            f'line-height: 20px; font-weight: 700"><span>{text}</span>{right}</div>')


def meta(area, time=None, extra=''):
    ar = AREAS[area]
    t = time if time else 'Sin hora'
    return (f'<span style="{SEC}">{extra}{t} · <span style="color: {ar["text"]}; font-weight: 600">{ar["name"]}</span></span>')


def trow(title, area, time=None, done=False, right=None, h=60):
    """Fila de tarea sin tarjeta propia: va dentro de una tarjeta compartida."""
    deco = f'; text-decoration: line-through; color: {T2}' if done else ''
    return (f'<div style="display: flex; align-items: center; gap: 6px; min-height: {h}px; padding: 0 12px 0 6px">'
            f'{box(area, done, ("Deshacer: " if done else "Marcar hecha: ") + title)}'
            f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
            f'<span style="font-size: 16px; line-height: 22px; font-weight: 700{deco}">{title}</span>{meta(area, time)}</div>'
            f'{tile(area) if right is None else right}</div>')


def card(rows, margin='0 16px'):
    sep = f'<div style="height: 1px; margin: 0 14px; background: {G}"></div>'
    return (f'<div style="display: flex; flex-direction: column; margin: {margin}; border-radius: 22px; background: {W}; '
            f'box-shadow: {SH}">{sep.join(rows)}</div>')


def line_link(href, icon, html, color=T2, icolor=None):
    return (f'<a href="{href}.dc.html" style="display: flex; align-items: center; gap: 10px; min-height: 44px; margin: 0 16px; '
            f'padding: 0 12px 0 16px; font-size: 14px; line-height: 20px; font-weight: 500; color: {color}">'
            f'<span style="flex: none; display: flex; color: {icolor or color}">{ic(icon, 20, 2.2)}</span>'
            f'<span style="flex: 1">{html}</span>{ic("chevron-right", 18, 2.2)}</a>')


def mission_line():
    return line_link('Mision', 'star', f'<span style="font-weight: 700; color: {INK}">Entregar el bot</span> · viernes · en 2 días',
                     icolor=AREAS['trabajo']['text'])


def tomorrow_line():
    return line_link('Dia', 'sunrise', f'<span style="font-weight: 700; color: {INK}">Planificar mañana</span>', icolor=INK)


def tomorrow_card(text='Julio ya confirmó. Tienes hasta las 11:59 pm'):
    return (f'<a href="Dia.dc.html" style="display: flex; align-items: center; gap: 12px; min-height: 60px; margin: 0 16px; '
            f'padding: 0 14px 0 16px; border-radius: 22px; background: {AMB}; color: {AMB_T}">'
            f'<span style="flex: none; display: flex">{ic("sunrise", 24)}</span>'
            f'<span style="flex: 1; display: flex; flex-direction: column">'
            f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">Planificar mañana</span>'
            f'<span style="font-size: 13px; line-height: 18px; font-weight: 500">{text}</span></span>'
            f'{ic("chevron-right", 20, 2.2)}</a>')


def habits_row():
    items = ''
    for icon, area, done, name in [('droplet', 'personal', True, 'Tomar agua'), ('rocket', 'tindivo', True, 'Números de Tindivo'),
                                   ('walk', 'personal', False, 'Caminar'), ('book', 'personal', False, 'Leer')]:
        ar = AREAS[area]
        if done:
            st = f'background: {ar["tint"]}; color: {ar["text"]}'
            badge = (f'<span style="position: absolute; right: -3px; bottom: -3px; display: grid; place-items: center; width: 18px; '
                     f'height: 18px; border-radius: 50%; background: {ar["strong"]}; color: {W}; box-shadow: 0 0 0 2px {W}">'
                     f'{ic("check", 12, 3.4)}</span>')
        else:
            st = f'background: {W}; color: {ar["text"]}; box-sizing: border-box; border: 2px solid {ar["strong"]}'
            badge = ''
        items += (f'<button aria-label="{"Deshacer" if done else "Marcar hecho"}: {name}" aria-pressed="{"true" if done else "false"}" '
                  f'style="flex: none; display: grid; place-items: center; width: 48px; height: 48px">'
                  f'<span style="position: relative; display: grid; place-items: center; width: 38px; height: 38px; border-radius: 50%; {st}">'
                  f'{ic(icon, 18)}{badge}</span></button>')
    return (f'<div style="display: flex; align-items: center; gap: 0; min-height: 56px; margin: 0 16px; padding: 0 6px 0 16px; '
            f'border-radius: 22px; background: {W}; box-shadow: {SH}">'
            f'<a href="Habitos.dc.html" style="flex: 1; display: flex; flex-direction: column; justify-content: center; min-height: 48px">'
            f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">Hábitos</span>'
            f'<span style="{SEC}">2 de 4 hoy</span></a>{items}</div>')


def first_card():
    a = AREAS['trabajo']
    return f'''
<div style="margin: 0 16px; padding: 18px 20px 20px; border-radius: 28px; background: {W}; box-shadow: {SH2}; display: flex; flex-direction: column; gap: 12px">
<div style="display: flex; align-items: center; gap: 12px">
{tile('trabajo', 44, 14, 22)}
<div style="flex: 1; display: flex; flex-direction: column">
<span style="font-size: 15px; line-height: 20px; font-weight: 700; color: {a['text']}; white-space: nowrap">Lo primero</span>
<span style="font-size: 14px; line-height: 18px; font-weight: 500; color: {T2}">Trabajo</span>
</div>
<span style="flex: none; font-size: 14px; line-height: 20px; font-weight: 600; color: {T2}; white-space: nowrap">9:00 – 10:30 am</span>
</div>
<div style="font-size: 25px; line-height: 30px; font-weight: 800; letter-spacing: -0.02em; text-wrap: balance">Probar el bot con datos reales</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 8px; height: 52px; border-radius: 18px; background: {a['strong']}; color: {W}; font-size: 17px; font-weight: 700">{ic('check', 22, 2.4)}Hecha</button>
</div>'''


def plain_row(title, area, time=None):
    """Fila que solo informa: sin casilla, para que no parezca que se elige o se completa aquí."""
    return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 12px 0 16px">'
            f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
            f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>{meta(area, time)}</div>{tile(area)}</div>')


def more_btn(text):
    return (f'<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; margin: 0 16px; '
            f'font-size: 14px; font-weight: 600; color: {T2}">{text}{ic("chevron-down", 18, 2.2)}</button>')


def gap(n):
    return f'<div style="height: {n}px; flex: none"></div>'


def hoy_lista(banner=''):
    body = f'''
{hoy_header('lista')}
{banner}{first_card()}
{gap(10)}
{card([trow('Avanzar login de Tindivo', 'tindivo', '11:00 am'), trow('Llamar al banco', 'finanzas')])}
{more_btn('2 más anotadas para hoy')}
{habits_row()}
{gap(6)}
{mission_line()}
{tomorrow_line()}
{capture()}
{nav('Hoy')}'''
    return page('Hoy · lista', body)


def sin_conexion():
    banner = (f'<div role="status" style="flex: none; display: flex; align-items: center; gap: 8px; min-height: 36px; margin: 0 16px 8px; '
              f'padding: 0 14px; border-radius: 12px; background: {INK}; color: {W}; font-size: 14px; line-height: 18px; font-weight: 600">'
              f'{ic("wifi-off", 18, 2.2)}<span>Sin conexión. Puedes seguir anotando.</span></div>\n')
    html = hoy_lista(banner).replace('<title>Hoy · lista</title>', '<title>Hoy · sin conexión</title>')
    a = AREAS['trabajo']
    old = f"height: 52px; border-radius: 18px; background: {a['strong']}; color: {W}; font-size: 17px; font-weight: 700"
    assert html.count(old) == 1
    html = html.replace(old, f"height: 52px; border-radius: 18px; background: {LINE}; color: {T2}; font-size: 17px; font-weight: 700")
    html = html.replace('<button style="display: flex; align-items: center; justify-content: center; gap: 8px; height: 52px; border-radius: 18px; background: ' + LINE,
                        '<button aria-disabled="true" style="display: flex; align-items: center; justify-content: center; gap: 8px; height: 52px; border-radius: 18px; background: ' + LINE)
    html, n = re.subn(r'(<button aria-label="Marcar hecha: [^"]*" style=")', r'\1opacity: 0.35; ', html)
    assert n == 2, n
    html, n = re.subn(r'(<button aria-label="Marcar hecho: [^"]*" aria-pressed="false" style=")', r'\1opacity: 0.35; ', html)
    assert n == 2, n
    return html


def hoy_horas(busy=False, extra='', title='Hoy · por horas'):
    """Hoy por horas. busy=True dibuja un día cargado: tareas una tras otra, nunca dos a la vez.
    La tarea más corta dura 30 minutos, así que ningún bloque queda más bajo que una línea de texto."""
    H = 102
    first, last = 7, 23
    a = AREAS['trabajo']

    def y(t):
        return round((t - first) * H) + 14

    lines = ''
    for hr in range(first, last + 1):
        lab = f'{hr if hr <= 12 else hr - 12} {"am" if hr < 12 else "pm"}'
        lines += (f'<div style="position: absolute; left: 0; right: 12px; top: {y(hr) - 9}px; display: flex; align-items: center; '
                  f'gap: 8px"><span style="flex: none; width: 46px; text-align: right; {SEC}">{lab}</span>'
                  f'<span style="flex: 1; height: 1px; background: {LINE}"></span></div>\n')

    def hhmm(t):
        h, m = int(t), round((t - int(t)) * 60)
        return f'{h if h <= 12 else h - 12}:{m:02d}'

    def block(t0, t1, title, area, note='', done=False, icon=None, href=None, n=None):
        """Un bloque. Media hora mide 48 de alto. El corto dice su hora delante; las elegidas llevan su número."""
        ar = AREAS[area]
        hgt = y(t1) - y(t0) - 3
        tall = hgt >= 80
        deco = '; text-decoration: line-through' if done else ''
        wrap = 'white-space: nowrap; overflow: hidden; text-overflow: ellipsis'
        pre = ''
        if done:
            pre = f'<span style="flex: none; display: flex; color: {T2}">{ic("check", 14, 3)}</span>'
        elif n:
            pre = (f'<span aria-hidden="true" style="flex: none; display: grid; place-items: center; width: 20px; height: 20px; border-radius: 50%; '
                   f'background: {ar["strong"]}; color: {W}; font-size: 12px; line-height: 12px; font-weight: 800">{n}</span>')
        elif icon:
            pre = f'<span style="flex: none; display: flex; color: {ar["text"]}">{ic(icon, 16, 2.4)}</span>'
        tcol = T2 if done else INK
        if tall:
            inner = (f'<span style="display: flex; align-items: center; gap: 7px; max-width: 100%">{pre}'
                     f'<span style="min-width: 0; font-size: 15px; line-height: 20px; font-weight: 700; color: {tcol}{deco}; display: -webkit-box; '
                     f'-webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; text-align: left">{title}</span></span>'
                     f'<span style="font-size: 13px; line-height: 18px; font-weight: 500; color: {ar["text"]}; {wrap}; max-width: 100%">{note}</span>')
            lay = 'flex-direction: column; justify-content: center; align-items: flex-start; gap: 2px'
        else:
            hcol = T2 if done else ar['text']
            inner = (f'{pre}<span style="flex: none; font-size: 13px; line-height: 20px; font-weight: 600; color: {hcol}">{hhmm(t0)}</span>'
                     f'<span style="flex: 1; min-width: 0; font-size: 15px; line-height: 20px; font-weight: 700; color: {tcol}{deco}; {wrap}; text-align: left">{title}</span>')
            lay = 'align-items: center; gap: 7px'
        style = (f'position: absolute; left: 62px; right: 12px; top: {y(t0) + 1}px; height: {hgt}px; box-sizing: border-box; padding: 0 12px; '
                 f'border-radius: 12px; background: {G if done else ar["tint"]}; display: flex; {lay}; overflow: hidden')
        what = ('Hábito: ' if icon else '') + (f'Elegida {n}: ' if n else '') + title + (', hecha' if done else '')
        if href:
            return f'<a href="{href}.dc.html" aria-label="{what}. Abrir" style="{style}">{inner}</a>\n'
        return f'<button aria-label="{what}. Abrir" style="{style}">{inner}</button>\n'

    def habit(t0, title, area, done=False, dur=0.5):
        """Un hábito con hora es una tarea que se repite: mismo bloque, con el ícono de repetir."""
        return block(t0, t0 + dur, title, area, done=done, icon='repeat', href=None if done else 'Habito-hoy')

    if busy:
        blocks = (habit(7, 'Tomar agua al despertar', 'personal', True)
                  + block(8, 8.5, 'Responder correos', 'trabajo', done=True)
                  + block(8.5, 9, 'Pagar el internet', 'finanzas', done=True)
                  + block(9, 10.5, 'Probar el bot con datos reales', 'trabajo', '9:00 – 10:30 am', n=1)
                  + block(10.5, 11, 'Llamar a Víctor', 'trabajo')
                  + block(11, 12, 'Avanzar login de Tindivo', 'tindivo', '11:00 am – 12:00 pm', n=2)
                  + block(12, 12.5, 'Llamar al banco', 'finanzas', n=3)
                  + block(13, 13.5, 'Enviar cotización', 'trabajo')
                  + block(13.5, 14, 'Pagar la luz', 'finanzas')
                  + block(15, 15.5, 'Revisar métricas de la semana', 'trabajo')
                  + habit(16, 'Caminar 20 minutos', 'personal')
                  + habit(20, 'Leer 20 minutos', 'personal'))
    else:
        blocks = (habit(7, 'Tomar agua al despertar', 'personal', True)
                  + block(8, 8.5, 'Responder correos', 'trabajo', done=True)
                  + block(8.5, 9, 'Pagar el internet', 'finanzas', done=True)
                  + block(9, 10.5, 'Probar el bot con datos reales', 'trabajo', '9:00 – 10:30 am', n=1)
                  + block(11, 12, 'Avanzar login de Tindivo', 'tindivo', '11:00 am – 12:00 pm', n=2)
                  + block(15, 15.5, 'Revisar métricas de la semana', 'trabajo')
                  + habit(16, 'Caminar 20 minutos', 'personal')
                  + habit(20, 'Leer 20 minutos', 'personal'))
    now = (f'<div role="img" aria-label="Ahora: 10:15 am" style="position: absolute; left: 46px; top: {y(10.25) - 5}px; '
           f'display: flex; align-items: center; pointer-events: none"><span style="flex: none; width: 10px; height: 10px; border-radius: 50%; '
           f'background: {RED}"></span><span style="flex: none; width: 8px; height: 2px; background: {RED}"></span></div>')

    def loose(title, area, kind):
        ar = AREAS[area]
        btn = (f'<a href="Cuando-hora.dc.html" aria-label="Poner hora: {title}" style="flex: none; display: grid; place-items: center; '
               f'width: 44px; height: 44px; border-radius: 50%; background: {G}">{ic("clock-plus", 20)}</a>')
        return (f'<div style="display: flex; align-items: center; gap: 6px; min-height: 52px; padding: 0 6px 0 6px">'
                f'{box(area, False, "Marcar hecha: " + title)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="{SEC}">{kind} · <span style="color: {ar["text"]}; font-weight: 600">{ar["name"]}</span></span></span>{btn}</div>')

    if busy:
        nohour = (f'<button aria-expanded="false" style="flex: none; display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 20px; '
                  f'font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}">Sin hora · 1{ic("chevron-right", 18, 2.2)}</button>')
        top_gap = 0
    else:
        nohour = (f'<button aria-expanded="true" style="flex: none; display: flex; align-items: center; gap: 6px; height: 40px; padding: 0 20px; '
                  f'font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}">Sin hora · 2{ic("chevron-down", 18, 2.2)}</button>\n'
                  f'<div style="flex: none">{card([loose("Llamar al banco", "finanzas", "Elegida"), loose("Ordenar el escritorio", "personal", "Anotada")])}</div>')
        top_gap = 10
    shift = y(9) - 16
    body = f"""
{hoy_header('horas')}
<div style="flex: none; display: flex; align-items: center; gap: 10px; min-height: 60px; margin: 0 16px; padding: 8px 8px 8px 10px; box-sizing: border-box; border-radius: 20px; background: {W}; box-shadow: {SH2}">
{tile('trabajo', 40, 14, 22)}
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 13px; line-height: 18px; font-weight: 700; color: {a['text']}">Lo primero · 9:00 am</span>
<span style="font-size: 15px; line-height: 19px; font-weight: 800">Probar el bot con datos reales</span>
</span>
<button style="flex: none; display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 14px; border-radius: 22px; background: {a['strong']}; color: {W}; font-size: 14px; font-weight: 700">{ic('check', 18, 2.6)}Hecha</button>
</div>
{nohour}
<div style="flex: 1; min-height: 0; margin: {top_gap}px 16px 0; border-radius: 22px; background: {W}; box-shadow: {SH}; overflow: hidden">
<div style="position: relative; height: {y(last) + 16}px; margin-top: -{shift}px">
{lines}{blocks}{now}
</div>
</div>
<div style="flex: none; display: flex; padding-top: 10px">{capture().replace('margin: auto 16px 10px', 'flex: 1; margin: 0 16px 10px')}</div>
{nav('Hoy')}{extra}"""
    return page(title, body)


def habito_hoy():
    """Tocar un hábito en la vista por horas: se acomoda solo por hoy, como una tarea."""
    def item(icon, text, color=INK, href='Hoy-horas-llena'):
        return (f'<a href="{href}.dc.html" style="display: flex; align-items: center; gap: 14px; min-height: 56px; padding: 0 6px; '
                f'font-size: 16px; line-height: 22px; font-weight: 700; color: {color}">'
                f'<span style="flex: none; display: flex">{ic(icon, 22)}</span><span style="flex: 1">{text}</span></a>')
    sep = f'<div style="height: 1px; background: {G}"></div>'
    inner = f"""
<div style="display: flex; flex-direction: column; gap: 2px">
<h2 style="margin: 0; font-size: 20px; line-height: 26px; font-weight: 800; letter-spacing: -0.02em">Caminar 20 minutos</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 500; color: {T2}">Hábito · hoy de 4:00 a 4:30 pm</div></div>
<div style="display: flex; flex-direction: column">
{item('check', 'Hecho')}{sep}
{item('clock', 'Cambiar hora solo hoy', href='Habito-hora')}{sep}
{item('x', 'Hoy no')}{sep}
{item('pencil', 'Editar el hábito', href='Habito-editar')}
</div>"""
    return hoy_horas(True, sheet_over(inner), 'Hábito de hoy')


def hoy_listo():
    body = f"""
{hoy_header('lista')}
<div style="display: flex; flex-direction: column; align-items: center; gap: 6px; margin: 0 16px; padding: 26px 20px; border-radius: 28px; background: #D3F5DE; color: #14532D; text-align: center">
<span style="display: grid; place-items: center; width: 60px; height: 60px; border-radius: 50%; background: #15803D; color: {W}">{ic('check', 34, 3)}</span>
<h2 style="margin: 6px 0 0; font-size: 26px; line-height: 32px; font-weight: 800; letter-spacing: -0.02em">Listo por hoy</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 500">Terminaste lo que elegiste. Lo demás puede esperar.</div>
</div>
{more_btn('Ver 5 hechas y 2 anotadas')}
{habits_row()}
{gap(6)}
{mission_line()}
{gap(6)}
{tomorrow_card()}
{capture()}
{nav('Hoy')}"""
    return page('Hoy · listo por hoy', body)


def hoy_sin_plan():
    head = hoy_header('lista').replace('Racha: 6 días juntos', 'Racha: 0 días juntos').replace('6</a>', '0</a>')
    body = f"""
{head}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px; padding: 22px 20px 20px; border-radius: 28px; background: {W}; box-shadow: {SH2}">
<h2 style="margin: 0; font-size: 25px; line-height: 30px; font-weight: 800; letter-spacing: -0.02em">Elige por dónde empezar</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 500; color: {T2}">Tienes 2 tareas anotadas para hoy. Confirma con cuál empiezas.</div>
{primary('Planificar hoy', None, href='Dia-hoy', h=54, margin='8px 0 0')}
</div>
{label('Anotadas para hoy')}
{card([plain_row('Revisar métricas de la semana', 'trabajo', '3:00 pm'), plain_row('Ordenar el escritorio', 'personal')])}
{gap(12)}
{habits_row()}
{gap(6)}
{mission_line()}
{tomorrow_line()}
{capture()}
{nav('Hoy')}"""
    return page('Hoy · sin plan', body)


def inbox(extra='', title='Inbox'):
    def b(text, href=None):
        stl = (f'flex: 1; display: flex; align-items: center; justify-content: center; height: 44px; border-radius: 14px; '
               f'background: {G}; font-size: 14px; font-weight: 600')
        return f'<a href="{href}.dc.html" style="{stl}">{text}</a>' if href else f'<button style="{stl}">{text}</button>'
    cards = ''
    for title, area in [('Cotizar pasajes para enero', 'none'), ('Pedir factura del hosting', 'finanzas'),
                        ('Revisar contrato de alquiler', 'personal'), ('Responder a Víctor', 'trabajo')]:
        ar = AREAS[area]
        hoy = b('Hoy', 'Cual-sale') if area == 'trabajo' else b('Hoy')
        cards += f"""<div style="display: flex; flex-direction: column; gap: 6px; padding: 8px 10px 10px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="display: flex; align-items: center; gap: 10px">
<button aria-label="Área: {ar['name']}. Cambiar" style="flex: none; display: grid; place-items: center; width: 40px; height: 40px; border-radius: 13px; background: {ar['tint']}; color: {ar['text']}">{ic(ar['icon'], 20)}</button>
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {ar['text']}">{ar['name']}</span>
</span>
<a href="Inbox-menu.dc.html" aria-label="Más: cambiar texto, cambiar área, para después o eliminar" style="flex: none; display: grid; place-items: center; width: 48px; height: 48px; color: {T2}">{ic('dots', 22, 2.4)}</a>
</div>
<div style="display: flex; gap: 6px">{hoy}{b('Mañana')}{b('Otro día', 'Cuando')}</div>
</div>
"""
    body = f"""
{header('Inbox', '4 por decidir')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cards}</div>
{gap(6)}
{line_link('Para-despues', 'calendar-time', f'<span style="font-weight: 700; color: {INK}">Para después</span> · 3 sin fecha', icolor=INK)}
{capture()}
{nav('Inbox')}{extra}"""
    return page(title, body)


def sheet(inner, back_title='Inbox', back_sub='4 por decidir'):
    return f'''
{header(back_title, back_sub)}
<div style="position: absolute; inset: 0; background: rgba(17, 24, 39, 0.5)"></div>
<div style="position: absolute; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; gap: 16px; padding: 10px 20px 16px; border-radius: 28px 28px 0 0; background: {W}">
<span style="align-self: center; width: 40px; height: 4px; border-radius: 2px; background: {LINE}"></span>
{inner}
</div>'''


def sheet_title(title, sub_html):
    return (f'<div style="display: flex; flex-direction: column; gap: 2px">'
            f'<h2 style="margin: 0; font-size: 22px; line-height: 28px; font-weight: 800; letter-spacing: -0.02em">{title}</h2>'
            f'<div style="font-size: 15px; line-height: 22px; font-weight: 500; color: {T2}">{sub_html}</div></div>')


def pick(text, on=False, h=48, flex='1'):
    bg, fg = (INK, W) if on else (G, INK)
    return (f'<button aria-pressed="{"true" if on else "false"}" style="flex: {flex}; display: flex; align-items: center; justify-content: center; '
            f'height: {h}px; padding: 0 12px; border-radius: 14px; background: {bg}; color: {fg}; font-size: 14px; font-weight: 700; '
            f'white-space: nowrap">{text}</button>')


def text_btn(text, href, color=T2):
    return (f'<a href="{href}.dc.html" style="display: flex; align-items: center; justify-content: center; height: 44px; '
            f'font-size: 15px; font-weight: 600; color: {color}">{text}</a>')


def cuando():
    days = ''
    for top, num, on in [('Hoy', '23', False), ('Mañana', '24', False), ('Vie', '25', False), ('Sáb', '26', True),
                         ('Dom', '27', False), ('Lun', '28', False), ('Mar', '29', False)]:
        bg, fg = (INK, W) if on else (G, INK)
        days += (f'<button aria-pressed="{"true" if on else "false"}" style="display: flex; flex-direction: column; align-items: center; justify-content: center; '
                 f'height: 60px; border-radius: 16px; background: {bg}; color: {fg}"><span style="font-size: 13px; line-height: 16px; font-weight: 600">{top}</span>'
                 f'<span style="font-size: 19px; line-height: 24px; font-weight: 800">{num}</span></button>')
    days += (f'<button style="display: flex; flex-direction: column; align-items: center; justify-content: center; height: 60px; border-radius: 16px; '
             f'background: {G}"><span style="font-size: 13px; line-height: 16px; font-weight: 600">Otra</span>'
             f'<span style="font-size: 13px; line-height: 18px; font-weight: 700">fecha</span></button>')
    inner = f'''
{sheet_title('¿Cuándo?', 'Revisar contrato de alquiler')}
<div style="display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 6px">{days}</div>
<a href="Cuando-hora.dc.html" style="display: flex; align-items: center; gap: 8px; height: 48px; padding: 0 14px; border-radius: 14px; background: {G}; font-size: 15px; font-weight: 700">{ic('clock-plus', 20)}<span style="flex: 1">Poner hora</span><span style="font-size: 14px; font-weight: 500; color: {T2}">Opcional</span></a>
<div style="display: flex; flex-direction: column; gap: 2px">
{primary('Guardar para el sábado 26', None, href='Inbox', h=56)}
{text_btn('Para después, sin fecha', 'Para-despues')}
</div>'''
    return page('Cuándo', sheet(inner))


def cuando_hora():
    switch = (f'<button role="switch" aria-checked="false" aria-label="Sonar una alarma a esa hora" style="flex: none; display: flex; align-items: center; '
              f'width: 52px; height: 30px; box-sizing: border-box; padding: 3px; border-radius: 15px; background: #8A94A6">'
              f'<span style="width: 24px; height: 24px; border-radius: 50%; background: {W}"></span></button>')
    inner = f'''
{sheet_title('¿Cuándo?', 'Revisar contrato de alquiler')}
<a href="Cuando.dc.html" style="display: flex; align-items: center; gap: 8px; height: 48px; padding: 0 14px; border-radius: 14px; background: {G}; font-size: 15px; font-weight: 700">{ic('calendar', 20)}<span style="flex: 1">Sábado 26</span><span style="font-size: 14px; font-weight: 600; color: {T2}">Cambiar</span></a>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Hora', f'<a href="Cuando.dc.html" style="font-size: 14px; font-weight: 600; color: {T2}">Quitar hora</a>')}
<div style="display: flex; gap: 6px">{pick('9:00 am')}{pick('3:00 pm', True)}{pick('Otra hora')}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Duración')}
<div style="display: flex; gap: 6px">{pick('30 min')}{pick('1 hora', True)}{pick('2 horas')}{pick('Otra')}</div>
</div>
<div style="display: flex; align-items: center; gap: 12px; min-height: 48px">
<span style="flex: 1; font-size: 15px; line-height: 20px; font-weight: 700">Sonar una alarma a esa hora</span>{switch}
</div>
{primary('Guardar para el sábado 26, 3:00 pm', None, href='Inbox', h=56)}'''
    return page('Cuándo · con hora', sheet(inner))


def cuando_habito():
    """La hora de un hábito es sugerida: una tarea puede tomar ese rato. La hoja avisa, sin rojo, y deja guardar."""
    switch = (f'<button role="switch" aria-checked="false" aria-label="Sonar una alarma a esa hora" style="flex: none; display: flex; align-items: center; '
              f'width: 52px; height: 30px; box-sizing: border-box; padding: 3px; border-radius: 15px; background: #8A94A6">'
              f'<span style="width: 24px; height: 24px; border-radius: 50%; background: {W}"></span></button>')
    notice = (f'<div role="status" style="display: flex; gap: 10px; padding: 10px 14px; border-radius: 16px; background: {G}; color: {INK}; '
              f'font-size: 14px; line-height: 20px; font-weight: 600"><span style="flex: none; display: flex; padding-top: 1px; color: {T2}">{ic("repeat", 20, 2.2)}</span>'
              f'<span style="flex: 1">A esta hora sueles caminar. Hoy “Caminar 20 minutos” queda sin hora.</span></div>')
    inner = f"""
{sheet_title('¿Cuándo?', 'Reunión con Víctor')}
<a href="Cuando.dc.html" style="display: flex; align-items: center; gap: 8px; height: 48px; padding: 0 14px; border-radius: 14px; background: {G}; font-size: 15px; font-weight: 700">{ic('calendar', 20)}<span style="flex: 1">Hoy, miércoles 23</span><span style="font-size: 14px; font-weight: 600; color: {T2}">Cambiar</span></a>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Hora', f'<a href="Cuando.dc.html" style="font-size: 14px; font-weight: 600; color: {T2}">Quitar hora</a>')}
<div style="display: flex; gap: 6px">{pick('2:00 pm')}{pick('4:00 pm', True)}{pick('Otra hora')}</div>
{notice}
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Duración')}
<div style="display: flex; gap: 6px">{pick('30 min')}{pick('1 hora', True)}{pick('2 horas')}{pick('Otra')}</div>
</div>
<div style="display: flex; align-items: center; gap: 12px; min-height: 48px">
<span style="flex: 1; font-size: 15px; line-height: 20px; font-weight: 700">Sonar una alarma a esa hora</span>{switch}
</div>
{primary('Guardar para hoy, 4:00 pm', None, href='Hoy-horas-llena', h=56)}"""
    return page('Cuándo · a la hora de un hábito', sheet(inner, 'Hoy', 'Mié 23 dic'))


def cuando_ocupado():
    """Una cosa a la vez: si la hora ya tiene otra tarea, la app lo dice y no deja guardar."""
    switch = (f'<button role="switch" aria-checked="false" aria-label="Sonar una alarma a esa hora" style="flex: none; display: flex; align-items: center; '
              f'width: 52px; height: 30px; box-sizing: border-box; padding: 3px; border-radius: 15px; background: #8A94A6">'
              f'<span style="width: 24px; height: 24px; border-radius: 50%; background: {W}"></span></button>')
    notice = (f'<div role="alert" style="display: flex; gap: 10px; padding: 10px 14px; border-radius: 16px; background: #FDE3E0; color: #7A1A12; '
              f'font-size: 14px; line-height: 20px; font-weight: 600"><span style="flex: none; display: flex; padding-top: 1px">{ic("clock", 20, 2.2)}</span>'
              f'<span style="flex: 1">“Avanzar login de Tindivo” ocupa de 11:00 am a 12:00 pm. '
              f'<a href="Cuando-hora.dc.html" style="font-weight: 800; text-decoration: underline; white-space: nowrap">Ver esa tarea</a></span></div>')
    inner = f"""
{sheet_title('¿Cuándo?', 'Llamar al banco')}
<a href="Cuando.dc.html" style="display: flex; align-items: center; gap: 8px; height: 48px; padding: 0 14px; border-radius: 14px; background: {G}; font-size: 15px; font-weight: 700">{ic('calendar', 20)}<span style="flex: 1">Hoy, miércoles 23</span><span style="font-size: 14px; font-weight: 600; color: {T2}">Cambiar</span></a>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Hora', f'<a href="Cuando.dc.html" style="font-size: 14px; font-weight: 600; color: {T2}">Quitar hora</a>')}
<div style="display: flex; gap: 6px">{pick('11:00 am', True)}{pick('12:00 pm')}{pick('Otra hora')}</div>
{notice}
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Duración')}
<div style="display: flex; gap: 6px">{pick('30 min', True)}{pick('1 hora')}{pick('2 horas')}{pick('Otra')}</div>
</div>
<div style="display: flex; align-items: center; gap: 12px; min-height: 48px">
<span style="flex: 1; font-size: 15px; line-height: 20px; font-weight: 700">Sonar una alarma a esa hora</span>{switch}
</div>
<button aria-disabled="true" style="display: flex; align-items: center; justify-content: center; height: 56px; border-radius: 18px; background: {LINE}; color: {T2}; font-size: 17px; font-weight: 700">Elige otra hora</button>"""
    return page('Cuándo · hora ocupada', sheet(inner, 'Hoy', 'Mié 23 dic'))


def cual_sale():
    def opt(n, title, area, time):
        return (f'<button style="display: flex; align-items: center; gap: 12px; min-height: 64px; padding: 0 12px 0 14px; border-radius: 18px; background: {G}">'
                f'<span style="flex: none; display: grid; place-items: center; width: 28px; height: 28px; border-radius: 50%; '
                f'background: {INK}; color: {W}; font-size: 14px; font-weight: 800">{n}</span>'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>{meta(area, time)}</span>'
                f'<span style="flex: none; display: flex; align-items: center; height: 36px; padding: 0 14px; border-radius: 18px; background: {W}; '
                f'font-size: 14px; font-weight: 700">Sacar</span></button>')
    inner = f'''
{sheet_title('¿Qué tarea reemplazas?', f'Entra <span style="font-weight: 700; color: {INK}">“Responder a Víctor”</span>.')}
<div style="display: flex; flex-direction: column; gap: 8px">
{opt(1, 'Probar el bot con datos reales', 'trabajo', '9:00 am')}
{opt(2, 'Avanzar login de Tindivo', 'tindivo', '11:00 am')}
{opt(3, 'Llamar al banco', 'finanzas', None)}
</div>
<div style="display: flex; flex-direction: column; gap: 10px">
<div style="{SEC}; font-size: 14px; text-align: center">La que saques seguirá anotada para hoy.</div>
<a href="Inbox.dc.html" style="display: flex; align-items: center; justify-content: center; height: 48px; border-radius: 14px; box-sizing: border-box; border: 2px solid {LINE}; font-size: 15px; font-weight: 700">Solo anotar para hoy</a>
</div>'''
    return page('Plan lleno · qué reemplazas', sheet(inner))


def para_despues():
    def b(text, href=None):
        stl = (f'flex: 1; display: flex; align-items: center; justify-content: center; height: 44px; border-radius: 14px; '
               f'background: {G}; font-size: 14px; font-weight: 700')
        return f'<a href="{href}.dc.html" style="{stl}">{text}</a>' if href else f'<button style="{stl}">{text}</button>'
    cards = ''
    for title, area in [('Idea: cupones para negocios', 'tindivo'), ('Aprender a tocar guitarra', 'personal'), ('Cambiar de banco', 'finanzas')]:
        ar = AREAS[area]
        cards += f"""<div style="display: flex; flex-direction: column; gap: 6px; padding: 8px 10px 10px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="display: flex; align-items: center; gap: 10px; min-height: 44px">
{tile(area, 40, 13, 20)}
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {ar['text']}">{ar['name']}</span>
</span>
</div>
<div style="display: flex; gap: 6px">{b('Al Inbox')}{b('Poner fecha', 'Cuando')}</div>
</div>
"""
    body = f"""
{back_header('Para después', '3 sin fecha', 'Inbox')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 4px 16px 0">
{cards}</div>"""
    return page('Para después', body)


def dia(mode='manana'):
    """Planificar un día. mode: 'manana' (lo normal), 'hoy' (no se planificó anoche) o 'sin_conexion' (falló confirmar)."""
    hoy = mode == 'hoy'
    off = mode == 'sin_conexion'
    dim = 'opacity: 0.4; ' if off else ''

    def small(text, href=None, icon=None):
        stl = (f'{dim}display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 14px; border-radius: 14px; background: {G}; '
               f'font-size: 14px; font-weight: 600; white-space: nowrap')
        inner = (ic(icon, 16, 2.2) if icon else '') + text
        return f'<a href="{href}.dc.html" style="{stl}">{inner}</a>' if href else f'<button style="{stl}">{inner}</button>'

    def chosen(n, title, area, time, firstone):
        ar = AREAS[area]
        top = (f'<span style="font-size: 13px; line-height: 18px; font-weight: 700; color: {ar["text"]}">Lo primero</span>' if firstone else '')
        acts = small(time, 'Cuando-hora', 'clock') if time else small('Poner hora', 'Cuando-hora', 'clock-plus')
        if not firstone:
            acts += small('Poner primera')
        return (f'<div style="display: flex; flex-direction: column; gap: 6px; padding: 8px 6px 10px 12px">'
                f'<div style="display: flex; align-items: center; gap: 10px">'
                f'<span style="flex: none; display: grid; place-items: center; width: 28px; height: 28px; border-radius: 50%; '
                f'background: {INK}; color: {W}; font-size: 14px; font-weight: 800">{n}</span>'
                f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">{top}'
                f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {ar["text"]}">{ar["name"]}</span></div>'
                f'<button style="{dim}flex: none; display: flex; align-items: center; height: 48px; padding: 0 10px; font-size: 14px; font-weight: 600; '
                f'color: {T2}">Sacar</button></div>'
                f'<div style="display: flex; gap: 6px; padding-left: 38px">{acts}</div></div>')

    def cand(title, area, src):
        btn = (f'<button style="{dim}flex: none; display: flex; align-items: center; height: 44px; padding: 0 16px; border-radius: 14px; '
               f'background: {G}; font-size: 14px; font-weight: 700">Elegir</button>')
        return (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 58px; padding: 0 10px 0 10px">{tile(area, 36, 12, 20)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="{SEC}">{src}</span></span>{btn}</div>')

    if hoy:
        head = back_header('Miércoles 23', 'Hoy', 'Hoy-sin-plan')
        plan = [chosen(1, 'Revisar métricas de la semana', 'trabajo', '3:00 pm', True), chosen(2, 'Ordenar el escritorio', 'personal', None, False)]
        cands = [cand('Responder a Víctor', 'trabajo', 'Inbox'), cand('Renovar el dominio de Tindivo', 'tindivo', 'Pendiente del martes'),
                 cand('Pedir factura del hosting', 'finanzas', 'Inbox')]
        more, ph, aria, btn_text, btn_href, btn_icon = 'Ver 2 más', 'Para hoy', 'Anotar para hoy', 'Confirmar hoy', 'Hoy-lista', 'check'
    else:
        head = back_header('Jueves 24', 'Mañana', 'Hoy-lista')
        plan = [chosen(1, 'Preparar la demo', 'trabajo', '9:00 am', True), chosen(2, 'Comprar regalo de Juan', 'personal', None, False)]
        cands = [cand('Responder a Víctor', 'trabajo', 'Inbox'), cand('Renovar el dominio de Tindivo', 'tindivo', 'Pendiente del martes'),
                 cand('Ordenar el escritorio', 'personal', 'Pendiente de hoy')]
        more, ph, aria, btn_text, btn_href, btn_icon = 'Ver 7 más', 'Para el jueves', 'Anotar para el jueves 24', 'Confirmar mañana', 'Racha-lista', 'check'
    banner = notice = ''
    if hoy:
        notice = (f'<div style="font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}; text-align: center">'
                  f'Confirmar hoy no cambia la racha.</div>')
    if off:
        cands, more = cands[:2], 'Ver 8 más'
        notice = (f'<div role="alert" style="display: flex; gap: 10px; padding: 10px 14px; border-radius: 16px; background: #FDE3E0; color: #7A1A12; '
                  f'font-size: 14px; line-height: 20px; font-weight: 600"><span style="flex: none; display: flex; padding-top: 1px">{ic("wifi-off", 20, 2.2)}</span>'
                  f'<span>Tu plan todavía no se confirmó. Para la racha, conéctate antes de las 11:59 pm.</span></div>')

    confirm = primary(btn_text, btn_icon, href=btn_href, h=56)
    if off:
        confirm = (f'<button aria-disabled="true" style="display: flex; align-items: center; justify-content: center; height: 56px; border-radius: 18px; '
                   f'background: {LINE}; color: {T2}; font-size: 17px; font-weight: 700">Esperando conexión</button>')
    body = f"""
{head}
{banner}{label(f'Tu plan · {len(plan)} elegidas').replace('padding: 14px 20px 8px', 'padding: 4px 20px 8px')}
{card(plan)}
{label('Otras tareas')}
{card(cands)}
{more_btn(more)}
<div style="flex: none; margin-top: auto; display: flex; flex-direction: column; gap: 10px; padding: 8px 16px 16px">
<div style="display: flex; gap: 8px">
<label style="flex: 1; min-width: 0; display: flex; align-items: center; gap: 10px; height: 52px; padding: 0 14px 0 8px; border-radius: 26px; background: {W}; box-shadow: {SH}">
<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 50%; background: {INK}; color: {W}">{ic('plus', 20, 2.4)}</span>
<input type="text" placeholder="{ph}" aria-label="{aria}" style="flex: 1; min-width: 0; height: 100%; border: 0; outline: 0; background: transparent; font-size: 16px; font-weight: 500">
</label>
<a href="Mision.dc.html" style="{dim}flex: none; display: flex; align-items: center; gap: 6px; height: 52px; padding: 0 16px; border-radius: 26px; background: {W}; box-shadow: {SH}; font-size: 14px; font-weight: 700">{ic('star', 18, 2.2)}Misión</a>
</div>
{notice}
{confirm}
</div>"""
    return page({'manana': 'Planificar mañana', 'hoy': 'Planificar hoy', 'sin_conexion': 'Confirmar sin conexión'}[mode], body)


def inbox_menu():
    def item(icon, text, color=INK, sub_text=''):
        extra = f'<span style="font-size: 14px; font-weight: 500; color: {T2}">{sub_text}</span>' if sub_text else ''
        return (f'<a href="Inbox.dc.html" style="display: flex; align-items: center; gap: 14px; min-height: 56px; padding: 0 6px; '
                f'font-size: 16px; line-height: 22px; font-weight: 700; color: {color}">'
                f'<span style="flex: none; display: flex">{ic(icon, 22)}</span><span style="flex: 1">{text}</span>{extra}</a>')
    sep = f'<div style="height: 1px; background: {G}"></div>'
    inner = f"""
<h2 style="margin: 0; font-size: 20px; line-height: 26px; font-weight: 800; letter-spacing: -0.02em">Responder a Víctor</h2>
<div style="display: flex; flex-direction: column">
{item('pencil', 'Cambiar texto')}{sep}
{item('briefcase', 'Cambiar área', sub_text='Trabajo')}{sep}
{item('calendar-time', 'Para después, sin fecha')}{sep}
{item('trash', 'Eliminar', RED)}
</div>"""
    return inbox(sheet_over(inner), 'Inbox · menú de una tarea')


def sheet_over(inner):
    """Hoja inferior para poner encima de una pantalla ya dibujada."""
    over = (f'<div style="position: absolute; inset: 0; background: rgba(17, 24, 39, 0.5)"></div>\n'
            f'<div style="position: absolute; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; gap: 12px; padding: 10px 20px 16px; '
            f'border-radius: 28px 28px 0 0; background: {W}">'
            f'<span style="align-self: center; width: 40px; height: 4px; border-radius: 2px; background: {LINE}"></span>{inner}</div>')
    return over


def semana():
    counts = [('trabajo', 7), ('tindivo', 4), ('personal', 2), ('finanzas', 1)]
    bar = ''.join(f'<span style="flex: {n}; height: 12px; border-radius: 6px; background: {AREAS[k]["strong"]}"></span>' for k, n in counts)
    legend = ''.join(f'<span style="display: inline-flex; align-items: center; gap: 5px"><span style="width: 10px; height: 10px; border-radius: 3px; '
                     f'background: {AREAS[k]["strong"]}"></span>{AREAS[k]["name"]} {n}</span>' for k, n in counts)

    def date(top, num, on=False):
        return (f'<span style="flex: none; width: 44px; display: flex; flex-direction: column; align-items: center">'
                f'<span style="font-size: 13px; line-height: 16px; font-weight: 600; color: {INK if on else T2}">{top}</span>'
                f'<span style="font-size: 19px; line-height: 24px; font-weight: 800">{num}</span></span>')

    def t(title, area, time=''):
        return (f'<span style="display: flex; align-items: flex-start; gap: 8px; font-size: 15px; line-height: 21px; font-weight: 600">'
                f'<span style="flex: none; width: 10px; height: 10px; margin-top: 6px; border-radius: 50%; background: {AREAS[area]["strong"]}"></span>'
                f'<span style="flex: 1; min-width: 0; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden">{title}</span>'
                f'<span style="flex: none; width: 62px; text-align: right; white-space: nowrap; {SEC}; line-height: 21px">{time}</span></span>')

    def m(title, area):
        return (f'<span style="display: flex; align-items: center; gap: 6px; font-size: 15px; line-height: 22px; font-weight: 700">'
                f'<span style="flex: none; display: flex; color: {AREAS[area]["text"]}">{ic("star", 18, 2.2)}</span>{title}</span>')

    def note(text):
        return f'<span style="{SEC}">{text}</span>'

    def day(top, num, inner, today=False, h=52):
        st = f'margin: 4px; padding: 8px 8px 8px 4px; border-radius: 18px; box-shadow: inset 0 0 0 2px {INK}' if today else 'padding: 6px 12px 6px 8px'
        return (f'<a href="Dia.dc.html" style="display: flex; align-items: center; gap: 10px; min-height: {h}px; box-sizing: border-box; {st}">'
                f'{date(top, num, today)}<span style="flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 2px">{inner}</span></a>')

    rows = [day('Lun', '21', note('6 hechas')),
            day('Mar', '22', note('6 hechas · 1 pendiente')),
            day('Hoy', '23', t('Probar el bot con datos reales', 'trabajo', '9:00 am') + t('Avanzar login de Tindivo', 'tindivo', '11:00 am')
                + t('Llamar al banco', 'finanzas') + note('2 hechas · 2 más anotadas'), today=True),
            day('Jue', '24', t('Preparar la demo', 'trabajo', '9:00 am') + t('Comprar regalo de Juan', 'personal') + note('Sin confirmar')),
            day('Vie', '25', m('Entregar el bot', 'trabajo')),
            day('Sáb', '26', m('Cumpleaños de Juan', 'personal')),
            day('Dom', '27', note('Libre'))]
    arrows = ''.join(f'<button aria-label="{lab}" style="display: grid; place-items: center; width: 44px; height: 44px; border-radius: 50%; '
                     f'background: {W}; box-shadow: {SH}">{ic(icn, 22, 2.2)}</button>' for lab, icn in [('Semana anterior', 'chevron-left'), ('Semana siguiente', 'chevron-right')])
    body = f'''
{header('Semana', '21 – 27 de diciembre', arrows)}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px; padding: 14px 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<span style="font-size: 16px; line-height: 22px; font-weight: 800">14 tareas hechas</span>
<div style="display: flex; gap: 3px">{bar}</div>
<div style="display: flex; flex-wrap: wrap; gap: 2px 12px; {SEC}">{legend}</div>
</div>
{gap(8)}
<div style="flex: 1; min-height: 0; overflow-y: auto; padding-bottom: 4px">{card(rows)}</div>
<div style="flex: none; display: flex; padding-top: 8px">{capture().replace('margin: auto 16px 10px', 'flex: 1; margin: 0 16px 10px')}</div>
{nav('Semana')}'''
    return page('Semana', body)


def racha(done=False):
    html = gen2.racha(done)
    a = '<span>Días planificados</span>'
    assert html.count(a) == 1
    html = html.replace(a, a + '<span style="font-size: 13px; font-weight: 500">Confirmado la noche antes</span>')
    old = '<div style="font-size: 14px; line-height: 20px; font-weight: 600">Sube cuando los dos confirman su mañana. Tienen hasta las 11:59 pm.</div>\n'
    assert html.count(old) == 1
    if done:
        html = html.replace(old, '')
        a = 'Para mañana · jueves 24'
        assert html.count(a) == 1
        html = html.replace(a, 'Mañana listo · jueves 24')
        html, n = re.subn(r'<div style="display: flex; align-items: center; gap: 10px; min-height: 54px; margin: 12px 16px 0;[^>]*>.*?Los dos confirmaron\.</div>', '', html, flags=re.S)
        assert n == 1
    else:
        html = html.replace(old, old.replace('Sube cuando los dos confirman su mañana. Tienen hasta las 11:59 pm.', 'Sube cuando los dos confirman el plan de mañana.'))
        a = 'height: 54px; margin: 12px 16px 0; border-radius: 18px'
        assert html.count(a) == 1
        html = html.replace(a, 'flex: none; height: 54px; margin: 12px 16px 0; border-radius: 18px')
    return html


def habitos():
    """La lista de hábitos, sin historial: nombre, cuándo se repite y su círculo de hoy."""
    cards = ''
    for icon, area, title, when, done, _week in gen.HABITS:
        ar = AREAS[area]
        href = 'Habito-hoy' if title.startswith('Caminar') else 'Habito-editar'
        if done:
            circle = (f'<button aria-label="Deshacer: {title}" aria-pressed="true" style="flex: none; display: grid; place-items: center; width: 48px; '
                      f'height: 48px"><span style="display: grid; place-items: center; width: 40px; height: 40px; border-radius: 50%; '
                      f'background: {ar["strong"]}; color: {W}">{ic("check", 22, 3)}</span></button>')
        else:
            circle = (f'<button aria-label="Marcar hecho: {title}" aria-pressed="false" style="flex: none; display: grid; place-items: center; width: 48px; '
                      f'height: 48px"><span style="width: 40px; height: 40px; box-sizing: border-box; border-radius: 50%; '
                      f'border: 2.5px solid {ar["strong"]}"></span></button>')
        cards += (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 68px; padding: 0 8px 0 12px; border-radius: 22px; '
                  f'background: {W}; box-shadow: {SH}">'
                  f'<span style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px; '
                  f'background: {ar["tint"]}; color: {ar["text"]}">{ic(icon, 22)}</span>'
                  f'<a href="{href}.dc.html" aria-label="Abrir: {title}" style="flex: 1; min-width: 0; display: flex; flex-direction: column; '
                  f'justify-content: center; min-height: 48px">'
                  f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                  f'<span style="{SEC}">{when}</span></a>{circle}</div>\n')
    body = f"""
{header('Hábitos', 'Hoy: 2 de 4', pill_link('Habito-nuevo', 'plus', 'Nuevo', INK, W))}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cards}</div>
<div style="margin: 14px 24px 0; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}; text-align: center">Se repiten solos. No cuentan para tu plan ni tu racha.</div>
{capture()}
{nav('Hábitos')}"""
    return page('Hábitos', body)


def habito_form(edit=False):
    """Nuevo hábito abre plegado: solo el texto y cuándo se repite. Hora, área e ícono son filas que se abren al tocarlas."""
    def lab(text, right=''):
        r = f'<span style="font-weight: 500; color: {T2}">{right}</span>' if right else ''
        return f'<div style="display: flex; align-items: baseline; gap: 8px; padding: 0 4px; font-size: 14px; line-height: 20px; font-weight: 700">{text}{r}</div>'

    def frow(title, value, last=False, open_=False):
        border = '' if last else f'; border-bottom: 1px solid {G}'
        chev = 'chevron-down' if open_ else 'chevron-right'
        return (f'<button aria-expanded="{"true" if open_ else "false"}" style="display: flex; align-items: center; gap: 10px; width: 100%; '
                f'min-height: 56px; padding: 0 10px 0 16px; box-sizing: border-box{border}">'
                f'<span style="flex: 1; font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="display: flex; align-items: center; gap: 6px; font-size: 15px; line-height: 20px; font-weight: 500; color: {T2}">{value}</span>'
                f'<span style="flex: none; display: flex; color: {T2}">{ic(chev, 20, 2.2)}</span></button>')

    name = 'Caminar 20 minutos' if edit else 'Leer 20 minutos'
    if edit:
        hora = (f'{frow("Hora sugerida", "4:00 pm", open_=True)}'
                f'<div style="display: flex; flex-direction: column; gap: 12px; padding: 4px 12px 14px; border-bottom: 1px solid {G}">'
                f'<div style="display: flex; flex-wrap: wrap; gap: 6px">{chip("Sin hora")}{chip("4:00 pm", True, "clock")}{chip("Otra hora")}</div>'
                f'<div style="display: flex; flex-direction: column; gap: 8px">{lab("Duración")}'
                f'<div style="display: flex; flex-wrap: wrap; gap: 6px">{chip("30 min", True)}{chip("1 hora")}{chip("Otra")}</div></div></div>')
        hora = hora.replace(f'box-shadow: {SH}; font-size: 14px', f'box-shadow: inset 0 0 0 1px {LINE}; font-size: 14px')
        rows = hora + frow('Área', 'Personal') + frow('Ícono', ic('walk', 20), last=True)
        head = back_header('Editar hábito', 'Desde hoy en adelante', 'Habitos')
        foot = (f'<button style="display: flex; align-items: center; justify-content: center; height: 48px; font-size: 15px; font-weight: 700; '
                f'color: {RED}">Dejar de repetir</button>' + primary('Guardar cambios', 'check', href='Habitos', h=56))
    else:
        rows = frow('Hora sugerida', 'Sin hora') + frow('Área', 'Sin área') + frow('Ícono', 'El del área', last=True)
        head = back_header('Nuevo hábito', '', 'Habitos')
        foot = primary('Guardar hábito', 'check', href='Habitos', h=56)
    body = f"""
{head}
<div style="display: flex; flex-direction: column; gap: 18px; margin: 8px 16px 0">
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('¿Qué quieres repetir?')}
<input type="text" value="{name}" aria-label="Nombre del hábito" style="height: 56px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 18px; outline: 0; background: {W}; font-size: 17px; font-weight: 700">
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Se repite')}
<div style="display: flex; flex-wrap: wrap; gap: 6px">{chip('Todos los días', True)}{chip('Lun a vie')}{chip('Elegir días')}</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{lab('Si quieres', 'Opcional')}
<div style="display: flex; flex-direction: column; border-radius: 22px; background: {W}; box-shadow: {SH}; overflow: hidden">{rows}</div>
</div>
</div>
<div style="flex: none; margin-top: auto; display: flex; flex-direction: column; gap: 6px; padding: 12px 16px 16px">
{foot}
</div>"""
    return page('Editar hábito' if edit else 'Nuevo hábito', body)


def habito_nuevo():
    return habito_form(False)


def habito_editar():
    return habito_form(True)


def habito_hora():
    """Cambiar la hora de un hábito solo por hoy: solo la hora. Sin día, sin alarma y sin tocar el hábito."""
    inner = f"""
{sheet_title('Cambiar hora solo hoy', 'Caminar 20 minutos · 30 min')}
<div style="display: flex; flex-direction: column; gap: 8px">
{flab('Hora de hoy', f'<a href="Hoy-horas-llena.dc.html" style="font-size: 14px; font-weight: 600; color: {T2}">Hoy sin hora</a>')}
<div style="display: flex; gap: 6px">{pick('5:00 pm')}{pick('6:00 pm', True)}{pick('Otra hora')}</div>
</div>
<div style="display: flex; align-items: center; gap: 10px; padding: 0 4px; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">
<span style="flex: none; display: flex">{ic('repeat', 18, 2.2)}</span><span>Mañana vuelve a las 4:00 pm.</span></div>
{primary('Guardar', 'check', href='Hoy-horas-llena', h=56)}"""
    return hoy_horas(True, sheet_over(inner), 'Hábito · cambiar hora solo hoy')


def mision():
    html = gen.mision()
    html, n = re.subn(r'<span style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px;[^>]*>\s*<svg.*?</svg></span>(?=</div>)', '', html, count=1, flags=re.S)
    assert n == 1
    html, n = re.subn(r'<div style="flex: none; margin-top: auto; padding: 12px 16px 16px">\s*<button.*?Marcar misión cumplida</button>\s*</div>', '', html, flags=re.S)
    assert n == 1
    a = '1 de 3 pasos hechos</div>'
    assert html.count(a) == 1
    html = html.replace(a, '1 de 3 pasos hechos · podrás marcarla cumplida el viernes</div>')
    ar = AREAS['trabajo']
    a = f'background: {AMB}; color: {AMB_T}; font-size: 14px; font-weight: 700">En 2 días'
    assert html.count(a) == 1
    html = html.replace(a, f'background: {ar["tint"]}; color: {ar["text"]}; font-size: 14px; font-weight: 700">En 2 días')
    steps = card([trow('Definir las respuestas del bot', 'trabajo', 'Lun 21', done=True),
                  trow('Probar el bot con datos reales', 'trabajo', 'Hoy · 9:00 am'),
                  trow('Preparar la demo', 'trabajo', 'Mañana · 9:00 am')])
    html, n = re.subn(r'(<span>Pasos</span></div>\n)<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">.*?</div>\n(<label)',
                      lambda m: m.group(1) + steps + '\n' + m.group(2), html, flags=re.S)
    assert n == 1
    return html


def perfil():
    def info(icon, title, value):
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 56px; padding: 0 16px 0 12px">'
                f'<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 12px; background: {G}">{ic(icon, 20)}</span>'
                f'<span style="flex: 1; font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 14px; font-weight: 500; color: {T2}">{value}</span></div>')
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
{group(row('palette', 'Áreas', '4', 'Areas') + info('users', 'Racha con', 'Julio'))}
{gap(16)}
{group(row('alarm', 'Alarma para planificar', '9:30 pm') + row('clock', 'Por horas desde', '7:00 am') + row('layout-list', 'Vista inicial de Hoy', 'Lista', last=True))}
{gap(16)}
{group(row('logout', 'Cerrar sesión', '', 'Entrar', color=RED, last=True))}
'''
    return page('Perfil y ajustes', body)


def areas_list(dim=False):
    rows = []
    for k in ['trabajo', 'tindivo', 'finanzas', 'personal']:
        ar = AREAS[k]
        rows.append(f'<a href="Area-editar.dc.html" style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 14px 0 12px">'
                    f'{tile(k, 40, 13, 20)}<span style="flex: 1; font-size: 16px; line-height: 22px; font-weight: 700">{ar["name"]}</span>'
                    f'<span style="display: flex; color: {T2}">{ic("pencil", 20)}</span></a>')
    return f'''
{back_header('Áreas', '', 'Perfil', pill_link('Area-editar', 'plus', 'Nueva', INK, W)).replace(sub(''), '')}
{card(rows, '4px 16px 0')}'''


def areas():
    return page('Áreas', areas_list())


def area_editar():
    sw = ''
    for name, c in [('Azul', '#1D4ED8'), ('Naranja', '#C2410C'), ('Verde', '#15803D'), ('Morado', '#6D28D9'), ('Rosa', '#BE185D'), ('Turquesa', '#0F766E')]:
        on = c == '#C2410C'
        ring = f'; box-shadow: 0 0 0 3px {W}, 0 0 0 5.5px {INK}' if on else ''
        sw += (f'<button aria-label="{name}" aria-pressed="{"true" if on else "false"}" style="display: grid; place-items: center; width: 44px; height: 44px; '
               f'border-radius: 50%; background: {c}; color: {W}{ring}">{ic("check", 20, 3) if on else ""}</button>')
    icons = ''
    for icn in ['rocket', 'briefcase', 'coin', 'heart', 'home', 'book']:
        on = icn == 'rocket'
        st = 'background: #FFE4CC; color: #9A3412; box-shadow: inset 0 0 0 2.5px #C2410C' if on else f'background: {G}; color: {INK}'
        icons += (f'<button aria-label="Ícono {icn}" aria-pressed="{"true" if on else "false"}" style="display: grid; place-items: center; width: 44px; '
                  f'height: 44px; border-radius: 14px; {st}">{ic(icn, 22)}</button>')
    inner = f'''
<h2 style="margin: 0; font-size: 22px; line-height: 28px; font-weight: 800; letter-spacing: -0.02em">Editar Tindivo</h2>
<input type="text" value="Tindivo" aria-label="Nombre del área" style="height: 56px; box-sizing: border-box; padding: 0 16px; border: 2px solid {INK}; border-radius: 18px; outline: 0; background: {W}; font-size: 17px; font-weight: 700">
<div style="display: flex; flex-direction: column; gap: 10px">{flab('Color')}<div style="display: flex; justify-content: space-between; padding: 0 4px">{sw}</div></div>
<div style="display: flex; flex-direction: column; gap: 10px">{flab('Ícono')}<div style="display: flex; justify-content: space-between; padding: 0 4px">{icons}</div></div>
<div style="display: flex; flex-direction: column; gap: 2px">
{primary('Guardar', None, href='Areas', h=56)}
{text_btn('Eliminar área', 'Areas', RED)}
</div>'''
    body = f'''
{areas_list()}
<div style="position: absolute; inset: 0; background: rgba(17, 24, 39, 0.5)"></div>
<div style="position: absolute; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; gap: 16px; padding: 10px 20px 16px; border-radius: 28px 28px 0 0; background: {W}">
<span style="align-self: center; width: 40px; height: 4px; border-radius: 2px; background: {LINE}"></span>
{inner}
</div>'''
    return page('Áreas · editar', body)


def alarma():
    html = gen2.alarma()
    old = f'width: 76px; height: 76px; border-radius: 26px; background: {W}; color: {AMB_T}'
    assert html.count(old) == 1
    html = html.replace(old, f'width: 76px; height: 76px; color: {AMB_T}')
    old = f'margin-top: 14px; height: 44px; padding: 0 18px; border-radius: 22px; background: {W}; font-size: 15px; font-weight: 700'
    assert html.count(old) == 1
    return html.replace(old, 'margin-top: 14px; height: 44px; font-size: 15px; font-weight: 700')


def entrar_codigo():
    html = gen2.entrar_codigo()
    html = html.replace(sub('Paso 2 de 2'), '')
    a = '¿No llegó? Puedes pedir otro en 0:42'
    assert html.count(a) == 1
    html = html.replace(a, '¿No llegó? Podrás pedir otro código en 0:42')
    assert 'Paso 2 de 2' not in html
    old = f'height: 56px; margin: 0; border-radius: 18px; background: {INK}; color: {W}'
    assert html.count(old) == 1
    html = html.replace(old, f'height: 56px; margin: 0; border-radius: 18px; background: {LINE}; color: {T2}')
    return html.replace('<a href="Hoy-lista.dc.html" style', '<a aria-disabled="true" href="Hoy-lista.dc.html" style')


NEW = dict([('Hoy-lista', hoy_lista), ('Hoy-horas', hoy_horas), ('Inbox', inbox), ('Cuando', cuando), ('Dia', dia), ('Semana', semana),
            ('Racha', racha), ('Racha-lista', lambda: racha(True)), ('Habitos', habitos), ('Habito-nuevo', habito_nuevo), ('Mision', mision),
            ('Perfil', perfil), ('Areas', areas), ('Alarma', alarma), ('Cual-sale', cual_sale), ('Hoy-listo', hoy_listo),
            ('Hoy-sin-plan', hoy_sin_plan), ('Sin-conexion', sin_conexion), ('Entrar-codigo', entrar_codigo), ('Para-despues', para_despues)])
TITLES = {'Cual-sale': 'Plan lleno · qué reemplazas', 'Cuando': 'Cuándo · solo el día', 'Areas': 'Áreas'}
POS = {'Hoy-lista': (0, 0), 'Hoy-horas': (0, 1), 'Inbox': (0, 2), 'Cuando': (0, 3), 'Cuando-hora': (0, 4), 'Dia': (0, 5), 'Para-despues': (0, 6),
       'Semana': (1, 0), 'Racha': (1, 1), 'Racha-lista': (1, 2), 'Habitos': (1, 3), 'Habito-nuevo': (1, 4), 'Mision': (1, 5),
       'Perfil': (2, 0), 'Areas': (2, 1), 'Area-editar': (2, 2), 'Alarma': (2, 3), 'Entrar': (2, 4), 'Entrar-codigo': (2, 5),
       'Cual-sale': (3, 0), 'Hoy-listo': (3, 1), 'Hoy-sin-plan': (3, 2), 'Dia-hoy': (3, 3), 'Sin-conexion': (3, 4),
       'Dia-sin-conexion': (3, 5), 'Inbox-menu': (3, 6), 'Hoy-horas-llena': (3, 7), 'Cuando-ocupado': (3, 8), 'Habito-hoy': (3, 9), 'Habito-hora': (3, 10), 'Habito-editar': (1, 6), 'Cuando-habito': (3, 11)}
SCREENS3 = [(f, TITLES.get(f, t), NEW.get(f, fn)) for f, t, fn, r, c in gen2.SCREENS2]
SCREENS3 += [('Cuando-hora', 'Cuándo · con hora', cuando_hora), ('Area-editar', 'Áreas · editar', area_editar),
             ('Dia-hoy', 'Planificar hoy', lambda: dia('hoy')), ('Dia-sin-conexion', 'Confirmar sin conexión', lambda: dia('sin_conexion')),
             ('Inbox-menu', 'Inbox · menú de una tarea', inbox_menu),
             ('Hoy-horas-llena', 'Hoy · por horas · día cargado', lambda: hoy_horas(True, title='Hoy · por horas · día cargado')),
             ('Cuando-ocupado', 'Cuándo · hora ocupada', cuando_ocupado), ('Habito-hoy', 'Hábito de hoy', habito_hoy), ('Habito-hora', 'Hábito · cambiar hora solo hoy', habito_hora),
             ('Habito-editar', 'Editar hábito', habito_editar), ('Cuando-habito', 'Cuándo · a la hora de un hábito', cuando_habito)]


def lighten(html):
    """Menos letra gruesa: lo secundario baja de 600 a 500."""
    return html.replace(f'font-weight: 600; color: {T2}', f'font-weight: 500; color: {T2}')


if __name__ == '__main__':
    if os.environ.get('ALT'):
        gen.OUT = os.path.join(gen.HERE, '..', os.environ['ALT'], 'project')
        gen.CHECK = os.path.join(gen.HERE, '..', os.environ['ALT'], 'check')
        os.makedirs(gen.OUT, exist_ok=True); os.makedirs(gen.CHECK, exist_ok=True)
    boards = {}
    for f, title, fn in SCREENS3:
        r, c = POS[f]
        html = lighten(fn())
        open(os.path.join(gen.OUT, f + '.dc.html'), 'w', encoding='utf-8').write(html)
        plain = html.replace('<script src="./support.js"></script>', '')
        plain = re.sub(r'</?x-dc>|</?helmet>', '', plain)
        plain = re.sub(r'<script type="text/x-dc".*?</script>', '', plain, flags=re.S)
        plain = plain.replace('.dc.html"', '.html"')
        open(os.path.join(gen.CHECK, f + '.html'), 'w', encoding='utf-8').write(plain)
        boards[f + '.dc.html'] = {'x': c * 470, 'y': gen.Y0 + r * 964 + (300 if r == 3 else 0), 'w': 390, 'h': 844, 'title': title,
                                  'radius': 32, 'is_interactive': True}
        print(f, len(html))
    json.dump(boards, open(os.path.join(gen.HERE, 'boards3.json'), 'w'), ensure_ascii=False)
