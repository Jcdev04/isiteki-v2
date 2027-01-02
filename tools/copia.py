"""La copia automática de Isiteki, en esta PC. Solo lee la nube; nunca escribe en ella.

Windows la llama cada día y ella decide: si la última buena tiene menos de 7 días, no hace nada.
Guarda todas las tablas en %USERPROFILE%\\.isiteki\\copias\\auto\\<fecha>\\datos.json y deja las 8 más nuevas.
Las copias hechas a mano están en otra carpeta y no las toca. Nada de esto sale de la PC ni se sube a GitHub.

    python copia.py            lo de cada día
    python copia.py ahora      copia ya, aunque no toque
"""
import ctypes, datetime, json, os, re, shutil, sys, urllib.request

HOME = os.path.join(os.path.expanduser('~'), '.isiteki')
AUTO = os.path.join(HOME, 'copias', 'auto')
EVERY, WORRY, KEEP = 7, 14, 8   # days, days, copies


def read(name):
    return open(os.path.join(HOME, name), encoding='utf8').read().strip()


def ask(sql):
    req = urllib.request.Request(f"https://api.supabase.com/v1/projects/{read('project-ref.txt')}/database/query", json.dumps({'query': sql}).encode(),
                                 {'Authorization': 'Bearer ' + read('supabase-token.txt'), 'Content-Type': 'application/json', 'User-Agent': 'isiteki-copia'})
    return json.load(urllib.request.urlopen(req, timeout=40))


def copies():
    """The ones that were finished, oldest first. A half-made one has another name."""
    return sorted(d for d in os.listdir(AUTO) if re.fullmatch(r'\d{4}-\d\d-\d\d', d) and os.path.exists(os.path.join(AUTO, d, 'datos.json')))


def copy(day):
    names = [r['n'] for r in ask("select table_name n from information_schema.tables where table_schema='public' and table_type='BASE TABLE' order by 1")]
    assert names and all(re.fullmatch(r'[a-z_]+', n) for n in names)
    # One question, one moment: no table is newer than another.
    data = ask('select jsonb_build_object(' + ', '.join(f"'{n}', (select coalesce(jsonb_agg(to_jsonb(t)), '[]') from public.{n} t)" for n in names) + ') as d')[0]['d']
    assert data['profiles'], 'nobody in the copy'
    half = os.path.join(AUTO, 'a-medias')
    shutil.rmtree(half, ignore_errors=True)
    os.makedirs(half)
    path = os.path.join(half, 'datos.json')
    with open(path, 'w', encoding='utf8') as f:
        json.dump(data, f, ensure_ascii=False)
    with open(path, encoding='utf8') as f:
        assert json.load(f) == data   # what is on the disk is what came
    done = os.path.join(AUTO, day)
    shutil.rmtree(done, ignore_errors=True)
    os.rename(half, done)
    for old in copies()[:-KEEP]:
        shutil.rmtree(os.path.join(AUTO, old))
    return {n: len(rows) for n, rows in data.items()}


def main():
    os.makedirs(AUTO, exist_ok=True)
    today = datetime.date.today()
    age = (today - datetime.date.fromisoformat(copies()[-1])).days if copies() else None
    if age is not None and age < EVERY and 'ahora' not in sys.argv:
        return
    try:
        said = 'bien ' + json.dumps(copy(today.isoformat()))   # how many, never what
    except Exception as e:
        said = 'no se pudo: ' + type(e).__name__ + ' ' + str(e)[:200]
    with open(os.path.join(AUTO, 'registro.txt'), 'a', encoding='utf8') as f:
        f.write(f'{datetime.datetime.now():%Y-%m-%d %H:%M} {said}\n')
    if sys.stdout:
        print(said)
    # A day without internet is nothing. Two weeks without a copy is said: one that fails in silence is worse than none.
    if not said.startswith('bien') and (age is None or age >= WORRY) and 'ahora' not in sys.argv:
        ctypes.windll.user32.MessageBoxW(0, 'Hace más de dos semanas que no se guarda una copia de tus tareas. Pídele a Claude que lo revise.', 'Isiteki', 0x30)


main()
