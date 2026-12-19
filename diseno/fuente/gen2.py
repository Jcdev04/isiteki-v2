#!/usr/bin/env python3
"""Segunda ronda: aplica las correcciones de las auditorías sobre gen.py y vuelve a generar todo."""
import json, os, re
import gen
from gen import *  # noqa: F401,F403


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
        habits += (f'<button aria-label="{"Deshacer" if done else "Marcar hecho"}: {name}" aria-pressed="{"true" if done else "false"}" '
                   f'style="flex: none; display: grid; place-items: center; width: 44px; height: 44px">'
                   f'<span style="display: grid; place-items: center; width: 38px; height: 38px; border-radius: 50%; {st}">'
                   f'{ic("check", 18, 3) if done else ic(icon, 18)}</span></button>')
    body = f'''
{hoy_header('lista')}
{first}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{task('Avanzar login de Tindivo', 'tindivo', '11:00 am')}
{task('Llamar al banco', 'finanzas')}
</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; margin: 0 16px; font-size: 14px; font-weight: 700">2 más anotadas para hoy{ic('chevron-down', 18, 2.2)}</button>
<div style="display: flex; align-items: center; gap: 4px; min-height: 60px; margin: 0 16px; padding: 0 8px 0 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<a href="Habitos.dc.html" style="flex: 1; display: flex; flex-direction: column; justify-content: center; min-height: 48px">
<span style="display: flex; align-items: center; gap: 6px; font-size: 15px; line-height: 20px; font-weight: 700">{ic('repeat', 16, 2.2)}Hábitos</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">2 de 4 hoy</span>
</a>
{habits}
</div>
<a href="Mision.dc.html" style="display: flex; align-items: center; gap: 10px; min-height: 48px; margin: 0 16px; padding: 0 12px 0 16px; font-size: 14px; line-height: 20px; font-weight: 600; color: {T2}">
<span style="flex: none; color: {a['text']}">{ic('star', 20, 2.2)}</span>
<span style="flex: 1"><span style="font-weight: 700; color: {INK}">Entregar el bot</span> · viernes · en 2 días</span>
{ic('chevron-right', 18, 2.2)}
</a>
<a href="Dia.dc.html" style="display: flex; align-items: center; gap: 12px; min-height: 60px; margin: 0 16px; padding: 0 14px 0 12px; border-radius: 22px; background: {AMB}; color: {AMB_T}">
<span style="flex: none; display: grid; place-items: center; width: 40px; height: 40px; border-radius: 14px; background: {W}">{ic('sunrise', 22)}</span>
<span style="flex: 1; display: flex; flex-direction: column">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">Planifica mañana</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600">Tienes hasta las 11:59 pm</span>
</span>
{ic('chevron-right', 20, 2.2)}
</a>
{capture()}
{nav('Hoy')}'''
    return page('Hoy · lista', body)


def hoy_horas():
    H = 56
    first, last = 7, 23
    a = AREAS['trabajo']

    def y(t):
        return round((t - first) * H) + 14

    lines = ''
    for hr in range(first, last + 1):
        lab = f'{hr if hr <= 12 else hr - 12} {"am" if hr < 12 else "pm"}'
        lines += (f'<div style="position: absolute; left: 0; right: 12px; top: {y(hr) - 9}px; display: flex; align-items: center; '
                  f'gap: 8px"><span style="flex: none; width: 46px; text-align: right; font-size: 13px; line-height: 18px; '
                  f'font-weight: 600; color: {T2}">{lab}</span><span style="flex: 1; height: 1px; background: {LINE}"></span></div>\n')

    def block(t0, t1, title, area, note='', done=False, habit=False):
        ar = AREAS[area]
        hgt = y(t1) - y(t0) - 3
        tall = hgt >= 50
        deco = '; text-decoration: line-through' if done else ''
        bg = G if done else ar['tint']
        extra = f'<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {ar["text"]}">{note}</span>' if note and tall else ''
        pre = (f'<span style="flex: none; display: flex; color: {T2 if done else ar["text"]}">'
               f'{ic("check", 14, 3) if done else ic("repeat", 14, 2.4)}</span>') if (habit or done) else ''
        lay = 'flex-direction: column; justify-content: center; gap: 1px' if tall else 'align-items: center; gap: 6px'
        return (f'<button aria-label="{title}{", hecha" if done else ""}. Abrir" style="position: absolute; left: 62px; right: 12px; top: {y(t0) + 1}px; '
                f'height: {hgt}px; box-sizing: border-box; padding: 0 12px; border-radius: 10px; background: {bg}; display: flex; {lay}; overflow: hidden">'
                f'{pre}<span style="font-size: 14px; line-height: 20px; font-weight: 700; color: {T2 if done else INK}{deco}; '
                f'white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 100%">{title}</span>{extra}</button>\n')

    blocks = (block(7, 7.5, 'Tomar agua al despertar', 'personal', done=True)
              + block(8, 8.5, 'Responder correos', 'trabajo', done=True)
              + block(8.5, 9, 'Pagar el internet', 'finanzas', done=True)
              + block(9, 10.5, 'Probar el bot con datos reales', 'trabajo', 'Lo primero · hasta las 10:30 am')
              + block(11, 12, 'Avanzar login de Tindivo', 'tindivo', 'Hasta las 12:00 pm')
              + block(15, 15.5, 'Revisar métricas de la semana', 'trabajo')
              + block(16, 16.5, 'Caminar 20 minutos', 'personal', habit=True)
              + block(21.5, 22, 'Leer 20 minutos', 'personal', habit=True))
    now = (f'<div role="img" aria-label="Ahora: 10:15 am" style="position: absolute; left: 56px; right: 12px; top: {y(10.25) - 5}px; '
           f'display: flex; align-items: center; pointer-events: none"><span style="flex: none; width: 10px; height: 10px; border-radius: 50%; '
           f'background: {RED}"></span><span style="flex: 1; height: 2px; background: {RED}"></span></div>')

    def loose(title, area, kind):
        ar = AREAS[area]
        return (f'<div style="display: flex; align-items: center; gap: 4px; min-height: 52px; padding: 0 6px 0 4px; border-radius: 18px; '
                f'background: {W}; box-shadow: {SH}">{box(area, False, "Marcar hecha: " + title)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 13px; line-height: 16px; font-weight: 600; color: {T2}">{kind} · '
                f'<span style="color: {ar["text"]}">{ar["name"]}</span></span></span>'
                f'<a href="Cuando.dc.html" style="display: flex; align-items: center; gap: 5px; height: 44px; padding: 0 12px; '
                f'border-radius: 22px; background: {G}; font-size: 14px; font-weight: 700">{ic("clock-plus", 18)}Poner hora</a></div>')

    body = f'''
{hoy_header('horas')}
<div style="flex: none; display: flex; align-items: center; gap: 10px; min-height: 60px; margin: 0 16px; padding: 8px 8px 8px 10px; box-sizing: border-box; border-radius: 20px; background: {W}; box-shadow: {SH2}">
{tile('trabajo', 40, 14, 22)}
<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">
<span style="font-size: 13px; line-height: 18px; font-weight: 700; color: {a['text']}">Lo primero · 9:00 am</span>
<span style="font-size: 15px; line-height: 19px; font-weight: 800">Probar el bot con datos reales</span>
</span>
<button style="flex: none; display: flex; align-items: center; gap: 6px; height: 44px; padding: 0 14px; border-radius: 22px; background: {a['strong']}; color: {W}; font-size: 14px; font-weight: 700">{ic('check', 18, 2.6)}Hecha</button>
</div>
<div style="flex: none; display: flex; align-items: center; justify-content: space-between; padding: 10px 20px 6px; font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}"><span>Sin hora</span><span style="font-weight: 600">2 tareas</span></div>
<div style="flex: none; display: flex; flex-direction: column; gap: 6px; margin: 0 16px">
{loose('Llamar al banco', 'finanzas', 'Elegida')}
{loose('Ordenar el escritorio', 'personal', 'Anotada')}
</div>
<div style="flex: 1; min-height: 0; margin: 10px 16px 0; border-radius: 22px; background: {W}; box-shadow: {SH}; overflow-y: auto">
<div style="position: relative; height: {y(last) + 16}px">
{lines}{blocks}{now}
</div>
</div>
<div style="flex: none; display: flex; padding-top: 10px">{capture().replace('margin: auto 16px 10px', 'flex: 1; margin: 0 16px 10px')}</div>
{nav('Hoy')}'''
    return page('Hoy · por horas', body)


def inbox():
    html = gen.inbox()
    html = html.replace('gap: 6px; height: 44px; border-radius: 14px', 'gap: 6px; height: 48px; border-radius: 14px')
    html = html.replace('gap: 8px; padding: 10px 12px 12px; border-radius: 22px', 'gap: 6px; padding: 8px 12px 10px; border-radius: 22px')
    html = html.replace('<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">', '<div style="display: flex; flex-direction: column; gap: 6px; margin: 0 16px">')
    end = html.rindex('Hoy</button>') + len('Hoy</button>')
    start = html.rindex('<button', 0, end)
    piece = html[start:end]
    return html[:start] + piece.replace('<button', '<a href="Cual-sale.dc.html"', 1).replace('</button>', '</a>') + html[end:]


def cuando():
    html = gen.cuando()
    two = re.search(r'<button aria-pressed="false" style="[^"]*">2 horas</button>', html).group(0)
    html = html.replace(two, two + two.replace('2 horas', 'Otra'))
    switch = (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 48px">'
              f'<span style="flex: 1; display: flex; flex-direction: column"><span style="font-size: 15px; line-height: 20px; font-weight: 700">'
              f'Sonar una alarma a esa hora</span><span style="font-size: 13px; line-height: 18px; font-weight: 500; color: {T2}">'
              f'Si no, la hora solo ordena tu día</span></span>'
              f'<button role="switch" aria-checked="false" aria-label="Sonar una alarma a esa hora" style="flex: none; display: flex; align-items: center; '
              f'width: 52px; height: 44px"><span style="display: flex; align-items: center; width: 52px; height: 30px; box-sizing: border-box; '
              f'padding: 3px; border-radius: 15px; background: #C2C9D6"><span style="width: 24px; height: 24px; border-radius: 50%; '
              f'background: {W}"></span></span></button></div>\n')
    mark = '<a href="Inbox.dc.html" style="display: flex; align-items: center; justify-content: center; gap: 8px; height: 54px'
    assert mark in html
    html = html.replace(mark, switch + mark)
    return html.replace('Guardar para el sábado 26', 'Guardar: sábado 26, 3:00 pm')


def dia():
    def chosen(n, title, area, time):
        ar = AREAS[area]
        inner = (f'{ic("clock", 15, 2.2)}{time}' if time else f'{ic("clock-plus", 15, 2.2)}Poner hora')
        return (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 72px">'
                f'<button aria-label="Poner primero: {title}" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px">'
                f'<span style="display: grid; place-items: center; width: 30px; height: 30px; border-radius: 50%; '
                f'background: {INK}; color: {W}; font-size: 15px; font-weight: 800">{n}</span></button>'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="display: flex; align-items: center; gap: 8px; font-size: 13px; font-weight: 600">'
                f'<a href="Cuando.dc.html" style="display: flex; align-items: center; height: 44px"><span style="display: flex; align-items: center; gap: 4px; '
                f'height: 30px; padding: 0 10px; border-radius: 15px; background: {G}; font-weight: 700">{inner}</span></a>'
                f'<span style="color: {ar["text"]}">{ar["name"]}</span></span></span>'
                f'<button style="flex: none; height: 44px; padding: 0 4px; font-size: 14px; font-weight: 700; color: {T2}; '
                f'text-decoration: underline">Quitar</button></div>')

    def cand(title, area, origin):
        return (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 60px; padding: 0 8px 0 12px; border-radius: 20px; '
                f'background: {W}; box-shadow: {SH}">{tile(area)}'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 15px; line-height: 20px; font-weight: 700">{title}</span>'
                f'<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{origin}</span></span>'
                f'<button style="flex: none; display: flex; align-items: center; height: 44px; padding: 0 16px; border-radius: 22px; '
                f'background: {G}; font-size: 14px; font-weight: 700">Elegir</button></div>')
    body = f'''
{back_header('Jueves 24', 'Mañana', 'Hoy-lista')}
<div style="display: flex; flex-direction: column; margin: 0 16px; padding: 14px 16px 12px 8px; border-radius: 24px; background: {W}; box-shadow: {SH2}">
<div style="display: flex; align-items: center; justify-content: space-between; padding-left: 8px; font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}"><span>Tu plan · 2 de 3</span><span style="color: #166534">Ya puedes confirmar</span></div>
{chosen(1, 'Preparar la demo', 'trabajo', '9:00 am')}
{chosen(2, 'Comprar regalo de Juan', 'personal', None)}
<div style="padding-left: 8px; font-size: 13px; line-height: 18px; font-weight: 500; color: {T2}">Toca el número para ponerla primero. Quitar la deja anotada para ese día.</div>
</div>
<a href="Habitos.dc.html" style="display: flex; align-items: center; gap: 8px; min-height: 48px; margin: 2px 16px 0; padding: 0 8px; font-size: 14px; font-weight: 600; color: {T2}">{ic('repeat', 18, 2.2)}<span style="flex: 1">4 hábitos se repiten solos este día</span>{ic('chevron-right', 18, 2.2)}</a>
<div style="padding: 2px 20px 8px; font-size: 14px; line-height: 20px; font-weight: 700; color: {T2}">Pendientes e Inbox</div>
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cand('Renovar el dominio de Tindivo', 'tindivo', 'Quedó del martes')}
{cand('Ordenar el escritorio', 'personal', 'Quedó de hoy')}
{cand('Pedir factura del hosting', 'finanzas', 'Inbox')}
</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; margin: 0 16px; font-size: 14px; font-weight: 700">Ver 6 más{ic('chevron-down', 18, 2.2)}</button>
<div style="flex: none; margin-top: auto; display: flex; flex-direction: column; gap: 10px; padding: 8px 16px 16px">
<div style="display: flex; align-items: center; gap: 8px">
<label style="flex: 1; display: flex; align-items: center; gap: 10px; height: 52px; padding: 0 14px 0 8px; border-radius: 26px; background: {W}; box-shadow: {SH}">
<span style="flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 50%; background: {INK}; color: {W}">{ic('plus', 20, 2.4)}</span>
<input type="text" placeholder="Anotar para el jueves" aria-label="Anotar algo para el jueves 24" style="flex: 1; min-width: 0; height: 100%; border: 0; outline: 0; background: transparent; font-size: 16px; font-weight: 500">
</label>
<button style="flex: none; display: flex; align-items: center; gap: 6px; height: 52px; padding: 0 14px; border-radius: 26px; background: {W}; box-shadow: {SH}; font-size: 14px; font-weight: 700">{ic('star', 18, 2.2)}Misión</button>
</div>
{primary('Confirmar mi día', 'check', href='Racha-lista', h=56)}
</div>'''
    return page('Planificar mañana', body)


def semana():
    html = gen.semana()
    old = 'white-space: nowrap; overflow: hidden; text-overflow: ellipsis">Probar el bot con datos reales'
    assert old in html
    html = html.replace(old, 'line-height: 20px; padding: 1px 0">Probar el bot con datos reales')
    assert html.count('<div style="flex: 1"></div>') == 1
    html = html.replace('min-height: 48px; padding: 8px 14px 8px 12px', 'min-height: 44px; padding: 6px 14px 6px 12px')
    html = html.replace('flex-direction: column; gap: 6px; margin: 10px 16px 0', 'flex-direction: column; gap: 5px; margin: 8px 16px 0')
    return html.replace('<div style="flex: 1"></div>', capture())


def habits_row():
    html = hoy_lista()
    a = html.index('<div style="display: flex; align-items: center; gap: 4px; min-height: 60px; margin: 0 16px; padding: 0 8px 0 16px')
    b = html.index('<a href="Mision.dc.html"')
    return html[a:b]


def tomorrow_card():
    html = hoy_lista()
    a = html.index('<a href="Dia.dc.html" style="display: flex; align-items: center; gap: 12px; min-height: 60px')
    b = html.index('<label', a)
    return html[a:b]


def hoy_listo():
    body = f"""
{hoy_header('lista')}
<div style="display: flex; flex-direction: column; align-items: center; gap: 6px; margin: 0 16px; padding: 22px 20px; border-radius: 28px; background: #D3F5DE; color: #14532D; text-align: center">
<span style="display: grid; place-items: center; width: 60px; height: 60px; border-radius: 50%; background: #15803D; color: {W}">{ic('check', 34, 3)}</span>
<h2 style="margin: 6px 0 0; font-size: 26px; line-height: 32px; font-weight: 800; letter-spacing: -0.02em">Listo por hoy</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 600">Hiciste tus 3 tareas. Lo demás puede esperar.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{task('Probar el bot con datos reales', 'trabajo', '9:00 am', done=True, h=60)}
{task('Avanzar login de Tindivo', 'tindivo', '11:00 am', done=True, h=60)}
{task('Llamar al banco', 'finanzas', done=True, h=60)}
</div>
<button style="display: flex; align-items: center; justify-content: center; gap: 6px; height: 44px; margin: 0 16px; font-size: 14px; font-weight: 700">2 anotadas siguen ahí, sin apuro{ic('chevron-down', 18, 2.2)}</button>
{habits_row()}
<div style="height: 8px; flex: none"></div>
{tomorrow_card()}
{capture()}
{nav('Hoy')}"""
    return page('Hoy · listo por hoy', body)


def hoy_sin_plan():
    head = hoy_header('lista').replace('Racha: 6 días juntos', 'Racha: 0 días juntos').replace('6</a>', '0</a>')
    body = f"""
{head}
<div style="display: flex; flex-direction: column; gap: 10px; margin: 0 16px; padding: 22px 20px 20px; border-radius: 28px; background: {W}; box-shadow: {SH2}">
<span style="display: grid; place-items: center; width: 52px; height: 52px; border-radius: 18px; background: {AMB}; color: {AMB_T}">{ic('sun', 28, 2.2)}</span>
<h2 style="margin: 4px 0 0; font-size: 25px; line-height: 30px; font-weight: 800; letter-spacing: -0.02em">Hoy no tiene plan</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 500; color: {T2}">Elige 2 o 3 tareas y empieza por la primera. Toma menos de un minuto.</div>
{primary('Planificar hoy', 'sun', href='Dia', h=54, margin='6px 0 0')}
</div>
{label('Anotadas para hoy')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{task('Revisar métricas de la semana', 'trabajo', '3:00 pm')}
{task('Ordenar el escritorio', 'personal')}
</div>
<div style="height: 12px; flex: none"></div>
{habits_row()}
<div style="margin: 12px 24px 0; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">La racha con Julio volvió a 0 porque ayer faltó un plan. Esta noche pueden empezar otra.</div>
{capture()}
{nav('Hoy')}"""
    return page('Hoy · sin plan', body)


def sin_conexion():
    html = hoy_lista()
    banner = (f'<div role="status" style="flex: none; display: flex; align-items: center; gap: 10px; min-height: 48px; margin: 0 16px 8px; padding: 6px 14px; '
              f'box-sizing: border-box; border-radius: 16px; background: {INK}; color: {W}; font-size: 14px; line-height: 18px; font-weight: 600">'
              f'{ic("wifi-off", 20, 2.2)}<span>Sin conexión. Puedes ver y anotar; lo demás se guarda cuando vuelva.</span></div>\n')
    mark = '<div style="margin: 0 16px; padding: 18px 20px 20px; border-radius: 28px'
    assert html.count(mark) == 1
    html = html.replace(mark, banner + mark)
    old = '<a href="Mision.dc.html"'
    a = html.index(old); b = html.index('<a href="Dia.dc.html"', a)
    html = html[:a] + '<div style="height: 8px; flex: none"></div>\n' + html[b:]
    return html.replace('<title>Hoy · lista</title>', '<title>Hoy · sin conexión</title>')


def entrar():
    return gen.entrar().replace('<a href="Hoy-lista.dc.html"', '<a href="Entrar-codigo.dc.html"')


def entrar_codigo():
    boxes = ''
    for i, v in enumerate(['4', '8', '2', '', '', '']):
        border = INK if (v or i == 3) else '#9AA3B2'
        boxes += (f'<input type="text" inputmode="numeric" maxlength="1" value="{v}" aria-label="Número {i + 1} de 6" style="width: 48px; height: 60px; '
                  f'box-sizing: border-box; padding: 0; border: 2px solid {border}; border-radius: 16px; outline: 0; background: {W}; '
                  f'font-size: 26px; font-weight: 800; text-align: center">')
    body = f"""
{back_header('Revisa tu correo', 'Paso 2 de 2', 'Entrar')}
<div style="flex: 1; display: flex; flex-direction: column; gap: 22px; padding: 28px 24px 0">
<div style="font-size: 17px; line-height: 26px; font-weight: 500; color: {T2}">Te enviamos un código de 6 números a <span style="font-weight: 700; color: {INK}">nombre@correo.com</span></div>
<div style="display: flex; justify-content: space-between">{boxes}</div>
{primary('Entrar', 'check', href='Hoy-lista', h=56)}
<div style="display: flex; flex-direction: column; align-items: center; gap: 2px">
<div style="font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">¿No llegó? Puedes pedir otro en 0:42</div>
<a href="Entrar.dc.html" style="display: flex; align-items: center; height: 44px; font-size: 15px; font-weight: 700; text-decoration: underline">Usar otro correo</a>
</div>
</div>"""
    return page('Entrar · código', body)



def racha(done=False):
    def who(ini, name, text, ok):
        mark = (f'<span role="img" aria-label="Confirmado" style="display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; background: #15803D; '
                f'color: {W}">{ic("check", 18, 3)}</span>' if ok else
                f'<span role="img" aria-label="Pendiente" style="display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; background: {AMB}; '
                f'color: {AMB_T}">{ic("clock", 18, 2.4)}</span>')
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 0 14px 0 12px; border-radius: 20px; '
                f'background: {W}; box-shadow: {SH}">{avatar(40, ini, None)}'
                f'<span style="flex: 1; display: flex; flex-direction: column"><span style="font-size: 16px; line-height: 22px; '
                f'font-weight: 700">{name}</span><span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{text}</span>'
                f'</span>{mark}</div>')

    def hist(d, text, last=False, reset=False):
        border = '' if last else f'; border-bottom: 1px solid {G}'
        return (f'<div style="display: flex; align-items: center; gap: 12px; min-height: 40px{border}; font-size: 14px; line-height: 20px">'
                f'<span style="flex: none; width: 64px; font-weight: 700">{d}</span>'
                f'<span style="flex: 1; font-weight: 600; color: {RED if reset else T2}">{text}</span></div>')
    rows = [('Mié 23', 'Tú 9:42 pm · Julio 9:10 pm'), ('Mar 22', 'Tú 10:05 pm · Julio 8:30 pm'), ('Lun 21', 'Tú 9:15 pm · Julio 11:20 pm'),
            ('Dom 20', 'Tú 8:40 pm · Julio 9:55 pm'), ('Sáb 19', 'Tú 11:02 pm · Julio 7:45 pm'), ('Vie 18', 'Tú 9:30 pm · Julio 10:12 pm')]
    if done:
        rows = [('Jue 24', 'Tú 9:48 pm · Julio 8:55 pm')] + rows
        history = ''.join(hist(d, t, last=(i == len(rows) - 1)) for i, (d, t) in enumerate(rows))
        action = (f'<div style="display: flex; align-items: center; gap: 10px; min-height: 54px; margin: 12px 16px 0; padding: 0 16px; border-radius: 18px; '
                  f'background: #D3F5DE; color: #14532D; font-size: 16px; font-weight: 700">{ic("circle-check", 22, 2.2)}Mañana listo. Los dos confirmaron.</div>')
    else:
        history = ''.join(hist(d, t) for d, t in rows) + hist('Jue 17', 'Se reinició: faltó un plan', last=True, reset=True)
        action = primary('Planificar mañana', 'sunrise', href='Dia', margin='12px 16px 0')
    me = who('J', 'Tú', 'Confirmaste a las 9:48 pm', True) if done else who('J', 'Tú', 'Pendiente · tienes hasta las 11:59 pm', False)
    body = f'''
{header('Racha', 'Tú y Julio')}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px; padding: 16px 20px 16px; border-radius: 28px; background: {AMB}; color: {AMB_T}">
<div style="display: flex; align-items: center; gap: 12px">
<span style="flex: none; display: flex; align-items: flex-end; gap: 6px">{ic('flame', 40, 2.2)}<span style="font-size: 68px; line-height: 60px; font-weight: 800; letter-spacing: -0.04em">{7 if done else 6}</span></span>
<span style="display: flex; flex-direction: column"><span style="font-size: 22px; line-height: 28px; font-weight: 800">días juntos</span>
<span style="font-size: 14px; line-height: 20px; font-weight: 700">Para mañana · jueves 24</span></span>
</div>
<div style="font-size: 14px; line-height: 20px; font-weight: 600">Sube cuando los dos confirman su mañana. Tienen hasta las 11:59 pm.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px; margin: 12px 16px 0">
{me}
{who('Ju', 'Julio', 'Confirmó a las 8:55 pm', True)}
</div>
{action}
{label('Días planificados')}
<div style="display: flex; flex-direction: column; margin: 0 16px; padding: 2px 16px; border-radius: 22px; background: {W}; box-shadow: {SH}">
{history}
</div>
<div style="flex: 1"></div>
{nav('Racha')}'''
    return page('Racha · mañana listo' if done else 'Racha', body)


def habitos():
    names = ['lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado', 'domingo']
    short = ['Lu', 'Ma', 'Mi', 'Ju', 'Vi', 'Sá', 'Do']
    cards = ''
    for icon, area, name, freq, done, week in HABITS:
        ar = AREAS[area]
        dots = ''
        base = 'display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; font-size: 13px; font-weight: 700; box-sizing: border-box'
        for i, st in enumerate(week):
            if st == 'd':
                dots += f'<span role="img" aria-label="{names[i]}: hecho" style="{base}; background: {ar["strong"]}; color: {W}">{short[i]}</span>'
            elif st == 'x':
                dots += f'<span role="img" aria-label="{names[i]}: no se hizo" style="{base}; background: #CBD2DD; color: {INK}">{short[i]}</span>'
            elif st == 't':
                dots += f'<span role="img" aria-label="{names[i]}: hoy, pendiente" style="{base}; border: 2.5px solid {ar["strong"]}; color: {INK}">{short[i]}</span>'
            elif st == '-':
                dots += f'<span role="img" aria-label="{names[i]}: no toca" style="{base}; color: {T2}">–</span>'
            else:
                dots += f'<span role="img" aria-label="{names[i]}: todavía no llega" style="{base}; color: {T2}">{short[i]}</span>'
        if done:
            chk = (f'<button aria-label="Deshacer: {name}" aria-pressed="true" style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; '
                   f'border-radius: 50%; background: {ar["strong"]}; color: {W}">{ic("check", 22, 3)}</button>')
        else:
            chk = (f'<button aria-label="Marcar hecho: {name}" aria-pressed="false" style="flex: none; width: 44px; height: 44px; '
                   f'border-radius: 50%; box-sizing: border-box; border: 2.5px solid {ar["strong"]}; background: {W}"></button>')
        cards += f'''<div style="display: flex; flex-direction: column; gap: 10px; padding: 12px; border-radius: 22px; background: {W}; box-shadow: {SH}">
<div style="display: flex; align-items: center; gap: 10px">
<span style="flex: none; display: grid; place-items: center; width: 44px; height: 44px; border-radius: 14px; background: {ar['tint']}; color: {ar['text']}">{ic(icon, 22)}</span>
<a href="Habito-nuevo.dc.html" aria-label="Editar: {name}" style="flex: 1; min-width: 0; display: flex; flex-direction: column; justify-content: center; min-height: 44px">
<span style="font-size: 16px; line-height: 22px; font-weight: 700">{name}</span>
<span style="font-size: 13px; line-height: 18px; font-weight: 600; color: {T2}">{freq}</span>
</a>
{chk}
</div>
<div style="display: flex; justify-content: space-between; padding: 0 2px">{dots}</div>
</div>
'''
    body = f'''
{header('Hábitos', 'Hoy: 2 de 4', pill_link('Habito-nuevo', 'plus', 'Nuevo', INK, W))}
<div style="display: flex; flex-direction: column; gap: 8px; margin: 0 16px">
{cards}</div>
<div style="margin: 12px 24px 0; font-size: 14px; line-height: 20px; font-weight: 500; color: {T2}">Aparecen solos en Hoy los días que tocan. No cuentan en tus 3 tareas ni en la racha con Julio, y no se acumulan. Toca uno para cambiarlo o dejar de repetirlo.</div>
{capture()}
{nav('Hábitos')}'''
    return page('Hábitos', body)


def habito_nuevo():
    html = gen.habito_nuevo()
    html, n = re.subn(r'<div style="display: flex; justify-content: space-between; padding: 4px 2px 0">.*?</div>\n', '', html, flags=re.S)
    assert n == 1
    return html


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
{group(row('palette', 'Áreas', '4', 'Areas') + row('users', 'Compañero de racha', 'Julio', 'Racha', last=True))}
{label('Mi día')}
{group(row('alarm', 'Alarma para planificar', '9:30 pm') + row('clock', 'Vista por horas desde', '7:00 am') + row('layout-list', 'Hoy se abre en', 'Lista', last=True))}
{label('App')}
{group(row('moon', 'Tema', 'Claro') + row('logout', 'Cerrar sesión', '', 'Entrar', color=RED, last=True))}
'''
    return page('Perfil y ajustes', body)


def areas():
    html = gen.areas()
    old = 'width: 40px; height: 40px; border-radius: 50%; background: #'
    assert html.count(old) == 6
    html = html.replace(old, 'width: 44px; height: 44px; border-radius: 50%; background: #')
    html = html.replace('justify-content: space-between; padding: 4px 6px">', 'justify-content: space-between; padding: 4px 4px">')
    html = html.replace('<a href="Areas.dc.html" style', '<button style').replace('Nueva</a>', 'Nueva</button>')
    old = 'Si eliminas un área, sus tareas pasan a Sin área.'
    assert old in html
    return html.replace(old, 'Si eliminas un área, sus tareas, hábitos y misiones pasan a Sin área. Antes te pregunta.')


def alarma():
    html = gen.alarma()
    old = 'Julio ya confirmó su día. Faltas tú.'
    assert old in html
    return html.replace(old, 'Julio ya confirmó su día. Faltas tú.<br>Tienes hasta las 11:59 pm.')


def cual_sale():
    def opt(n, title, area, time):
        ar = AREAS[area]
        t = when(time) if time else f'<span style="color: {T2}">Sin hora</span>'
        return (f'<button style="display: flex; align-items: center; gap: 12px; min-height: 68px; padding: 0 12px 0 14px; border-radius: 20px; background: {G}">'
                f'<span style="flex: none; display: grid; place-items: center; width: 30px; height: 30px; border-radius: 50%; '
                f'background: {INK}; color: {W}; font-size: 15px; font-weight: 800">{n}</span>'
                f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                f'<span style="font-size: 16px; line-height: 22px; font-weight: 700">{title}</span>'
                f'<span style="display: flex; align-items: center; gap: 6px; font-size: 13px; line-height: 18px; font-weight: 600">{t}'
                f'<span style="color: {T2}">·</span><span style="color: {ar["text"]}">{ar["name"]}</span></span></span>'
                f'<span style="flex: none; display: flex; align-items: center; height: 36px; padding: 0 14px; border-radius: 18px; background: {W}; '
                f'font-size: 14px; font-weight: 700">Sale</span></button>')
    body = f'''
{header('Inbox', '5 por decidir')}
<div style="margin: 0 16px; padding: 14px 16px; border-radius: 22px; background: {W}; font-size: 16px; line-height: 22px; font-weight: 700">Responder a Víctor</div>
<div style="position: absolute; inset: 0; background: rgba(17, 24, 39, 0.5)"></div>
<div style="position: absolute; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; gap: 14px; padding: 10px 20px 16px; border-radius: 28px 28px 0 0; background: {W}">
<span style="align-self: center; width: 40px; height: 4px; border-radius: 2px; background: {LINE}"></span>
<div style="display: flex; flex-direction: column; gap: 4px">
<h2 style="margin: 0; font-size: 22px; line-height: 28px; font-weight: 800; letter-spacing: -0.02em">Tu plan de hoy está lleno</h2>
<div style="font-size: 15px; line-height: 22px; font-weight: 500; color: {T2}">Para meter <span style="font-weight: 700; color: {INK}">Responder a Víctor</span>, elige cuál sale. La que salga queda anotada para hoy.</div>
</div>
<div style="display: flex; flex-direction: column; gap: 8px">
{opt(1, 'Probar el bot con datos reales', 'trabajo', '9:00 am')}
{opt(2, 'Avanzar login de Tindivo', 'tindivo', '11:00 am')}
{opt(3, 'Llamar al banco', 'finanzas', None)}
</div>
<a href="Inbox.dc.html" style="display: flex; align-items: center; justify-content: center; height: 48px; font-size: 15px; font-weight: 700; color: {T2}">Mejor no: dejarla solo anotada para hoy</a>
</div>'''
    return page('Plan lleno · cuál sale', body)


OVERRIDES = dict(entrar=entrar, hoy_lista=hoy_lista, hoy_horas=hoy_horas, inbox=inbox, cuando=cuando, dia=dia, semana=semana,
                 racha=racha, habitos=habitos, habito_nuevo=habito_nuevo, perfil=perfil, areas=areas, alarma=alarma)
SCREENS2 = [(f, t, OVERRIDES.get(fn.__name__, fn), r, c) for f, t, fn, r, c in gen.SCREENS]
SCREENS2 += [('Racha-lista', 'Racha · mañana listo', lambda: racha(True), 2, 4),
             ('Cual-sale', 'Plan lleno · cuál sale', cual_sale, 3, 0),
             ('Hoy-listo', 'Hoy · listo por hoy', hoy_listo, 3, 1),
             ('Hoy-sin-plan', 'Hoy · sin plan', hoy_sin_plan, 3, 2),
             ('Sin-conexion', 'Hoy · sin conexión', sin_conexion, 3, 3),
             ('Entrar-codigo', 'Entrar · código', entrar_codigo, 3, 4)]

if __name__ == '__main__':
    if os.environ.get('ALT'):
        gen.OUT = os.path.join(gen.HERE, '..', os.environ['ALT'], 'project')
        gen.CHECK = os.path.join(gen.HERE, '..', os.environ['ALT'], 'check')
        os.makedirs(gen.OUT, exist_ok=True); os.makedirs(gen.CHECK, exist_ok=True)
    boards = {}
    for f, title, fn, r, c in SCREENS2:
        html = fn()
        open(os.path.join(gen.OUT, f + '.dc.html'), 'w', encoding='utf-8').write(html)
        plain = html.replace('<script src="./support.js"></script>', '')
        plain = re.sub(r'</?x-dc>|</?helmet>', '', plain)
        plain = re.sub(r'<script type="text/x-dc".*?</script>', '', plain, flags=re.S)
        plain = plain.replace('.dc.html"', '.html"')
        open(os.path.join(gen.CHECK, f + '.html'), 'w', encoding='utf-8').write(plain)
        boards[f + '.dc.html'] = {'x': c * 470, 'y': gen.Y0 + r * 964 + (300 if r == 3 else 0), 'w': 390, 'h': 844, 'title': title, 'radius': 32,
                                  'is_interactive': True}
        print(f, len(html))
    json.dump(boards, open(os.path.join(gen.HERE, 'boards2.json'), 'w'), ensure_ascii=False)
